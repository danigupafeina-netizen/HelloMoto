package com.hellomoto.llamada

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

/** Pantalla de configuración de la tablet. */
class MainActivity : Activity() {

    private class Perm(val label: String, val ok: () -> Boolean, val fix: () -> Unit)

    private val h = Handler(Looper.getMainLooper())
    private lateinit var code: EditText
    private lateinit var nombre: EditText
    private lateinit var toggle: Button
    private lateinit var status: TextView
    private val permButtons = mutableListOf<Pair<Button, Perm>>()

    private val tick = object : Runnable {
        override fun run() {
            refresh()
            h.postDelayed(this, 2000)
        }
    }

    private val perms: List<Perm> by lazy {
        listOf(
            Perm(
                "Notificaciones",
                { Build.VERSION.SDK_INT < 33 || checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED },
                { if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1) }
            ),
            Perm(
                "Llamada a pantalla completa",
                { Build.VERSION.SDK_INT < 34 || getSystemService(NotificationManager::class.java).canUseFullScreenIntent() },
                { if (Build.VERSION.SDK_INT >= 34) open(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT) }
            ),
            Perm(
                "Mostrar sobre otras apps",
                { Settings.canDrawOverlays(this) },
                { open(Settings.ACTION_MANAGE_OVERLAY_PERMISSION) }
            ),
            Perm(
                "Sin ahorro de batería",
                { getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(packageName) },
                { open(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS) }
            )
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(build())
        if (Prefs.enabled(this) && !ListenerService.running) ListenerService.start(this)
    }

    override fun onResume() {
        super.onResume()
        h.post(tick)
    }

    override fun onPause() {
        h.removeCallbacks(tick)
        save()
        super.onPause()
    }

    private fun save() {
        val c = code.text.toString().trim().ifEmpty { "hellomoto2026" }
        Prefs.setCode(this, c)
        Prefs.setNombre(this, nombre.text.toString().trim().ifEmpty { "Dr. House" })
    }

    private fun open(action: String) {
        try {
            startActivity(Intent(action, Uri.parse("package:$packageName")))
        } catch (_: Exception) {
            try {
                startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
            } catch (_: Exception) {}
        }
    }

    private fun refresh() {
        permButtons.forEach { (b, p) ->
            val ok = p.ok()
            b.text = if (ok) "✓ ${p.label}" else "Activar: ${p.label}"
            b.isEnabled = !ok
        }
        if (ListenerService.running) {
            toggle.text = "Desactivar"
            status.text = (if (Mqtt.anyConnected()) "Lista. Esperando la orden del mando.\n" else "Conectando…\n") + Mqtt.statusText()
        } else {
            toggle.text = "Activar: dejar lista"
            status.text = "Desactivada: no sonará."
        }
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun build(): ScrollView {
        val match = ViewGroup.LayoutParams.MATCH_PARENT
        val wrap = ViewGroup.LayoutParams.WRAP_CONTENT
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(32), dp(24), dp(32))
        }
        fun text(s: String, size: Float, bold: Boolean = false, top: Int = 0) = TextView(this).apply {
            text = s
            textSize = size
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }.also { col.addView(it, LinearLayout.LayoutParams(match, wrap).apply { topMargin = dp(top) }) }

        fun button(s: String, top: Int = 10, onTap: () -> Unit) = Button(this).apply {
            text = s
            isAllCaps = false
            setOnClickListener { onTap() }
        }.also { col.addView(it, LinearLayout.LayoutParams(match, wrap).apply { topMargin = dp(top) }) }

        text("Llamada roomscape", 24f, bold = true)
        text("Activa la app una vez y déjala. Aunque la cierres o se apague la pantalla, sonará cuando pulses el botón del mando en tu móvil.", 15f, top = 8)

        text("Código de la sala (el mismo que en el mando)", 14f, bold = true, top = 20)
        code = EditText(this).apply {
            setText(Prefs.code(this@MainActivity))
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            isSingleLine = true
        }
        col.addView(code, LinearLayout.LayoutParams(match, wrap))

        text("Quién llama", 14f, bold = true, top = 12)
        nombre = EditText(this).apply {
            setText(Prefs.nombre(this@MainActivity))
            isSingleLine = true
        }
        col.addView(nombre, LinearLayout.LayoutParams(match, wrap))

        toggle = button("Activar: dejar lista", top = 20) {
            save()
            if (ListenerService.running) {
                Prefs.setEnabled(this, false)
                ListenerService.stop(this)
            } else {
                Prefs.setEnabled(this, true)
                ListenerService.start(this)
            }
            h.postDelayed({ refresh() }, 300)
        }
        button("Probar llamada ahora") {
            save()
            CallController.incoming(this, test = true)
        }
        button("Aplicar código nuevo") {
            save()
            if (ListenerService.running) ListenerService.start(this)
        }

        status = text("", 14f, top = 14)

        text("Permisos (todos con ✓)", 16f, bold = true, top = 26)
        perms.forEach { p ->
            val b = button(p.label, top = 6) { p.fix() }
            permButtons.add(b to p)
        }
        text("En algunas tablets (Samsung, Xiaomi, Huawei…) además hay que permitir que la app funcione en segundo plano desde Ajustes → Batería.", 13f, top = 12)

        return ScrollView(this).apply { addView(col) }
    }
}
