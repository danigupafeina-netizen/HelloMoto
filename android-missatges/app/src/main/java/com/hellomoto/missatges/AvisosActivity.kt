package com.hellomoto.missatges

import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView

/** Llista de notificacions i pop-ups rebuts. */
class AvisosActivity : Base() {
    override fun render() {
        Store.marca(this, "avisos")
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(0xFFF2F2F2.toInt()) }
        root.addView(capcalera("Avisos", enrere = { finish() }))
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(10), dp(10), dp(10), dp(10)) }
        val avisos = Store.deTipus("popup").reversed()
        if (avisos.isEmpty()) col.addView(buit("No hi ha avisos"))
        for (a in avisos) {
            val p = a.item
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), dp(12), dp(12), dp(12))
                background = Ui.round(Color.WHITE, dp(16).toFloat())
                setOnClickListener { _ -> obre(PopupActivity::class.java, "key" to p.key) }
            }
            card.addView(Ui.text(this, p.icona.ifEmpty { "🔔" }, 30f).apply { gravity = Gravity.CENTER }, Ui.lp(dp(48), dp(48)))
            val t = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(10), 0, 0, 0) }
            t.addView(Ui.text(this, p.app + " · " + Ui.hora(a.hora), 13f, Ui.GRIS))
            t.addView(Ui.text(this, p.titol, 16f, Color.BLACK, true))
            t.addView(Ui.text(this, p.text, 14f, 0xFF444444.toInt()).apply { maxLines = 2 })
            card.addView(t, Ui.lp(0, Ui.WRAP, 1f))
            col.addView(card, Ui.lp(Ui.MATCH, Ui.WRAP).apply { bottomMargin = dp(8) })
        }
        root.addView(ScrollView(this).apply { addView(col) }, Ui.lp(Ui.MATCH, 0, 1f))
        setContentView(root)
    }
}
