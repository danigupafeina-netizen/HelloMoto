package com.hellomoto.llamada

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView

/** Pantalla de llamada entrante, también por encima de la pantalla de bloqueo. */
class CallActivity : Activity(), CallController.Ui {

    private lateinit var name: TextView
    private lateinit var sub: TextView
    private lateinit var btns: LinearLayout
    private var pulse: ObjectAnimator? = null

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
        setContentView(build())
        hideBars()
    }

    override fun onResume() {
        super.onResume()
        CallController.ui = this
        hideBars()
        render(CallController.state, CallController.text)
    }

    override fun onPause() {
        if (CallController.ui === this) CallController.ui = null
        super.onPause()
    }

    override fun onDestroy() {
        pulse?.cancel()
        super.onDestroy()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // Durante la llamada no se sale con «atrás»
    }

    override fun render(state: CallController.State, text: String) {
        if (state == CallController.State.IDLE) {
            finish()
            return
        }
        name.text = CallController.nom()
        sub.text = text
        btns.visibility = if (state == CallController.State.RINGING) View.VISIBLE else View.INVISIBLE
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun circle(color: Int) = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(color)
    }

    private fun roundBtn(label: String, color: Int, onTap: () -> Unit) = TextView(this).apply {
        text = label
        textSize = 30f
        setTextColor(Color.WHITE)
        gravity = Gravity.CENTER
        background = circle(color)
        isClickable = true
        setOnClickListener { onTap() }
    }

    private fun build(): View {
        val wrap = ViewGroup.LayoutParams.WRAP_CONTENT
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setBackgroundColor(0xFF0D0D12.toInt())
            setPadding(dp(24), dp(90), dp(24), dp(70))
        }
        val avatar = TextView(this).apply {
            text = "🩺"
            textSize = 48f
            gravity = Gravity.CENTER
            background = circle(0xFF2B2B36.toInt())
        }
        root.addView(avatar, LinearLayout.LayoutParams(dp(120), dp(120)).apply { bottomMargin = dp(20) })

        name = TextView(this).apply {
            textSize = 32f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
        }
        root.addView(name, LinearLayout.LayoutParams(wrap, wrap))

        sub = TextView(this).apply {
            textSize = 18f
            setTextColor(0xFFB4B4C0.toInt())
            gravity = Gravity.CENTER
        }
        root.addView(sub, LinearLayout.LayoutParams(wrap, wrap).apply { topMargin = dp(6) })

        root.addView(View(this), LinearLayout.LayoutParams(1, 0, 1f))

        btns = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        val no = roundBtn("✕", 0xFFE5484D.toInt()) { CallController.decline() }
        val ok = roundBtn("✆", 0xFF2FB344.toInt()) { CallController.answer() }
        btns.addView(no, LinearLayout.LayoutParams(dp(76), dp(76)).apply { marginEnd = dp(45) })
        btns.addView(ok, LinearLayout.LayoutParams(dp(76), dp(76)).apply { marginStart = dp(45) })
        root.addView(btns, LinearLayout.LayoutParams(wrap, wrap))

        pulse = ObjectAnimator.ofPropertyValuesHolder(
            ok,
            PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.1f),
            PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.1f)
        ).apply {
            duration = 500
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            start()
        }
        return root
    }

    @Suppress("DEPRECATION")
    private fun hideBars() {
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            )
    }
}
