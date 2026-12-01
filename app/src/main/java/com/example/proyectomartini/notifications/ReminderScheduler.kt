package com.example.proyectomartini.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.SystemClock

object ReminderScheduler {

    fun cancelar(context: Context, id: Long) {
        val intent = Intent(context, ReminderReceiver::class.java).apply { data = android.net.Uri.parse("martini://recordatorio/$id") }
        val pending = PendingIntent.getBroadcast(context, 1001, intent, PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE) ?: return
        (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pending)
        pending.cancel()
    }

    fun programar(
        context: Context,
        titulo: String,
        mensaje: String,
        segundos: Long = 10,
        id: Long = 0
    ) {
        val intent = Intent(
            context,
            ReminderReceiver::class.java
        ).apply {
            data = android.net.Uri.parse("martini://recordatorio/$id")
            putExtra("correo", context.getSharedPreferences("auth_master_martini", Context.MODE_PRIVATE).getString("correo", null))
            putExtra("titulo", titulo)
            putExtra("mensaje", mensaje)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = context.getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager

        val tiempo = SystemClock.elapsedRealtime() +
                segundos.coerceAtLeast(1) * 1000L

        alarmManager.setAndAllowWhileIdle(
            AlarmManager.ELAPSED_REALTIME_WAKEUP,
            tiempo,
            pendingIntent
        )
    }
}
