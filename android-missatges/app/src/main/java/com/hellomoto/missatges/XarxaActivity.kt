package com.hellomoto.missatges

import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView

/** Xarxa social: stories a dalt i publicacions a sota. */
class XarxaActivity : Base() {
    override fun render() {
        Store.marca(this, "xarxa")
        window.statusBarColor = Color.BLACK
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(Color.WHITE) }
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(10), dp(14), dp(10))
        }
        bar.addView(Ui.text(this, "←", 26f, Color.BLACK).apply { setPadding(dp(8), 0, dp(12), 0); setOnClickListener { finish() } })
        bar.addView(Ui.text(this, "Xarxa", 26f, Color.BLACK).apply { typeface = Typeface.create("cursive", Typeface.BOLD) }, Ui.lp(0, Ui.WRAP, 1f))
        bar.addView(Ui.text(this, "♡   ✉", 22f, Color.BLACK))
        root.addView(bar)

        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        // stories
        val stories = Store.deTipus("story").reversed()
        val fila = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(dp(8), dp(4), dp(8), dp(10)) }
        val jo = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL; setPadding(dp(6), 0, dp(6), 0) }
        jo.addView(Ui.avatar(this, Guio.jo, "", 64))
        jo.addView(Ui.text(this, "La teva", 12f, Color.BLACK))
        fila.addView(jo)
        for (s in stories) {
            val st = s.item
            val c = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                setPadding(dp(6), 0, dp(6), 0)
                setOnClickListener { _ ->
                    if (st.video.isNotEmpty()) obre(MediaActivity::class.java, "video" to st.video, "text" to "@" + st.autor)
                    else obre(MediaActivity::class.java, "imatge" to st.imatge, "text" to "@" + st.autor)
                }
            }
            val av = Ui.avatar(this, st.autor, "", 64)
            av.background = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.OVAL
                setColor(Ui.color(st.autor))
                setStroke(dp(3), 0xFFD81B60.toInt())
            }
            c.addView(av)
            c.addView(Ui.text(this, st.autor.take(10), 12f, Color.BLACK))
            fila.addView(c)
        }
        col.addView(HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false; addView(fila) })
        col.addView(View(this).apply { setBackgroundColor(0xFFDDDDDD.toInt()) }, Ui.lp(Ui.MATCH, 1))

        val posts = Store.deTipus("post").reversed()
        if (posts.isEmpty()) col.addView(buit("Encara no hi ha publicacions"))
        for (p in posts) col.addView(post(p))

        root.addView(ScrollView(this).apply { addView(col) }, Ui.lp(Ui.MATCH, 0, 1f))
        setContentView(root)
    }

    private fun post(a: Arribat): View {
        val p = a.item
        val v = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(8), 0, dp(16)) }
        val cap = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(dp(12), 0, dp(12), dp(8)) }
        cap.addView(Ui.avatar(this, p.autor, "", 36))
        cap.addView(Ui.text(this, p.autor + if (p.meu) "  · Tu" else "", 15f, Color.BLACK, true).apply { setPadding(dp(10), 0, 0, 0) }, Ui.lp(0, Ui.WRAP, 1f))
        cap.addView(Ui.text(this, "⋯", 20f, Color.BLACK))
        v.addView(cap)
        if (p.imatge.isNotEmpty()) {
            v.addView(ImageView(this).apply {
                adjustViewBounds = true
                scaleType = ImageView.ScaleType.FIT_CENTER
                setImageBitmap(Media.bitmap(this@XarxaActivity, p.imatge, 1080))
                setOnClickListener { _ -> obre(MediaActivity::class.java, "imatge" to p.imatge) }
            }, Ui.lp(Ui.MATCH, Ui.WRAP))
        }
        if (p.video.isNotEmpty()) {
            v.addView(ImageView(this).apply {
                adjustViewBounds = true
                setImageBitmap(Media.thumb(this@XarxaActivity, p.video))
                setOnClickListener { _ -> obre(MediaActivity::class.java, "video" to p.video) }
            }, Ui.lp(Ui.MATCH, Ui.WRAP))
        }
        val accions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(dp(12), dp(8), dp(12), dp(4)) }
        accions.addView(Ui.text(this, if (p.magrada) "♥" else "♡", 26f, if (p.magrada) 0xFFE53935.toInt() else Color.BLACK))
        accions.addView(Ui.text(this, "   💬   ➤", 22f, Color.BLACK), Ui.lp(0, Ui.WRAP, 1f))
        accions.addView(Ui.text(this, "🔖", 22f, Color.BLACK))
        v.addView(accions)
        val padH = dp(12)
        val likes = p.likes + if (p.magrada) 0 else 0
        v.addView(Ui.text(this, Ui.num(likes) + " m'agrada" + if (p.magrada) " · A tu t'agrada" else "", 15f, Color.BLACK, true).apply { setPadding(padH, 0, padH, dp(2)) })
        if (p.meu && p.vistes > 0) v.addView(Ui.text(this, "👁 " + Ui.num(p.vistes) + " visualitzacions", 14f, Ui.GRIS).apply { setPadding(padH, 0, padH, dp(2)) })
        if (p.text.isNotEmpty()) v.addView(Ui.text(this, p.autor + "  " + p.text, 15f, Color.BLACK).apply { setPadding(padH, dp(2), padH, dp(4)) })
        for ((u, t) in p.comentaris) {
            v.addView(Ui.text(this, "$u  $t", 14f, 0xFF333333.toInt()).apply { setPadding(padH, dp(1), padH, dp(1)) })
        }
        v.addView(Ui.text(this, "Fa un moment", 12f, Ui.GRIS).apply { setPadding(padH, dp(4), padH, 0) })
        return v
    }
}
