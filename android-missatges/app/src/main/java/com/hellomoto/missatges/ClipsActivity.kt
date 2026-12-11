package com.hellomoto.missatges

import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView

/** Vídeos curts. */
class ClipsActivity : Base() {
    override fun render() {
        Store.marca(this, "clips")
        window.statusBarColor = Color.BLACK
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(Color.BLACK) }
        val bar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(dp(8), dp(10), dp(14), dp(10)) }
        bar.addView(Ui.text(this, "←", 26f, Color.WHITE).apply { setPadding(dp(8), 0, dp(12), 0); setOnClickListener { finish() } })
        bar.addView(Ui.text(this, "Clips", 24f, Color.WHITE, true), Ui.lp(0, Ui.WRAP, 1f))
        bar.addView(Ui.text(this, "Per a tu", 16f, Color.WHITE, true))
        root.addView(bar)
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val clips = Store.deTipus("clip", "video").reversed()
        if (clips.isEmpty()) col.addView(buit("Encara no hi ha vídeos"))
        for (a in clips) col.addView(clip(a))
        root.addView(ScrollView(this).apply { addView(col) }, Ui.lp(Ui.MATCH, 0, 1f))
        setContentView(root)
    }

    private fun clip(a: Arribat): View {
        val c = a.item
        val v = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), dp(10), dp(12), dp(18)) }
        val f = FrameLayout(this)
        f.addView(ImageView(this).apply {
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            setImageBitmap(Media.thumb(this@ClipsActivity, c.video))
        }, FrameLayout.LayoutParams(Ui.MATCH, dp(460)))
        f.addView(Ui.text(this, "▶", 64f, Color.WHITE).apply { gravity = Gravity.CENTER }, FrameLayout.LayoutParams(Ui.MATCH, dp(460)))
        val titol = if (c.tipus == "video") c.titol else "@" + c.autor
        f.setOnClickListener { _ -> obre(MediaActivity::class.java, "video" to c.video, "text" to titol + if (c.text.isNotEmpty()) " · " + c.text else "") }
        v.addView(f)
        v.addView(Ui.text(this, titol, 16f, Color.WHITE, true).apply { setPadding(0, dp(8), 0, 0) })
        if (c.text.isNotEmpty()) v.addView(Ui.text(this, c.text, 15f, Color.WHITE))
        if (c.likes > 0) v.addView(Ui.text(this, (if (c.magrada) "♥ " else "♡ ") + Ui.num(c.likes) + "    💬 " + c.comentaris.size, 15f, if (c.magrada) 0xFFFF5252.toInt() else Color.WHITE).apply { setPadding(0, dp(4), 0, dp(2)) })
        for ((u, t) in c.comentaris) v.addView(Ui.text(this, "$u: $t", 14f, 0xFFBBBBBB.toInt()))
        return v
    }
}
