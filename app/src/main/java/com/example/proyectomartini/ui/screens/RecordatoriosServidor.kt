
package com.example.proyectomartini.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.proyectomartini.data.remote.RetrofitClient
import com.example.proyectomartini.data.repository.AuthRepository
import com.example.proyectomartini.ui.theme.VerdePino
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.http.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

internal data class RecordatorioRemoto(
    val id: Long,
    val titulo: String,
    val mensaje: String,
    val programadoPara: String,
    val activo: Boolean
)

internal data class RecordatorioEntrada(
    val titulo: String,
    val mensaje: String,
    val programadoPara: String,
    val activo: Boolean = true
)

internal interface RecordatoriosApi {

    @GET("api/notificaciones")
    suspend fun listar(): List<RecordatorioRemoto>

    @POST("api/notificaciones")
    suspend fun crear(
        @Body entrada: RecordatorioEntrada
    ): RecordatorioRemoto

    @PUT("api/notificaciones/{id}")
    suspend fun actualizar(
        @Path("id") id: Long,
        @Body entrada: RecordatorioEntrada
    ): RecordatorioRemoto

    @DELETE("api/notificaciones/{id}")
    suspend fun eliminar(
        @Path("id") id: Long
    ): Unit
}

private fun fechaServidor(milisegundos: Long): String {

    val formato = SimpleDateFormat(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        Locale.US
    )

    formato.timeZone = TimeZone.getTimeZone("UTC")

    return formato.format(Date(milisegundos))
}

private fun fechaLocal(fecha: String): String {

    return runCatching {

        val entrada = SimpleDateFormat(
            "yyyy-MM-dd'T'HH:mm:ss",
            Locale.US
        )

        entrada.timeZone = TimeZone.getTimeZone("UTC")

        val valor = entrada.parse(fecha.take(19))

        val salida = SimpleDateFormat(
            "dd/MM/yyyy HH:mm",
            Locale.getDefault()
        )

        valor?.let { salida.format(it) } ?: fecha

    }.getOrDefault(fecha)
}

@Composable
fun RecordatoriosServidor() {

    val context = LocalContext.current

    val auth = remember(context) {
        AuthRepository(context.applicationContext)
    }

    val cuenta = auth.correoSesion()

    val api = remember(cuenta) {

        RetrofitClient.crear {
            auth.tokenDeCuenta(cuenta)
        }.create(RecordatoriosApi::class.java)
    }

    val scope = rememberCoroutineScope()

    var recordatorios by remember(cuenta) {
        mutableStateOf<List<RecordatorioRemoto>>(emptyList())
    }

    var titulo by remember(cuenta) {
        mutableStateOf("")
    }

    var mensaje by remember(cuenta) {
        mutableStateOf("")
    }

    var minutos by remember(cuenta) {
        mutableStateOf(15)
    }

    var cargando by remember(cuenta) {
        mutableStateOf(false)
    }

    var estado by remember(cuenta) {
        mutableStateOf("")
    }

    var error by remember(cuenta) {
        mutableStateOf(false)
    }

    fun ejecutar(
        accion: suspend () -> Unit
    ) {

        if (cargando || cuenta.isBlank()) return

        cargando = true
        estado = ""
        error = false

        scope.launch {

            try {

                accion()

                if (auth.correoSesion() == cuenta) {
                    recordatorios = api.listar()
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                error = true

                estado =
                    "No se pudo sincronizar con el servidor. Reintenta."

            } finally {

                cargando = false
            }
        }
    }

    LaunchedEffect(cuenta) {

        if (cuenta.isNotBlank()) {

            ejecutar {}
        }
    }

    SeccionMartini("Mis recordatorios en la nube") {

        Text(
            "Guarda tus recordatorios en tu cuenta de Master Martini."
        )

        OutlinedTextField(
            value = titulo,
            onValueChange = {
                if (it.length <= 100) titulo = it
            },
            label = { Text("Título") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = mensaje,
            onValueChange = {
                if (it.length <= 500) mensaje = it
            },
            label = { Text("Descripción") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )

        Text("Programar para dentro de:")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {

            listOf(5, 15, 60).forEach { opcion ->

                FilterChip(
                    selected = minutos == opcion,
                    onClick = { minutos = opcion },
                    label = { Text("$opcion min") }
                )
            }
        }

        Button(
            onClick = {

                ejecutar {

                    val fecha = System.currentTimeMillis() +
                            minutos * 60_000L

                    api.crear(
                        RecordatorioEntrada(
                            titulo = titulo.trim(),
                            mensaje = mensaje.trim(),
                            programadoPara = fechaServidor(fecha)
                        )
                    )

                    titulo = ""
                    mensaje = ""

                    estado = "Recordatorio guardado en tu cuenta."
                }
            },
            enabled = !cargando &&
                    titulo.isNotBlank() &&
                    mensaje.isNotBlank() &&
                    cuenta.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = VerdePino
            )
        ) {

            Text("Guardar recordatorio")
        }

        OutlinedButton(
            onClick = { ejecutar {} },
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Actualizar recordatorios")
        }

        if (cargando) {

            LinearProgressIndicator(
                Modifier.fillMaxWidth()
            )
        }

        if (estado.isNotBlank()) {

            Text(
                estado,
                color = if (error) {
                    MaterialTheme.colorScheme.error
                } else {
                    VerdePino
                }
            )
        }

        if (recordatorios.isEmpty() && !cargando) {

            Text("No hay recordatorios guardados.")
        }

        recordatorios.forEach { recordatorio ->

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(6.dp)
                ) {

                    Text(
                        recordatorio.titulo,
                        style =
                            MaterialTheme.typography.titleMedium,
                        color = VerdePino
                    )

                    Text(recordatorio.mensaje)

                    Text(
                        "Fecha: " +
                                fechaLocal(
                                    recordatorio.programadoPara
                                )
                    )

                    Text(
                        if (recordatorio.activo) {
                            "Activo"
                        } else {
                            "Desactivado"
                        }
                    )

                    TextButton(
                        enabled = !cargando,
                        onClick = {

                            ejecutar {

                                api.eliminar(recordatorio.id)

                                estado = "Recordatorio eliminado."
                            }
                        }
                    ) {

                        Text(
                            "Eliminar",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}
