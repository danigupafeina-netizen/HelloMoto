package com.hellomoto.missatges

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Ui {
    @Volatile var current: Activity? = null
    @Volatile var videoPlaying = false

    const val VERD = 0xFF1F6F62.toInt()
    const val VERD_CLAR = 0xFFDCF7C5.toInt()
    const val FONS_XAT = 0xFFEFE7DE.toInt()
    const val GRIS = 0xFF667781.toInt()
    private val PALETA = intArrayOf(
        0xFFE53935.toInt(), 0xFF8E24AA.toInt(), 0xFF3949AB.toInt(), 0xFF00897B.toInt(),
        0xFFF4511E.toInt(), 0xFF6D4C41.toInt(), 0xFF1E88E5.toInt(), 0xFFC0CA33.toInt()
    )

    private val fmt = SimpleDateFormat("HH:mm", Locale.getDefault())
    fun hora(t: Long): String = fmt.format(Date(t))

    fun dp(c: Context, v: Int): Int = (v * c.resources.displayMetrics.density).toInt()

    fun circle(color: Int) = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(color)
    }

    fun round(color: Int, r: Float) = GradientDrawable().apply {
        cornerRadius = r
        setColor(color)
    }

    fun color(nom: String): Int = PALETA[Math.abs(nom.hashCode()) % PALETA.size]

    /** Cercle amb una emoji o la inicial del nom. */
    fun avatar(c: Context, nom: String, icona: String, mida: Int): TextView = TextView(c).apply {
        text = icona.ifEmpty { nom.trim().take(1).uppercase() }
        textSize = if (icona.isNotEmpty()) mida * 0.22f else mida * 0.18f
        setTextColor(Color.WHITE)
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        background = circle(if (icona.isNotEmpty()) 0xFFDFE5E7.toInt() else color(nom))
        layoutParams = LinearLayout.LayoutParams(dp(c, mida), dp(c, mida))
    }

    fun num(n: Long): String = when {
        n >= 1_000_000 -> String.format(Locale.US, "%.1f M", n / 1_000_000.0).replace('.', ',')
        n >= 10_000 -> String.format(Locale.US, "%.1f k", n / 1000.0).replace('.', ',')
        else -> n.toString()
    }

    fun text(c: Context, s: String, size: Float, color: Int = Color.BLACK, bold: Boolean = false): TextView =
        TextView(c).apply {
            text = s
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }

    fun badge(c: Context, n: Int): View? {
        if (n <= 0) return null
        return TextView(c).apply {
            text = if (n > 99) "99+" else n.toString()
            textSize = 12f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(c, 7), dp(c, 2), dp(c, 7), dp(c, 2))
            background = round(0xFF25B24A.toInt(), dp(c, 12).toFloat())
        }
    }

    fun lp(w: Int, h: Int, weight: Float = 0f) = LinearLayout.LayoutParams(w, h, weight)
    const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
    const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

    fun preview(it: Item): String = when {
        it.video.isNotEmpty() -> "🎥 Vídeo" + if (it.text.isNotEmpty()) " · ${it.text}" else ""
        it.imatge.isNotEmpty() -> "📷 Foto" + if (it.text.isNotEmpty()) " · ${it.text}" else ""
        it.veu.isNotEmpty() -> "🎤 Nota de veu"
        else -> it.text
    }
}
