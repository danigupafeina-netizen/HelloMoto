package com.hellomoto.missatges

import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView

class XatsActivity : Base() {
    override fun render() {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(Color.WHITE) }
        root.addView(capcalera("Xats", enrere = { finish() }))
        val llista = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val xats = Store.xats()
        if (xats.isEmpty()) llista.addView(buit("Encara no hi ha cap xat"))
        for (nom in xats) {
            val msgs = Store.xat(nom)
            val ult = msgs.last()
            val info = Guio.xatInfo(nom)
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(14), dp(12), dp(14), dp(12))
                setOnClickListener { obre(XatActivity::class.java, "xat" to nom) }
            }
            row.addView(Ui.avatar(this, nom, info.icona, 54))
            val mid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, dp(8), 0) }
            mid.addView(Ui.text(this, nom, 17f, Color.BLACK, true))
            val qui = Store.escrivint[nom]
            val prev = when {
                qui != null -> (if (info.grup) "$qui està " else "") + "escrivint…"
                ult.item.meu -> "✓✓ " + Ui.preview(ult.item)
                info.grup -> ult.item.de + ": " + Ui.preview(ult.item)
                else -> Ui.preview(ult.item)
            }
            mid.addView(Ui.text(this, prev, 15f, if (qui != null) 0xFF25B24A.toInt() else Ui.GRIS).apply { maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END })
            row.addView(mid, Ui.lp(0, Ui.WRAP, 1f))
            val dreta = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.END }
            val nous = Store.nouXat(this, nom)
            dreta.addView(Ui.text(this, Ui.hora(ult.hora), 12f, if (nous > 0) 0xFF25B24A.toInt() else Ui.GRIS))
            Ui.badge(this, nous)?.let { dreta.addView(it) }
            row.addView(dreta)
            llista.addView(row)
            llista.addView(View(this).apply { setBackgroundColor(0xFFEEEEEE.toInt()) }, Ui.lp(Ui.MATCH, 1).apply { marginStart = dp(80) })
        }
        root.addView(ScrollView(this).apply { addView(llista) }, Ui.lp(Ui.MATCH, 0, 1f))
        setContentView(root)
    }
}
