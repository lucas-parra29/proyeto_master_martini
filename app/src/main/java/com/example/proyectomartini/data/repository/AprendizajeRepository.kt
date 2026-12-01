
package com.example.proyectomartini.data.repository

import android.content.Context
import com.example.proyectomartini.data.remote.AvanceRemoto
import com.example.proyectomartini.data.remote.ConstanciaRemota
import com.example.proyectomartini.data.remote.EvaluacionRemota
import com.example.proyectomartini.data.remote.RetrofitClient
import com.example.proyectomartini.data.remote.ServiciosApi
import com.example.proyectomartini.utils.IdentidadLocal
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class AprendizajeRepository(context: Context) {

    private val auth = AuthRepository(context)
    private val cuenta = auth.correoSesion()

    private val api = RetrofitClient.crear {
        auth.tokenDeCuenta(cuenta)
    }.create(ServiciosApi::class.java)

    private val prefs = context.getSharedPreferences(
        "academia_" + IdentidadLocal.clave(cuenta),
        Context.MODE_PRIVATE
    )

    private val mutex = synchronized(bloqueos) {
        bloqueos.getOrPut(cuenta) { Mutex() }
    }

    private fun sesionValida(): Boolean {
        return cuenta.isNotBlank() &&
                auth.correoSesion() == cuenta
    }

    // Recuperar progreso local.

    fun leer(): Set<String> {
        return prefs.getStringSet(
            "lecciones",
            emptySet()
        ).orEmpty().toSet()
    }

    // Guardar las lecciones completadas.

    fun guardar(lecciones: Set<String>): Set<String> {

        val acumuladas = leer() + lecciones

        prefs.edit()
            .putStringSet("lecciones", acumuladas)
            .apply()

        return acumuladas
    }

    // Sincronizar progreso con AWS y MySQL.

    suspend fun sincronizar(): Set<String> =
        mutex.withLock {

            val locales = leer()

            if (!sesionValida()) {
                return@withLock locales
            }

            val remoto = api.sincronizarAvance(
                AvanceRemoto(locales)
            )

            if (!sesionValida()) {
                return@withLock locales
            }

            guardar(remoto.lecciones)
        }

    // Conservar la evaluación pendiente.

    fun guardarEvaluacion(
        curso: String,
        respuestas: List<Int>
    ) {

        prefs.edit()
            .putString(
                EVALUACION_PENDIENTE + curso,
                respuestas.joinToString(",")
            )
            .apply()
    }

    // Recuperar un certificado ya validado.

    fun constanciaGuardada(
        curso: String
    ): ConstanciaRemota? {

        val nombre = prefs.getString(
            "constancia_nombre_$curso",
            null
        ) ?: return null

        return ConstanciaRemota(
            nombre = nombre,
            fechaEmision = prefs.getLong(
                "constancia_fecha_$curso",
                0
            )
        )
    }

    // Solicitar validación del certificado.

    suspend fun obtenerConstancia(
        curso: String
    ): ConstanciaRemota {

        check(sesionValida()) {
            "No existe una sesión válida"
        }

        constanciaGuardada(curso)?.let {
            return it
        }

        sincronizar()

        return mutex.withLock {

            check(sesionValida()) {
                "La sesión ha cambiado"
            }

            constanciaGuardada(curso)?.let {
                return@withLock it
            }

            val respuestas = prefs.getString(
                EVALUACION_PENDIENTE + curso,
                null
            )?.split(",")
                ?.mapNotNull(String::toIntOrNull)

            val constancia = api.constancia(
                curso,
                EvaluacionRemota(respuestas)
            )

            check(sesionValida()) {
                "La sesión ha cambiado"
            }

            conservarConstancia(
                curso,
                constancia
            )

            constancia
        }
    }

    private fun conservarConstancia(
        curso: String,
        datos: ConstanciaRemota
    ) {

        prefs.edit()
            .putString(
                "constancia_nombre_$curso",
                datos.nombre
            )
            .putLong(
                "constancia_fecha_$curso",
                datos.fechaEmision
            )
            .remove(
                EVALUACION_PENDIENTE + curso
            )
            .apply()
    }

    private companion object {

        const val EVALUACION_PENDIENTE =
            "constancia_pendiente_"

        val bloqueos =
            mutableMapOf<String, Mutex>()
    }
}
