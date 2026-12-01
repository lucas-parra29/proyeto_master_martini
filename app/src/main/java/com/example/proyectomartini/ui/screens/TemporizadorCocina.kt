package com.example.proyectomartini.ui.screens

import android.content.Context
import android.os.Build
import android.app.AlarmManager
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyectomartini.notifications.CocinaAlarmas
import com.example.proyectomartini.ui.theme.VerdePino
import kotlinx.coroutines.delay
import java.util.Locale

internal fun duracionCocina(
    minutos: String,
    segundos: String
): Long? {
    val m = minutos.toLongOrNull() ?: return null
    val s = segundos.toLongOrNull() ?: return null

    if (m !in 0..720 || s !in 0..59) return null

    return ((m * 60 + s) * 1000)
        .takeIf { it > 0 }
}

internal fun formatoTemporizador(ms: Long): String {
    val total = (ms.coerceAtLeast(0) + 999) / 1000

    return String.format(
        Locale.ROOT,
        "%02d:%02d",
        total / 60,
        total % 60
    )
}

@Composable
internal fun TemporizadorCocina(recetaId: String) {

    val context = LocalContext.current

    val correo = context.getSharedPreferences(
        "auth_master_martini",
        Context.MODE_PRIVATE
    ).getString("correo", null) ?: return

    val id = "$correo/$recetaId"

    val alarmas = remember(context) {
        CocinaAlarmas(context)
    }

    var minutos by rememberSaveable(id) {
        mutableStateOf("5")
    }

    var segundos by rememberSaveable(id) {
        mutableStateOf("0")
    }

    var estado by remember(id) {
        mutableStateOf(alarmas.leer(id))
    }

    var restante by remember(id) {
        mutableStateOf(estado.restante())
    }

    LaunchedEffect(id) {
        while (true) {
            estado = alarmas.leer(id)
            restante = estado.restante()

            if (estado.fin > 0 && restante == 0L) {
                alarmas.finalizar(id, correo, estado.fin)
                estado = alarmas.leer(id)
            }

            delay(200)
        }
    }

    val activo = estado.fin > 0
    val pausado = estado.pausa > 0

    val duracion = duracionCocina(minutos, segundos)

    Card(Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                "Temporizador de cocina",
                color = VerdePino,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = minutos,
                    onValueChange = {
                        if (it.length <= 3 && it.all(Char::isDigit)) {
                            minutos = it
                        }
                    },
                    label = { Text("Minutos") },
                    enabled = !activo && !pausado,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                OutlinedTextField(
                    value = segundos,
                    onValueChange = {
                        if (it.length <= 2 && it.all(Char::isDigit)) {
                            segundos = it
                        }
                    },
                    label = { Text("Segundos") },
                    enabled = !activo && !pausado,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            Text(
                formatoTemporizador(
                    if (activo || pausado) restante
                    else if (estado.terminado) 0
                    else duracion ?: 0
                ),
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = VerdePino
            )

            if (estado.terminado) {
                Text("Tiempo cumplido", color = VerdePino)
            }

            if (duracion == null && !activo && !pausado) {
                Text(
                    "Ingresa una duracion valida.",
                    color = MaterialTheme.colorScheme.error
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    enabled = activo || pausado || duracion != null,
                    onClick = {
                        when {
                            activo -> alarmas.pausar(id, correo)
                            pausado -> alarmas.iniciar(
                                id, correo, estado.pausa
                            )
                            else -> duracion?.let {
                                alarmas.iniciar(id, correo, it)
                            }
                        }

                        estado = alarmas.leer(id)
                        restante = estado.restante()
                    }
                ) {
                    Text(
                        when {
                            activo -> "Pausar"
                            pausado -> "Continuar"
                            else -> "Iniciar"
                        }
                    )
                }

                OutlinedButton(
                    onClick = {
                        alarmas.cancelar(id, correo)
                        estado = alarmas.leer(id)
                        restante = 0
                    }
                ) {
                    Text("Cancelar")
                }
            }

            if (Build.VERSION.SDK_INT >= 31 &&
                !context.getSystemService(
                    AlarmManager::class.java
                ).canScheduleExactAlarms()
            ) {
                Text(
                    "Android puede retrasar el aviso en segundo plano.",
                    fontSize = 12.sp
                )
            }
        }
    }
}