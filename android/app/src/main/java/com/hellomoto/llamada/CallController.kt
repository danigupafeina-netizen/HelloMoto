package com.hellomoto.llamada

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator

/** Toda la lógica de la llamada: tono, vibración, audio y avisos al mando. */
object CallController {
    enum class State { IDLE, RINGING, DECLINED, ACTIVE, ENDED }

    interface Ui { fun render(state: State, text: String) }

    @Volatile var state = State.IDLE
        private set
    var text = ""
        private set
    var ui: Ui? = null

    private const val NOTIF_CALL = 2

    /** Les tres trucades: qui truca i l'àudio que sona en contestar. */
    private val NOMS = listOf("Dr. House", "Dr. Consum", "Dr. Villarroya")
    private val VEUS = listOf(R.raw.voz1, R.raw.voz2, R.raw.voz3)
    @Volatile var actual = 1
        private set

    fun nom(): String = NOMS[actual - 1]
    private val h = Handler(Looper.getMainLooper())
    private var ctx: Context? = null
    private var ring: MediaPlayer? = null
    private var voz: MediaPlayer? = null
    private var testing = false

    private val reRing = Runnable { ctx?.let { incoming(it, testing, actual) } }
    private val endLater = Runnable { end("llamada finalizada") }
    private val toIdle = Runnable { if (state == State.ENDED) set(State.IDLE, "") }

    private fun onMain(f: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) f() else h.post(f)
    }

    private fun set(s: State, t: String) {
        state = s
        text = t
        ui?.render(s, t)
    }

    fun incoming(c: Context, test: Boolean = false, n: Int = 1): Unit = onMain {
        if (state == State.RINGING || state == State.ACTIVE) return@onMain
        actual = n.coerceIn(1, NOMS.size)
        val app = c.applicationContext
        ctx = app
        testing = test
        h.removeCallbacks(reRing)
        h.removeCallbacks(endLater)
        h.removeCallbacks(toIdle)
        set(State.RINGING, "llamada entrante…")
        ring = player(app, R.raw.tono, true)?.also { it.start() }
        vibrate(app, true)
        showCallUi(app)
        Mqtt.evt("ringing")
    }

    fun answer(): Unit = onMain {
        if (state != State.RINGING) return@onMain
        val app = ctx ?: return@onMain
        stopRing(app)
        set(State.ACTIVE, "en llamada…")
        Mqtt.evt("answered")
        voz = player(app, VEUS[actual - 1], false)
        val p = voz
        if (p == null) {
            end("llamada finalizada")
        } else {
            p.setOnCompletionListener { end("llamada finalizada") }
            p.start()
        }
    }

    fun decline(): Unit = onMain {
        if (state != State.RINGING) return@onMain
        val app = ctx ?: return@onMain
        stopRing(app)
        set(State.DECLINED, "llamada rechazada")
        Mqtt.evt("declined")
        // Igual que la web: vuelve a sonar a los 5 segundos
        h.postDelayed(if (testing) endLater else reRing, 5000)
    }

    /** Orden «Cortar llamada» del mando. */
    fun remoteStop(): Unit = onMain {
        if (state == State.RINGING || state == State.ACTIVE || state == State.DECLINED) {
            end("llamada finalizada")
        }
    }

    fun end(t: String): Unit = onMain {
        h.removeCallbacks(reRing)
        h.removeCallbacks(endLater)
        ctx?.let { stopRing(it) }
        voz?.let { p ->
            try { p.stop() } catch (_: Exception) {}
            p.release()
        }
        voz = null
        set(State.ENDED, t)
        Mqtt.evt("ended")
        h.postDelayed(toIdle, 2000)
    }

    private fun stopRing(c: Context) {
        ring?.let { p ->
            try { p.stop() } catch (_: Exception) {}
            p.release()
        }
        ring = null
        vibrate(c, false)
        c.getSystemService(NotificationManager::class.java).cancel(NOTIF_CALL)
    }

    private fun player(c: Context, res: Int, loop: Boolean): MediaPlayer? = try {
        MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            c.resources.openRawResourceFd(res).use { fd ->
                setDataSource(fd.fileDescriptor, fd.startOffset, fd.length)
            }
            isLooping = loop
            prepare()
        }
    } catch (_: Exception) {
        null
    }

    @Suppress("DEPRECATION")
    private fun vibrate(c: Context, on: Boolean) {
        val v = c.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
        if (!v.hasVibrator()) return
        if (on) v.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 800, 600), 0)) else v.cancel()
    }

    private fun showCallUi(c: Context) {
        Notifs.ensure(c)
        val i = Intent(c, CallActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        val pi = PendingIntent.getActivity(
            c, 0, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val n = Notification.Builder(c, Notifs.CH_CALL)
            .setSmallIcon(android.R.drawable.sym_call_incoming)
            .setContentTitle(nom())
            .setContentText("Llamada entrante")
            .setCategory(Notification.CATEGORY_CALL)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setFullScreenIntent(pi, true)
            .setContentIntent(pi)
            .setOngoing(true)
            .build()
        try {
            c.getSystemService(NotificationManager::class.java).notify(NOTIF_CALL, n)
        } catch (_: Exception) {}
        // Con el permiso «Mostrar sobre otras apps» se abre a pantalla completa
        // aunque la tablet esté desbloqueada y con otra app delante.
        try { c.startActivity(i) } catch (_: Exception) {}
    }
}
