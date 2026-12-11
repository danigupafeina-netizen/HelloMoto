package com.hellomoto.missatges

import android.Manifest
import android.app.Activity
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import android.text.InputType
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/** Configuració (s'obre mantenint premut el rellotge de la pantalla d'inici). */
class MainActivity : Activity() {

    private class Perm(val label: String, val ok: () -> Boolean, val fix: () -> Unit)

    private val h = Handler(Looper.getMainLooper())
    private lateinit var code: EditText
    private lateinit var toggle: Button
    private lateinit var status: TextView
    private val grupBtns = mutableListOf<Button>()
    private val permButtons = mutableListOf<Pair<Button, Perm>>()

    private val tick = object : Runnable {
        override fun run() { refresh(); h.postDelayed(this, 2000) }
    }

    private val perms: List<Perm> by lazy {
        listOf(
            Perm("Notificacions",
                { Build.VERSION.SDK_INT < 33 || checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED },
                { if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1) }),
            Perm("Pantalla completa",
                { Build.VERSION.SDK_INT < 34 || getSystemService(NotificationManager::class.java).canUseFullScreenIntent() },
                { if (Build.VERSION.SDK_INT >= 34) open(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT) }),
            Perm("Mostrar sobre altres apps",
                { Settings.canDrawOverlays(this) },
                { open(Settings.ACTION_MANAGE_OVERLAY_PERMISSION) }),
            Perm("Sense estalvi de bateria",
                { getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(packageName) },
                { open(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS) })
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Media.ensure(this)
        Store.load(this)
        setContentView(build())
    }

    override fun onResume() { super.onResume(); h.post(tick) }
    override fun onPause() { h.removeCallbacks(tick); save(); super.onPause() }

    private fun save() {
        Prefs.setCode(this, code.text.toString().trim().ifEmpty { "hellomoto2026" })
    }

    private fun open(action: String) {
        try {
            startActivity(Intent(action, Uri.parse("package:$packageName")))
        } catch (_: Exception) {
            try { startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))) } catch (_: Exception) {}
        }
    }

    private fun reinicia() {
        save()
        if (ListenerService.running) {
            Mqtt.ensure(Prefs.code(this), Prefs.grup(this))
        }
    }

    private fun refresh() {
        permButtons.forEach { (b, p) ->
            val ok = p.ok()
            b.text = if (ok) "✓ ${p.label}" else "Activar: ${p.label}"
            b.isEnabled = !ok
        }
        val g = Prefs.grup(this)
        grupBtns.forEachIndexed { i, b -> b.text = (if (i + 1 == g) "● " else "") + "Grup ${i + 1}" }
        if (ListenerService.running) {
            toggle.text = "Desactivar"
            status.text = (if (Mqtt.anyConnected()) "A punt. Esperant el comandament.\n" else "Connectant…\n") +
                "Tablet del grup $g · " + Mqtt.statusText() + if (Store.estat.isNotEmpty()) "\n" + Store.estat else ""
        } else {
            toggle.text = "Activar: deixar a punt"
            status.text = "Desactivada: no rebrà res."
        }
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun build(): ScrollView {
        val match = ViewGroup.LayoutParams.MATCH_PARENT
        val wrap = ViewGroup.LayoutParams.WRAP_CONTENT
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(24), dp(32), dp(24), dp(32)) }
        fun text(s: String, size: Float, bold: Boolean = false, top: Int = 0) = TextView(this).apply {
            text = s; textSize = size; if (bold) typeface = Typeface.DEFAULT_BOLD
        }.also { col.addView(it, LinearLayout.LayoutParams(match, wrap).apply { topMargin = dp(top) }) }
        fun button(s: String, top: Int = 10, onTap: () -> Unit) = Button(this).apply {
            text = s; isAllCaps = false; setOnClickListener { onTap() }
        }.also { col.addView(it, LinearLayout.LayoutParams(match, wrap).apply { topMargin = dp(top) }) }

        text("Configuració del mòbil", 24f, bold = true)
        text("Pas 1: tria el grup. Pas 2: dona els permisos (a baix). Pas 3: prem «Activar».", 15f, bold = true, top = 6)
        text("Tria el grup d'aquesta tablet i activa-la. Després tanca aquesta pantalla: els jugadors veuran el mòbil de l'Àlex.", 15f, top = 8)

        text("Grup d'aquesta tablet", 14f, bold = true, top = 20)
        val fila = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        for (g in 1..3) {
            val b = Button(this).apply {
                isAllCaps = false
                setOnClickListener { Prefs.setGrup(this@MainActivity, g); reinicia(); refresh() }
            }
            grupBtns.add(b)
            fila.addView(b, LinearLayout.LayoutParams(0, wrap, 1f))
        }
        col.addView(fila)

        text("Codi de la sala (el mateix que al comandament)", 14f, bold = true, top = 16)
        code = EditText(this).apply {
            setText(Prefs.code(this@MainActivity))
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            isSingleLine = true
        }
        col.addView(code, LinearLayout.LayoutParams(match, wrap))

        toggle = button("Activar", top = 20) {
            save()
            if (ListenerService.running) {
                Prefs.setEnabled(this, false); ListenerService.stop(this)
            } else {
                Prefs.setEnabled(this, true); ListenerService.start(this)
            }
            h.postDelayed({ refresh() }, 300)
        }
        button("Aplicar el codi nou") { reinicia() }
        status = text("", 14f, top = 14)

        text("Provar sense el comandament", 16f, bold = true, top = 24)
        for (f in Guio.fases) {
            button("Llançar ${f.nom}", top = 6) { Reproductor.play(this, f.id); finish() }
        }
        button("Esborrar tot (tornar a començar)", top = 12) { Reproductor.reset(this) }
        button("Obrir el mòbil", top = 12) { finish() }

        text("Permisos (tots amb ✓)", 16f, bold = true, top = 26)
        perms.forEach { p ->
            val b = button(p.label, top = 6) { p.fix() }
            permButtons.add(b to p)
        }
        text("En tablets Samsung, Xiaomi o Huawei, permet també que l'app funcioni en segon pla a Ajustos → Bateria.", 13f, top = 12)
        return ScrollView(this).apply { addView(col) }
    }
}
