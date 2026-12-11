package com.hellomoto.missatges

import android.graphics.Color
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.MediaController
import android.widget.TextView
import android.widget.VideoView

/** Foto o vídeo a pantalla completa. */
class MediaActivity : Base() {
    private var video: VideoView? = null
    private var construit = false

    override fun render() {
        if (construit) return
        construit = true
        window.statusBarColor = Color.BLACK
        val img = intent?.getStringExtra("imatge") ?: ""
        val vid = intent?.getStringExtra("video") ?: ""
        val text = intent?.getStringExtra("text") ?: ""
        val root = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
        if (vid.isNotEmpty()) {
            val f = Media.file(this, vid)
            val vv = VideoView(this)
            video = vv
            root.addView(vv, FrameLayout.LayoutParams(Ui.MATCH, Ui.WRAP, Gravity.CENTER))
            val mc = MediaController(this)
            mc.setAnchorView(vv)
            vv.setMediaController(mc)
            vv.setVideoPath(f.path)
            vv.setOnPreparedListener { _ -> Ui.videoPlaying = true; vv.start() }
            vv.setOnCompletionListener { _ -> Ui.videoPlaying = false }
            vv.setOnErrorListener { _, _, _ -> Ui.videoPlaying = false; false }
        } else {
            root.addView(ImageView(this).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
                setImageBitmap(Media.bitmap(this@MediaActivity, img, 1600))
            }, FrameLayout.LayoutParams(Ui.MATCH, Ui.MATCH))
        }
        if (text.isNotEmpty()) {
            root.addView(Ui.text(this, text, 16f, Color.WHITE, true).apply {
                setPadding(dp(16), dp(14), dp(60), dp(14))
                setBackgroundColor(0x88000000.toInt())
            }, FrameLayout.LayoutParams(Ui.MATCH, Ui.WRAP, Gravity.TOP))
        }
        root.addView(TextView(this).apply {
            this.text = "✕"
            textSize = 26f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setOnClickListener { _ -> finish() }
        }, FrameLayout.LayoutParams(dp(56), dp(56), Gravity.TOP or Gravity.END))
        setContentView(root)
    }

    override fun onPause() {
        Ui.videoPlaying = false
        video?.pause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        video?.let { if (!it.isPlaying) it.start() }
    }

    override fun onDestroy() {
        Ui.videoPlaying = false
        video?.stopPlayback()
        super.onDestroy()
    }
}
