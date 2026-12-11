package com.hellomoto.missatges

import android.content.Context

object Prefs {
    private fun p(c: Context) = c.getSharedPreferences("mobil", Context.MODE_PRIVATE)

    fun code(c: Context): String = p(c).getString("code", "hellomoto2026") ?: "hellomoto2026"
    fun setCode(c: Context, v: String) { p(c).edit().putString("code", v).apply() }

    fun grup(c: Context): Int = p(c).getInt("grup", 1)
    fun setGrup(c: Context, v: Int) { p(c).edit().putInt("grup", v).apply() }

    fun enabled(c: Context): Boolean = p(c).getBoolean("on", false)
    fun setEnabled(c: Context, v: Boolean) { p(c).edit().putBoolean("on", v).apply() }

    fun get(c: Context, k: String): String = p(c).getString(k, "") ?: ""
    fun put(c: Context, k: String, v: String) { p(c).edit().putString(k, v).apply() }
    fun getLong(c: Context, k: String): Long = p(c).getLong(k, 0L)
    fun putLong(c: Context, k: String, v: Long) { p(c).edit().putLong(k, v).apply() }
}
