package com.hellomoto.llamada

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context

object Notifs {
    const val CH_SERVICE = "servicio"
    const val CH_CALL = "llamada"

    fun ensure(c: Context) {
        val nm = c.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CH_SERVICE, "App en espera", NotificationManager.IMPORTANCE_LOW).apply {
                setShowBadge(false)
            }
        )
        nm.createNotificationChannel(
            NotificationChannel(CH_CALL, "Llamadas", NotificationManager.IMPORTANCE_HIGH).apply {
                setSound(null, null)          // el tono lo pone la app
                enableVibration(false)        // la vibración también
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                setBypassDnd(true)
            }
        )
    }
}
