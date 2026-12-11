package com.hellomoto.llamada

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Al encender la tablet (o al actualizar la app) vuelve a dejarla lista. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        if (Prefs.enabled(c)) {
            try { ListenerService.start(c) } catch (_: Exception) {}
        }
    }
}
