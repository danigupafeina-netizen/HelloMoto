package com.hellomoto.llamada

import android.content.Context

object Prefs {
    private fun p(c: Context) = c.getSharedPreferences("hm", Context.MODE_PRIVATE)

    fun code(c: Context): String = p(c).getString("code", "hellomoto2026") ?: "hellomoto2026"
    fun setCode(c: Context, v: String) { p(c).edit().putString("code", v).apply() }

    fun nombre(c: Context): String = p(c).getString("nombre", "Dr. House") ?: "Dr. House"
    fun setNombre(c: Context, v: String) { p(c).edit().putString("nombre", v).apply() }

    fun enabled(c: Context): Boolean = p(c).getBoolean("on", false)
    fun setEnabled(c: Context, v: Boolean) { p(c).edit().putBoolean("on", v).apply() }
}
