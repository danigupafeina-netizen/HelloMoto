package com.hellomoto.missatges

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        if (Prefs.enabled(c)) {
            try { ListenerService.start(c) } catch (_: Exception) {}
        }
    }
}
