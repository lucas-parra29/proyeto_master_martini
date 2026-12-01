
package com.example.proyectomartini.data.repository

import android.content.Context
import android.os.Build
import com.example.proyectomartini.data.local.FavoritoCambio
import com.example.proyectomartini.data.local.FavoritoDao
import com.example.proyectomartini.data.local.FavoritoEntity
import com.example.proyectomartini.data.local.MartiniDatabase
import com.example.proyectomartini.data.remote.RetrofitClient
import com.example.proyectomartini.ui.screens.ContenidoDemo
import com.example.proyectomartini.ui.screens.contenidosMartini
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException
import retrofit2.http.*
import java.io.IOException

internal data class FavoritoRemotoDto(
    val id: Long,
    val tipo: String,
    val contenidoId: String,
    val titulo: String,
    val fechaAgregado: String?
)

internal data class FavoritoEntradaDto(
    val tipo: String,
    val contenidoId: String
)

internal interface FavoritosApi {

    @GET("api/favoritos")
    suspend fun listar(): List<FavoritoRemotoDto>

    @POST("api/favoritos")
    suspend fun agregar(
        @Body entrada: FavoritoEntradaDto
    ): FavoritoRemotoDto

    @DELETE("api/favoritos/{id}")
    suspend fun eliminar(
        @Path("id") id: Long
    ): Unit
}

class FavoritoSincronizador(context: Context) {

    private val auth = AuthRepository(context)
    private val cuenta = auth.correoSesion()

    private val api = RetrofitClient.crear {
        auth.tokenDeCuenta(cuenta)
    }.create(FavoritosApi::class.java)

    private val dao =
        MartiniDatabase.getInstance(context).favoritoDao()

    private val mutex = synchronized(bloqueos) {
        bloqueos.getOrPut(cuenta) { Mutex() }
    }

    val favoritos = dao.observarTodos()

    suspend fun alternar(favorito: FavoritoEntity) = editar {

        aplicarLocal(
            FavoritoCambio(
                favorito.titulo,
                favorito.tipo,
                favorito.duracion,
                favorito.nivel,
                eliminado = existe(favorito.titulo)
            )
        )
    }

    suspend fun quitar(titulo: String) = editar {

        aplicarLocal(
            FavoritoCambio(
                titulo,
                null,
                null,
                null,
                eliminado = true
            )
        )
    }

    suspend fun sincronizar() = editar {}

    private fun sesionValida(): Boolean {

        return cuenta.isNotBlank() &&
                auth.correoSesion() == cuenta
    }

    // Identificadores compatibles con el backend.
    private fun idContenido(
        contenido: ContenidoDemo
    ): String? {

        return when (contenido.tipo) {

            "RECETA" -> contenido.recetaId

            "CURSO" -> contenido.cursoId

            "VIDEO" -> contenido.videoId

            else -> null
        }
    }

    private fun contenidoLocal(
        favorito: FavoritoRemotoDto
    ): ContenidoDemo? {

        return contenidosMartini.firstOrNull {

            it.tipo == favorito.tipo &&
                    idContenido(it) == favorito.contenidoId
        }
    }

    private fun convertir(
        remoto: FavoritoRemotoDto,
        locales: Map<String, FavoritoEntity>
    ): FavoritoEntity {

        val contenido = contenidoLocal(remoto)

        val titulo =
            contenido?.titulo ?: remoto.titulo

        val local = locales[titulo]

        val fecha = if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
        ) {

            runCatching {

                java.time.Instant.parse(
                    remoto.fechaAgregado.orEmpty()
                ).toEpochMilli()

            }.getOrNull()

        } else {

            null
        }

        return FavoritoEntity(

            titulo = titulo,

            tipo = remoto.tipo,

            duracion = contenido?.duracion
                ?: local?.duracion
                ?: "",

            nivel = contenido?.nivel
                ?: local?.nivel
                ?: "",

            fechaAgregado = fecha
                ?: local?.fechaAgregado
                ?: System.currentTimeMillis()
        )
    }

    private suspend fun editar(
        cambio: suspend FavoritoDao.() -> Unit
    ) {

        mutex.withLock {

            if (!sesionValida()) return

            dao.prepararSincronizacion()
            dao.cambio()

            try {

                var remotos = api.listar()

                for (pendiente in dao.pendientes()) {

                    if (!sesionValida()) return

                    val contenido =
                        contenidosMartini.firstOrNull {

                            it.titulo == pendiente.titulo &&
                                    (
                                            pendiente.tipo == null ||
                                                    it.tipo == pendiente.tipo
                                            )
                        }

                    val contenidoId =
                        contenido?.let { idContenido(it) }

                    val coincidencias = remotos.filter {

                        if (
                            contenido != null &&
                            contenidoId != null
                        ) {

                            it.tipo == contenido.tipo &&
                                    it.contenidoId == contenidoId

                        } else {

                            it.titulo == pendiente.titulo
                        }
                    }

                    try {

                        if (pendiente.eliminado) {

                            // Evitar eliminar contenidos ambiguos.
                            if (coincidencias.size > 1) continue

                            val existente =
                                coincidencias.singleOrNull()

                            if (existente != null) {

                                api.eliminar(existente.id)

                                remotos = remotos.filterNot {
                                    it.id == existente.id
                                }
                            }

                        } else {

                            // Conservar contenidos que todavia
                            // no reconoce el servidor.
                            if (
                                contenido == null ||
                                contenidoId == null
                            ) continue

                            if (coincidencias.isEmpty()) {

                                val creado = api.agregar(

                                    FavoritoEntradaDto(

                                        tipo = contenido.tipo,

                                        contenidoId = contenidoId
                                    )
                                )

                                remotos = remotos + creado
                            }
                        }

                        if (!sesionValida()) return

                        dao.eliminarPendiente(
                            pendiente.titulo
                        )

                    } catch (e: HttpException) {

                        // Comprobar conflictos y contenidos
                        // que fueron eliminados en otro dispositivo.
                        if (
                            e.code() == 409 ||
                            e.code() == 404
                        ) {

                            remotos = api.listar()

                            val existe = remotos.any {

                                if (
                                    contenido != null &&
                                    contenidoId != null
                                ) {

                                    it.tipo == contenido.tipo &&
                                            it.contenidoId == contenidoId

                                } else {

                                    it.titulo == pendiente.titulo
                                }
                            }

                            if (
                                (pendiente.eliminado && !existe) ||
                                (!pendiente.eliminado && existe)
                            ) {

                                if (!sesionValida()) return

                                dao.eliminarPendiente(
                                    pendiente.titulo
                                )
                            }
                        }

                        if (
                            e.code() == 401 ||
                            e.code() == 403
                        ) return
                    }
                }

                if (!sesionValida()) return

                // Recuperar los favoritos guardados en MySQL.
                val actualizados = api.listar()

                if (!sesionValida()) return

                val locales = dao.guardados()
                    .associateBy { it.titulo }

                val resultado = actualizados

                    .map { convertir(it, locales) }

                    .associateBy { it.titulo }

                    .toMutableMap()

                // Mantener las operaciones locales pendientes
                // mientras el servidor no las confirme.
                for (pendiente in dao.pendientes()) {

                    if (pendiente.eliminado) {

                        resultado.remove(
                            pendiente.titulo
                        )

                    } else {

                        locales[pendiente.titulo]?.let {

                            resultado[it.titulo] = it
                        }
                    }
                }

                if (sesionValida()) {

                    dao.aplicarRemotos(
                        resultado.values.toList()
                    )
                }

            } catch (_: IOException) {

                // Mantener favoritos locales sin conexion.

            } catch (_: HttpException) {

                // Reintentar operaciones pendientes
                // en la siguiente sincronizacion.
            }
        }
    }

    companion object {

        private val bloqueos =
            mutableMapOf<String, Mutex>()
    }
}
