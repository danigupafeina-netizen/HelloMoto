package com.hellomoto.missatges

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.wifi.WifiManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager

/** Escolta el comandament encara que l'app estigui tancada. */
class ListenerService : Service() {

    companion object {
        @Volatile var running = false
            private set

        fun start(c: Context) {
            c.startForegroundService(Intent(c, ListenerService::class.java))
        }

        fun stop(c: Context) {
            c.stopService(Intent(c, ListenerService::class.java))
        }
    }

    private var wake: PowerManager.WakeLock? = null
    private var wifi: WifiManager.WifiLock? = null

    override fun onCreate() {
        super.onCreate()
        Notifs.ensure(this)
        val open = PendingIntent.getActivity(
            this, 1, Intent(this, HomeActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val n = Notification.Builder(this, Notifs.CH_SERVICE)
            .setSmallIcon(android.R.drawable.stat_notify_chat)
            .setContentTitle("Mòbil a punt")
            .setContentText("Esperant el comandament")
            .setContentIntent(open)
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(1, n)
        }
        running = true
        Media.ensure(this)
        Store.load(this)

        wake = (getSystemService(Context.POWER_SERVICE) as PowerManager)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "mobil:escolta").apply {
                setReferenceCounted(false)
                acquire()
            }
        @Suppress("DEPRECATION")
        wifi = (applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager)
            .createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF, "mobil:wifi").apply {
                setReferenceCounted(false)
                acquire()
            }

        Mqtt.onCommand = { d ->
            when (d.optString("cmd", "")) {
                "fase" -> Reproductor.play(applicationContext, d.optString("fase", ""))
                "reset" -> Reproductor.reset(applicationContext)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Mqtt.ensure(Prefs.code(this), Prefs.grup(this))
        return START_STICKY
    }

    override fun onDestroy() {
        running = false
        Mqtt.onCommand = null
        Mqtt.stop()
        try { wake?.release() } catch (_: Exception) {}
        try { wifi?.release() } catch (_: Exception) {}
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
