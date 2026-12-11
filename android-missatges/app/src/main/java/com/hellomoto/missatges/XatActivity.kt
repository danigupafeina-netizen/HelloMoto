package com.hellomoto.missatges

import android.content.Intent
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class XatActivity : Base() {
    private var nom = ""

    fun nomXat(): String = nom

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    override fun render() {
        nom = intent?.getStringExtra("xat") ?: ""
        Store.marca(this, "xat:$nom")
        val info = Guio.xatInfo(nom)
        val qui = Store.escrivint[nom]
        val msgs = Store.xat(nom)
        val sub = when {
            qui != null -> (if (info.grup) "$qui està " else "") + "escrivint…"
            info.grup -> (msgs.map { it.item.de }.filter { it != "jo" }.distinct() + "Tu").joinToString(", ")
            else -> "en línia"
        }
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(Ui.FONS_XAT) }
        root.addView(capcalera(nom, sub, info.icona, enrere = { obre(XatsActivity::class.java); finish() }))

        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(10), dp(10), dp(10), dp(10)) }
        col.addView(Ui.text(this, "AVUI", 12f, Ui.GRIS).apply {
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(4), dp(10), dp(4))
            background = Ui.round(0xFFE1F3FB.toInt(), dp(8).toFloat())
        }, Ui.lp(Ui.WRAP, Ui.WRAP).apply { gravity = Gravity.CENTER_HORIZONTAL; bottomMargin = dp(8) })
        for (a in msgs) col.addView(bombolla(a, info.grup))
        if (qui != null) {
            col.addView(Ui.text(this, "• • •", 18f, Ui.GRIS, true).apply {
                setPadding(dp(16), dp(8), dp(16), dp(8))
                background = Ui.round(Color.WHITE, dp(14).toFloat())
            }, Ui.lp(Ui.WRAP, Ui.WRAP).apply { topMargin = dp(4) })
        }
        val scroll = ScrollView(this).apply { addView(col) }
        root.addView(scroll, Ui.lp(Ui.MATCH, 0, 1f))

        // barra d'escriure (decorativa)
        val barra = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(6), dp(8), dp(8))
        }
        barra.addView(Ui.text(this, "😊   Missatge", 16f, Ui.GRIS).apply {
            setPadding(dp(16), dp(12), dp(16), dp(12))
            background = Ui.round(Color.WHITE, dp(24).toFloat())
        }, Ui.lp(0, Ui.WRAP, 1f))
        barra.addView(TextView(this).apply {
            text = "🎤"; textSize = 20f; gravity = Gravity.CENTER
            background = Ui.circle(Ui.VERD)
        }, Ui.lp(dp(48), dp(48)).apply { marginStart = dp(6) })
        root.addView(barra)
        setContentView(root)
        scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }
    }

    private fun bombolla(a: Arribat, grup: Boolean): View {
        val m = a.item
        val b = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), dp(6), dp(8), dp(5))
            background = Ui.round(if (m.meu) Ui.VERD_CLAR else Color.WHITE, dp(10).toFloat())
        }
        if (grup && !m.meu) b.addView(Ui.text(this, m.de, 14f, Ui.color(m.de), true))
        if (m.imatge.isNotEmpty()) {
            val iv = ImageView(this).apply {
                adjustViewBounds = true
                scaleType = ImageView.ScaleType.FIT_CENTER
                setImageBitmap(Media.bitmap(this@XatActivity, m.imatge, 720))
                setOnClickListener { obre(MediaActivity::class.java, "imatge" to m.imatge) }
            }
            b.addView(iv, Ui.lp(dp(250), Ui.WRAP).apply { bottomMargin = dp(4) })
        }
        if (m.video.isNotEmpty()) {
            val f = FrameLayout(this)
            f.addView(ImageView(this).apply {
                adjustViewBounds = true
                setImageBitmap(Media.thumb(this@XatActivity, m.video))
            }, FrameLayout.LayoutParams(dp(250), Ui.WRAP))
            f.addView(Ui.text(this, "▶", 36f, Color.WHITE).apply { gravity = Gravity.CENTER },
                FrameLayout.LayoutParams(dp(250), dp(140), Gravity.CENTER))
            f.setOnClickListener { obre(MediaActivity::class.java, "video" to m.video) }
            b.addView(f)
        }
        if (m.veu.isNotEmpty()) {
            b.addView(Ui.text(this, "▶  ━━━━━━━━━━  🎤", 17f, Ui.VERD).apply {
                setOnClickListener { obre(MediaActivity::class.java, "video" to m.veu, "text" to "Nota de veu de ${m.de}") }
            })
        }
        if (m.text.isNotEmpty()) b.addView(Ui.text(this, m.text, 16f, Color.BLACK))
        b.addView(Ui.text(this, Ui.hora(a.hora) + if (m.meu) "  ✓✓" else "", 11f, if (m.meu) 0xFF34B7F1.toInt() else Ui.GRIS).apply {
            gravity = Gravity.END
        }, Ui.lp(Ui.MATCH, Ui.WRAP))

        val fila = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = if (m.meu) Gravity.END else Gravity.START
            setPadding(0, dp(3), 0, dp(3))
        }
        if (m.meu) fila.addView(View(this), Ui.lp(dp(60), 1))
        fila.addView(b, Ui.lp(Ui.WRAP, Ui.WRAP))
        if (!m.meu) fila.addView(View(this), Ui.lp(dp(60), 1))
        return fila
    }
}
