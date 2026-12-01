package com.example.proyectomartini.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import androidx.core.app.NotificationCompat

internal data class CuentaCocina(
    val fin: Long = 0,
    val pausa: Long = 0,
    val terminado: Boolean = false
) {
    fun restante(ahora: Long = SystemClock.elapsedRealtime()): Long {
        return if (fin > 0) {
            (fin - ahora).coerceAtLeast(0)
        } else {
            pausa
        }
    }
}

internal class CocinaAlarmas(private val context: Context) {

    private val ajustes = context.getSharedPreferences(
        "temporizadores_cocina",
        Context.MODE_PRIVATE
    )

    private val alarmas =
        context.getSystemService(AlarmManager::class.java)

    fun leer(id: String) = CuentaCocina(
        ajustes.getLong("$id/fin", 0),
        ajustes.getLong("$id/pausa", 0),
        ajustes.getBoolean("$id/listo", false)
    )

    private fun guardar(id: String, estado: CuentaCocina) {
        ajustes.edit()
            .putLong("$id/fin", estado.fin)
            .putLong("$id/pausa", estado.pausa)
            .putBoolean("$id/listo", estado.terminado)
            .apply()
    }

    private fun aviso(
        id: String,
        correo: String,
        fin: Long
    ): PendingIntent {
        val intent = Intent(
            context,
            CocinaAlarmaReceiver::class.java
        ).setData(
            Uri.Builder()
                .scheme("martini")
                .authority("cocina")
                .appendPath(id)
                .build()
        ).putExtra("correo", correo)
            .putExtra("fin", fin)

        return PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun iniciar(
        id: String,
        correo: String,
        duracion: Long
    ) {
        require(duracion > 0)

        val fin = SystemClock.elapsedRealtime() + duracion
        val pendiente = aviso(id, correo, fin)

        guardar(id, CuentaCocina(fin = fin))

        try {
            if (Build.VERSION.SDK_INT < 31 ||
                alarmas.canScheduleExactAlarms()
            ) {
                alarmas.setExactAndAllowWhileIdle(
                    AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    fin,
                    pendiente
                )
            } else {
                alarmas.setAndAllowWhileIdle(
                    AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    fin,
                    pendiente
                )
            }
        } catch (_: SecurityException) {
            alarmas.setAndAllowWhileIdle(
                AlarmManager.ELAPSED_REALTIME_WAKEUP,
                fin,
                pendiente
            )
        }
    }

    fun pausar(id: String, correo: String) {
        val estado = leer(id)
        val restante = estado.restante()

        if (restante == 0L) {
            finalizar(id, correo, estado.fin)
            return
        }

        guardar(id, CuentaCocina(pausa = restante))
        alarmas.cancel(aviso(id, correo, 0))
    }

    fun cancelar(id: String, correo: String) {
        guardar(id, CuentaCocina())
        alarmas.cancel(aviso(id, correo, 0))
    }

    fun finalizar(id: String, correo: String, fin: Long) {
        if (fin <= 0 ||
            leer(id).fin != fin ||
            fin > SystemClock.elapsedRealtime()
        ) return

        guardar(id, CuentaCocina(terminado = true))

        val sesion = context.getSharedPreferences(
            "auth_master_martini",
            Context.MODE_PRIVATE
        )

        if (sesion.getString("correo", null) != correo ||
            sesion.getString("token", null) == null
        ) return

        val manager =
            context.getSystemService(NotificationManager::class.java)

        val canal = "cocina_temporizador"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(
                    canal,
                    "Temporizadores de cocina",
                    NotificationManager.IMPORTANCE_HIGH
                )
            )
        }

        val notificacion = NotificationCompat.Builder(
            context,
            canal
        )
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Master Martini")
            .setContentText("Tu temporizador de cocina ha terminado.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        try {
            manager.notify(id, 910, notificacion)
        } catch (_: SecurityException) {
            // El usuario no ha autorizado las notificaciones.
        }
    }
}

class CocinaAlarmaReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.data?.lastPathSegment ?: return
        val correo = intent.getStringExtra("correo") ?: return
        val fin = intent.getLongExtra("fin", 0)

        CocinaAlarmas(context).finalizar(id, correo, fin)
    }
}