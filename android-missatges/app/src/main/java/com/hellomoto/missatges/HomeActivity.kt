package com.hellomoto.missatges

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Calendar

/** Pantalla d'inici del mòbil. Mantenir premut el rellotge obre la configuració. */
class HomeActivity : Base() {

    private val tic = object : Runnable {
        override fun run() { render(); h.postDelayed(this, 30_000) }
    }

    override fun onResume() {
        super.onResume()
        h.postDelayed(tic, 30_000)
        // Si encara no s'ha activat, obrim directament la configuració
        if (!Prefs.enabled(this)) obre(MainActivity::class.java)
    }

    override fun onPause() {
        h.removeCallbacks(tic)
        super.onPause()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() { /* és la pantalla d'inici */ }

    override fun render() {
        window.statusBarColor = 0xFF0B3D4F.toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(0xFF0B3D4F.toInt(), 0xFF1F6F62.toInt(), 0xFF3E8E7E.toInt())
            )
            setPadding(dp(24), dp(50), dp(24), dp(30))
        }
        val cal = Calendar.getInstance()
        val hh = String.format("%02d:%02d", cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
        val rellotge = Ui.text(this, hh, 72f, Color.WHITE).apply {
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            gravity = Gravity.CENTER
            setOnLongClickListener { obre(MainActivity::class.java); true }
        }
        root.addView(rellotge)
        val dies = arrayOf("diumenge", "dilluns", "dimarts", "dimecres", "dijous", "divendres", "dissabte")
        root.addView(Ui.text(this, dies[cal.get(Calendar.DAY_OF_WEEK) - 1] + " · " + Guio.jo, 18f, 0xFFD8F3EC.toInt()).apply { gravity = Gravity.CENTER })
        root.addView(View(this), Ui.lp(1, 0, 1f))

        val apps = listOf(
            Quad("💬", "Xats", 0xFF25B24A.toInt(), Store.nousXats(this)) { obre(XatsActivity::class.java) },
            Quad("📸", "Xarxa", 0xFFD81B60.toInt(), Store.nousXarxa(this)) { obre(XarxaActivity::class.java) },
            Quad("🎬", "Clips", 0xFF212121.toInt(), Store.nousClips(this)) { obre(ClipsActivity::class.java) },
            Quad("🔔", "Avisos", 0xFFFB8C00.toInt(), Store.nousAvisos(this)) { obre(AvisosActivity::class.java) }
        )
        for (fila in apps.chunked(2)) {
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
            fila.forEach { a -> row.addView(icona(a), Ui.lp(dp(150), dp(150)).apply { setMargins(dp(14), dp(14), dp(14), dp(14)) }) }
            root.addView(row)
        }
        root.addView(View(this), Ui.lp(1, 0, 1f))
        setContentView(root)
    }

    private class Quad(val emo: String, val nom: String, val color: Int, val nous: Int, val obrir: () -> Unit)

    private fun icona(a: Quad): View {
        val f = FrameLayout(this)
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        val quadre = TextView(this).apply {
            text = a.emo
            textSize = 46f
            gravity = Gravity.CENTER
            background = Ui.round(a.color, dp(28).toFloat())
        }
        col.addView(quadre, Ui.lp(dp(108), dp(108)))
        col.addView(Ui.text(this, a.nom, 16f, Color.WHITE, true).apply { gravity = Gravity.CENTER; setPadding(0, dp(6), 0, 0) })
        f.addView(col, FrameLayout.LayoutParams(Ui.MATCH, Ui.MATCH))
        Ui.badge(this, a.nous)?.let { b ->
            f.addView(b, FrameLayout.LayoutParams(Ui.WRAP, Ui.WRAP, Gravity.TOP or Gravity.END).apply { setMargins(0, dp(2), dp(8), 0) })
        }
        f.setOnClickListener { a.obrir() }
        return f
    }
}
