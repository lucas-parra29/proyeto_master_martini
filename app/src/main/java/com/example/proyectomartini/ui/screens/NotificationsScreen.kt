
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
import com.example.proyectomartini.notifications.BandejaMartini
import com.example.proyectomartini.notifications.ReminderReceiver
import com.example.proyectomartini.notifications.ReminderScheduler
import com.example.proyectomartini.ui.theme.CremaMartini
import com.example.proyectomartini.ui.theme.GrisTexto
import com.example.proyectomartini.ui.theme.VerdePino

@Composable
fun NotificationsScreen(
    onBackClick: () -> Unit = {},
    onAbrirContenido: (String) -> Unit = {}
) {

    val context = LocalContext.current

    val bandeja = remember(context) {
        BandejaMartini(context.applicationContext)
    }

    val revision by bandeja.cambios.collectAsState()

    val avisos = remember(bandeja, revision) {
        bandeja.leer()
    }

    var mensajeEstado by remember {
        mutableStateOf<String?>(null)
    }

    var accionPendiente by remember {
        mutableStateOf<String?>(null)
    }

    // Enviar una notificacion de prueba.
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

    // Programar un recordatorio local.
    fun programarRecordatorio() {

        ReminderScheduler.programar(
            context = context,
            titulo = "Master Martini",
            mensaje = "¡Revisa nuestros cursos y recetas!",
            segundos = 60
        )

        mensajeEstado =
            "Recordatorio programado para aproximadamente 1 minuto"
    }

    // Solicitar permisos en Android 13 o superior.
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
            .background(Marfil)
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
            imageVector = Icons.Default.Notifications,
            contentDescription = null,
            tint = VerdePino,
            modifier = Modifier.align(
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
            modifier = Modifier.align(
                Alignment.CenterHorizontally
            )
        )

        Text(
            text = "Configura y prueba los recordatorios de Master Martini.",
            color = GrisTexto,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 6.dp)
        )

        Spacer(
            Modifier.height(14.dp)
        )

        // Bandeja de notificaciones locales.
        SeccionMartini("Mis notificaciones") {

            if (avisos.isEmpty()) {

                Text(
                    "Aquí aparecerán los temporizadores finalizados y los recordatorios."
                )
            }

            avisos.forEach { aviso ->

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (aviso.leido) {
                            Papel
                        } else {
                            CremaMartini
                        }
                    )
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(5.dp)
                    ) {

                        Text(
                            text = if (aviso.leido) {
                                "Leída"
                            } else {
                                "Pendiente"
                            },
                            style =
                                MaterialTheme.typography.labelMedium,
                            color = VerdePino
                        )

                        Text(
                            text = aviso.titulo,
                            style =
                                MaterialTheme.typography.titleMedium,
                            color = VerdePino
                        )

                        Text(aviso.mensaje)

                        TextButton(
                            onClick = {

                                bandeja.marcarLeido(aviso.id)

                                onAbrirContenido(aviso.destino)
                            },
                            modifier = Modifier.heightIn(
                                min = 48.dp
                            )
                        ) {

                            Text(
                                if (
                                    aviso.destino.startsWith("receta/")
                                ) {
                                    "Abrir receta"
                                } else {
                                    "Abrir Academia"
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(
            Modifier.height(28.dp)
        )

        // Recordatorios locales del dispositivo.
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {

            Column(
                modifier = Modifier.padding(18.dp)
            ) {

                Text(
                    text = "Recordatorios",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = VerdePino
                )

                Spacer(
                    Modifier.height(8.dp)
                )

                Text(
                    text = "Puedes enviar una notificación de prueba inmediatamente o programar un recordatorio.",
                    color = GrisTexto,
                    fontSize = 14.sp
                )

                Spacer(
                    Modifier.height(18.dp)
                )

                Button(
                    onClick = {
                        ejecutarConPermiso("prueba")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VerdePino
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {

                    Text(
                        "Probar notificación ahora"
                    )
                }

                Spacer(
                    Modifier.height(10.dp)
                )

                OutlinedButton(
                    onClick = {
                        ejecutarConPermiso("recordatorio")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {

                    Text(
                        text = "Programar recordatorio (1 min)",
                        color = VerdePino
                    )
                }
            }
        }

        // Mostrar el resultado de las acciones locales.
        mensajeEstado?.let { mensaje ->

            Spacer(
                Modifier.height(18.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE3F2E8)
                )
            ) {

                Text(
                    text = mensaje,
                    color = VerdePino,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        Spacer(
            Modifier.height(20.dp)
        )

        // NUEVO: recordatorios conectados con AWS y MySQL.
        RecordatoriosServidor()

        Spacer(
            Modifier.height(24.dp)
        )
    }
}
