package com.hellomoto.missatges

import android.graphics.Color
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView

/** Pop-up a pantalla completa (anuncis, alertes, apps...). */
class PopupActivity : Base() {
    override fun render() {
        val key = intent?.getStringExtra("key") ?: ""
        val p = Guio.item(key)
        if (p == null) { finish(); return }
        Store.marca(this, "avisos")
        window.statusBarColor = Color.BLACK
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(0xEE000000.toInt())
            setPadding(dp(18), dp(24), dp(18), dp(24))
        }
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(16))
            background = Ui.round(Color.WHITE, dp(22).toFloat())
        }
        val cap = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        cap.addView(Ui.text(this, p.icona.ifEmpty { "🔔" }, 22f))
        cap.addView(Ui.text(this, "  " + p.app.uppercase(), 13f, Ui.GRIS, true), Ui.lp(0, Ui.WRAP, 1f))
        cap.addView(Ui.text(this, "ara", 13f, Ui.GRIS))
        card.addView(cap)
        card.addView(Ui.text(this, p.titol, 22f, Color.BLACK, true).apply { setPadding(0, dp(10), 0, dp(4)) })
        if (p.text.isNotEmpty()) card.addView(Ui.text(this, p.text, 17f, 0xFF333333.toInt()).apply { setPadding(0, 0, 0, dp(10)) })
        if (p.imatge.isNotEmpty()) {
            card.addView(ImageView(this).apply {
                adjustViewBounds = true
                scaleType = ImageView.ScaleType.FIT_CENTER
                setImageBitmap(Media.bitmap(this@PopupActivity, p.imatge, 1080))
                setOnClickListener { _ -> obre(MediaActivity::class.java, "imatge" to p.imatge) }
            }, Ui.lp(Ui.MATCH, Ui.WRAP))
        }
        val ok = Ui.text(this, "D'acord", 18f, Color.WHITE, true).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(14), 0, dp(14))
            background = Ui.round(Ui.VERD, dp(14).toFloat())
            setOnClickListener { _ -> finish() }
        }
        card.addView(ok, Ui.lp(Ui.MATCH, Ui.WRAP).apply { topMargin = dp(14) })
        root.addView(ScrollView(this).apply { addView(card) }, Ui.lp(Ui.MATCH, Ui.WRAP))
        setContentView(root)
    }
}
