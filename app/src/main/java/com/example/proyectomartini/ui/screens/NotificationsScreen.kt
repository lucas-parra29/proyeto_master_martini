package com.example.proyectomartini.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.proyectomartini.data.remote.*
import com.example.proyectomartini.data.repository.AuthRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.proyectomartini.notifications.ReminderReceiver
import com.example.proyectomartini.notifications.ReminderScheduler
import com.example.proyectomartini.ui.theme.GrisTexto
import com.example.proyectomartini.ui.theme.NieveBrillante
import com.example.proyectomartini.ui.theme.VerdePino

@Composable
fun NotificationsScreen(
    onBackClick: () -> Unit = {}
) {

    val context = LocalContext.current

    val auth = remember { AuthRepository(context) }
    val api = remember { RetrofitClient.crear { auth.obtenerToken() }.create(MartiniApi::class.java) }
    val scope = rememberCoroutineScope()
    var lista by remember { mutableStateOf<List<RecordatorioDto>>(emptyList()) }
    var titulo by remember { mutableStateOf("Master Martini") }
    var mensaje by remember { mutableStateOf("¡Revisa nuestros cursos y recetas!") }
    var minutos by remember { mutableStateOf("1") }
    var editar by remember { mutableStateOf<Long?>(null) }
    var ocupado by remember { mutableStateOf(false) }
    var mensajeEstado by remember {
        mutableStateOf<String?>(null)
    }

    var accionPendiente by remember {
        mutableStateOf<String?>(null)
    }

    fun enviarPruebaAhora() {

        val intent = Intent(
            context,
            ReminderReceiver::class.java
        ).apply {

            putExtra(
                "titulo",
                "Master Martini"
            )

            putExtra(
                "mensaje",
                "¡Tienes nuevos contenidos para revisar!"
            )
        }

        context.sendBroadcast(intent)

        mensajeEstado =
            "Notificación de prueba enviada"
    }

    fun ejecutarRemoto(accion: suspend () -> Unit) {
        if (ocupado) return
        scope.launch {
            ocupado = true
            try { accion() }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { mensajeEstado = "No se pudo completar la operación. Revisa la conexión." }
            finally { ocupado = false }
        }
    }
    fun programarRecordatorio() {
        val m = minutos.toLongOrNull()
        if (m == null || m !in 1..10080 || titulo.isBlank() || mensaje.isBlank()) {
            mensajeEstado = "Ingresa título, mensaje y minutos entre 1 y 10080."
            return
        }
        ejecutarRemoto {
            val fecha = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
            val entrada = RecordatorioEntrada(titulo.trim(), mensaje.trim(), fecha.format(Date(System.currentTimeMillis() + m * 60000)), true)
            val id = editar
            val r = if (id == null) api.crear(entrada) else api.actualizar(id, entrada)
            ReminderScheduler.programar(context, r.titulo, r.mensaje, m * 60, r.id)
            editar = null
            lista = api.recordatorios()
            mensajeEstado = "Recordatorio guardado en AWS y programado en Android"
        }
    }
    LaunchedEffect(Unit) {
        try { lista = api.recordatorios() }
        catch (e: CancellationException) { throw e }
        catch (e: Exception) { mensajeEstado = "No se pudieron cargar los recordatorios" }
    }

    val permisoNotificaciones =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { permitido ->

            if (permitido) {

                when (accionPendiente) {

                    "prueba" ->
                        enviarPruebaAhora()

                    "recordatorio" ->
                        programarRecordatorio()
                }

            } else {

                mensajeEstado =
                    "Permiso de notificaciones denegado"
            }

            accionPendiente = null
        }

    fun ejecutarConPermiso(
        accion: String
    ) {

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            accionPendiente = accion

            permisoNotificaciones.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )

        } else {

            if (accion == "prueba") {
                enviarPruebaAhora()
            } else {
                programarRecordatorio()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NieveBrillante)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        TextButton(
            onClick = onBackClick
        ) {

            Text(
                text = "← Volver a Inicio",
                color = VerdePino
            )
        }

        Spacer(
            Modifier.height(8.dp)
        )

        Icon(
            imageVector =
                Icons.Default.Notifications,
            contentDescription = null,
            tint = VerdePino,
            modifier =
                Modifier.align(
                    Alignment.CenterHorizontally
                )
        )

        Spacer(
            Modifier.height(12.dp)
        )

        Text(
            text = "Notificaciones",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = VerdePino,
            modifier =
                Modifier.align(
                    Alignment.CenterHorizontally
                )
        )

        Text(
            text =
                "Configura y prueba los recordatorios de Master Martini.",
            color = GrisTexto,
            modifier = Modifier
                .align(
                    Alignment.CenterHorizontally
                )
                .padding(top = 6.dp)
        )

        Spacer(
            Modifier.height(28.dp)
        )

        Card(
            modifier =
                Modifier.fillMaxWidth(),
            shape =
                RoundedCornerShape(18.dp),
            colors =
                CardDefaults.cardColors(
                    containerColor =
                        Color.White
                )
        ) {

            Column(
                modifier =
                    Modifier.padding(18.dp)
            ) {

                Text(
                    text = "Recordatorios",
                    fontSize = 20.sp,
                    fontWeight =
                        FontWeight.Bold,
                    color = VerdePino
                )

                Spacer(
                    Modifier.height(8.dp)
                )

                Text(
                    text =
                        "Puedes enviar una notificación de prueba inmediatamente o programar un recordatorio.",
                    color = GrisTexto,
                    fontSize = 14.sp
                )

                Spacer(
                    Modifier.height(18.dp)
                )

                Button(
                    onClick = {
                        ejecutarConPermiso(
                            "prueba"
                        )
                    },
                    modifier =
                        Modifier.fillMaxWidth(),
                    colors =
                        ButtonDefaults
                            .buttonColors(
                                containerColor =
                                    VerdePino
                            ),
                    shape =
                        RoundedCornerShape(
                            14.dp
                        )
                ) {

                    Text(
                        "Probar notificación ahora"
                    )
                }

                Spacer(
                    Modifier.height(10.dp)
                )

                OutlinedTextField(value = titulo, onValueChange = { titulo = it }, label = { Text("Título") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = mensaje, onValueChange = { mensaje = it }, label = { Text("Mensaje") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = minutos, onValueChange = { minutos = it }, label = { Text("Minutos") }, modifier = Modifier.fillMaxWidth())
                OutlinedButton(
                    enabled = !ocupado,
                    onClick = {
                        ejecutarConPermiso(
                            "recordatorio"
                        )
                    },
                    modifier =
                        Modifier.fillMaxWidth(),
                    shape =
                        RoundedCornerShape(
                            14.dp
                        )
                ) {

                    Text(
                        text =
                            if (editar == null) "Programar recordatorio" else "Guardar cambios",
                        color =
                            VerdePino
                    )
                }
            }
        }

        if (ocupado) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        TextButton(onClick = { ejecutarRemoto { lista = api.recordatorios() } }) { Text("Actualizar recordatorios") }
        lista.forEach { r ->
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(12.dp)) {
                    Text(r.titulo, color = VerdePino, fontWeight = FontWeight.Bold)
                    Text(r.mensaje)
                    Text(r.programadoPara + if (r.activo) " • Activo" else " • Inactivo")
                    Row {
                        TextButton(enabled = !ocupado, onClick = { editar = r.id; titulo = r.titulo; mensaje = r.mensaje }) { Text("Editar") }
                        TextButton(enabled = !ocupado, onClick = { ejecutarRemoto { api.eliminar(r.id); ReminderScheduler.cancelar(context, r.id); lista = api.recordatorios(); if (editar == r.id) editar = null } }) { Text("Eliminar") }
                    }
                }
            }
        }
        mensajeEstado?.let { mensaje ->

            Spacer(
                Modifier.height(18.dp)
            )

            Card(
                modifier =
                    Modifier.fillMaxWidth(),
                shape =
                    RoundedCornerShape(
                        12.dp
                    ),
                colors =
                    CardDefaults.cardColors(
                        containerColor =
                            Color(0xFFE3F2E8)
                    )
            ) {

                Text(
                    text = mensaje,
                    color = VerdePino,
                    fontWeight =
                        FontWeight.Bold,
                    modifier =
                        Modifier.padding(
                            16.dp
                        )
                )
            }
        }
    }
}
