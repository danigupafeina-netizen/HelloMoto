package com.hellomoto.missatges

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView

/** Base de totes les pantalles del mòbil. */
abstract class Base : Activity() {
    protected val h = Handler(Looper.getMainLooper())
    private val listener: () -> Unit = { h.post { if (!isFinishing) render() } }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }
        @Suppress("DEPRECATION")
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        )
        window.statusBarColor = Ui.VERD
        Media.ensure(this)
        Store.load(this)
        if (Prefs.enabled(this) && !ListenerService.running) {
            try { ListenerService.start(this) } catch (_: Exception) {}
        }
    }

    override fun onResume() {
        super.onResume()
        Ui.current = this
        Store.listeners.add(listener)
        render()
    }

    override fun onPause() {
        Store.listeners.remove(listener)
        if (Ui.current === this) Ui.current = null
        super.onPause()
    }

    abstract fun render()

    fun dp(v: Int) = Ui.dp(this, v)

    /** Barra superior verda amb fletxa enrere. */
    fun capcalera(titol: String, sub: String = "", icona: String? = null, enrere: (() -> Unit)? = null): LinearLayout {
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Ui.VERD)
            setPadding(dp(8), dp(10), dp(14), dp(10))
        }
        if (enrere != null) {
            val b = Ui.text(this, "←", 26f, Color.WHITE).apply {
                setPadding(dp(8), 0, dp(10), 0)
                setOnClickListener { enrere() }
            }
            bar.addView(b)
        } else {
            bar.addView(View(this), Ui.lp(dp(10), 1))
        }
        if (icona != null) {
            val av = Ui.avatar(this, titol, icona, 42)
            (av.layoutParams as LinearLayout.LayoutParams).marginEnd = dp(10)
            bar.addView(av)
        }
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        col.addView(Ui.text(this, titol, 20f, Color.WHITE, true))
        if (sub.isNotEmpty()) col.addView(Ui.text(this, sub, 14f, 0xFFD8F3EC.toInt()))
        bar.addView(col, Ui.lp(0, Ui.WRAP, 1f))
        return bar
    }

    fun obre(cls: Class<*>, vararg extres: Pair<String, String>) {
        val i = Intent(this, cls)
        extres.forEach { (k, v) -> i.putExtra(k, v) }
        startActivity(i)
    }

    fun buit(missatge: String): TextView = Ui.text(this, missatge, 16f, Ui.GRIS).apply {
        gravity = Gravity.CENTER
        setPadding(dp(30), dp(60), dp(30), dp(60))
    }
}
