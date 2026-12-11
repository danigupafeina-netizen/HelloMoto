package com.hellomoto.missatges

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator

/** Fa arribar els elements d'una fase, un darrere l'altre. */
object Reproductor {
    private val h = Handler(Looper.getMainLooper())
    private var cua = ArrayList<Item>()
    private var ctx: Context? = null
    private var anterior: Item? = null
    private var nNotif = 100

    fun play(c: Context, faseId: String) = h.post {
        val app = c.applicationContext
        ctx = app
        Store.load(app)
        val fase = Guio.fase(faseId) ?: return@post
        val g = Prefs.grup(app)
        val nous = fase.items.filter { it.per(g) && !Store.te(it.key) && cua.none { q -> q.key == it.key } }
        val buida = cua.isEmpty()
        cua.addAll(nous)
        Store.estat = "$faseId en curs"
        Mqtt.evt("inici", faseId)
        if (buida) programa()
    }

    fun reset(c: Context) = h.post {
        h.removeCallbacksAndMessages(null)
        cua.clear()
        anterior = null
        Store.estat = ""
        Store.reset(c.applicationContext)
        Mqtt.evt("reset")
    }

    private fun programa() {
        val seg = cua.firstOrNull()
        if (seg == null) {
            val f = anterior?.fase ?: ""
            Store.estat = if (f.isNotEmpty()) "$f acabada" else ""
            Mqtt.evt("fi", f)
            return
        }
        val prev = anterior
        val mateixXat = prev != null && prev.tipus == "xat" && seg.tipus == "xat" && prev.xat == seg.xat
        val segons: Double = seg.espera ?: (if (mateixXat) 3.0 else 5.0)
        val escriu = seg.tipus == "xat" && !seg.meu && segons >= 1.0
        if (escriu) {
            Store.escrivint[seg.xat] = seg.de
            Store.changed()
        }
        h.postDelayed({ lliura(seg) }, (segons * 1000).toLong())
    }

    private fun lliura(it: Item) {
        // No interrompem un vídeo: esperem que acabi
        if (Ui.videoPlaying) {
            h.postDelayed({ lliura(it) }, 1000)
            return
        }
        val c = ctx ?: return
        if (cua.firstOrNull()?.key != it.key) return
        cua.removeAt(0)
        Store.escrivint.remove(it.xat)
        Store.add(c, it)
        anterior = it
        avisa(c, it)
        Mqtt.evt("item", it.key)
        programa()
    }

    private fun avisa(c: Context, it: Item) {
        val i: Intent = when (it.tipus) {
            "xat" -> Intent(c, XatActivity::class.java).putExtra("xat", it.xat)
            "post", "story" -> Intent(c, XarxaActivity::class.java)
            "clip" -> Intent(c, ClipsActivity::class.java)
            "video" -> Intent(c, MediaActivity::class.java).putExtra("video", it.video).putExtra("text", it.titol).putExtra("auto", "1")
            "popup" -> Intent(c, PopupActivity::class.java).putExtra("key", it.key)
            else -> Intent(c, HomeActivity::class.java)
        }
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)

        if (!it.meu) {
            so(c)
            vibra(c)
        }

        // Si ja som a la mateixa pantalla, només s'actualitza
        val cur = Ui.current
        val mateixa = when (it.tipus) {
            "xat" -> cur is XatActivity && cur.nomXat() == it.xat
            "post", "story" -> cur is XarxaActivity
            "clip" -> cur is ClipsActivity
            else -> false
        }
        if (mateixa) return

        Notifs.ensure(c)
        val pi = PendingIntent.getActivity(c, nNotif, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val titol = when (it.tipus) {
            "xat" -> if (Guio.xatInfo(it.xat).grup && !it.meu) "${it.de} @ ${it.xat}" else it.xat
            "popup" -> it.app
            "video" -> it.titol
            else -> "@" + it.autor
        }
        val text = when (it.tipus) {
            "popup" -> it.titol
            "story" -> "Ha publicat una història"
            else -> Ui.preview(it)
        }
        val n = Notification.Builder(c, Notifs.CH_MSG)
            .setSmallIcon(android.R.drawable.stat_notify_chat)
            .setContentTitle(titol)
            .setContentText(text)
            .setCategory(Notification.CATEGORY_MESSAGE)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setFullScreenIntent(pi, true)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        try { c.getSystemService(NotificationManager::class.java).notify(nNotif++, n) } catch (_: Exception) {}
        try { c.startActivity(i) } catch (_: Exception) {}
    }

    private fun so(c: Context) {
        try {
            RingtoneManager.getRingtone(c, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))?.play()
        } catch (_: Exception) {}
    }

    @Suppress("DEPRECATION")
    private fun vibra(c: Context) {
        val v = c.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
        if (v.hasVibrator()) v.vibrate(VibrationEffect.createOneShot(250, VibrationEffect.DEFAULT_AMPLITUDE))
    }
}
