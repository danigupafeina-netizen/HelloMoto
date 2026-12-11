package com.hellomoto.missatges

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.CopyOnWriteArraySet

class Arribat(val item: Item, val hora: Long)

/** El que ja ha arribat al mòbil, guardat perquè no es perdi si es reinicia. */
object Store {
    private val llista = ArrayList<Arribat>()
    val listeners = CopyOnWriteArraySet<() -> Unit>()
    val escrivint = HashMap<String, String>()   // xat -> qui escriu
    @Volatile var estat = ""
    private var carregat = false

    @Synchronized
    fun load(c: Context) {
        if (carregat) return
        Guio.load(c)
        try {
            val a = JSONArray(Prefs.get(c, "arribats").ifEmpty { "[]" })
            for (i in 0 until a.length()) {
                val o = a.optJSONObject(i) ?: continue
                val it = Guio.item(o.optString("k")) ?: continue
                llista.add(Arribat(it, o.optLong("h")))
            }
        } catch (_: Exception) {}
        carregat = true
    }

    private fun save(c: Context) {
        val a = JSONArray()
        llista.forEach { a.put(JSONObject().put("k", it.item.key).put("h", it.hora)) }
        Prefs.put(c, "arribats", a.toString())
    }

    fun changed() { listeners.forEach { l -> try { l() } catch (_: Exception) {} } }

    @Synchronized
    fun te(key: String): Boolean = llista.any { it.item.key == key }

    @Synchronized
    fun add(c: Context, item: Item) {
        if (llista.any { it.item.key == item.key }) return
        llista.add(Arribat(item, System.currentTimeMillis()))
        save(c)
        changed()
    }

    @Synchronized
    fun reset(c: Context) {
        llista.clear()
        escrivint.clear()
        save(c)
        Prefs.put(c, "vist", "{}")
        changed()
    }

    @Synchronized
    fun tots(): List<Arribat> = ArrayList(llista)

    fun deTipus(vararg t: String): List<Arribat> = tots().filter { it.item.tipus in t }

    fun xat(nom: String): List<Arribat> = deTipus("xat").filter { it.item.xat == nom }

    /** Xats ordenats per l'últim missatge. */
    fun xats(): List<String> =
        deTipus("xat").groupBy { it.item.xat }.entries
            .sortedByDescending { e -> e.value.maxOf { it.hora } }
            .map { it.key }

    // ---- no llegits ----
    private fun vist(c: Context): JSONObject = try { JSONObject(Prefs.get(c, "vist").ifEmpty { "{}" }) } catch (_: Exception) { JSONObject() }

    fun marca(c: Context, seccio: String) {
        val v = vist(c)
        v.put(seccio, System.currentTimeMillis())
        Prefs.put(c, "vist", v.toString())
    }

    private fun noVist(c: Context, seccio: String, l: List<Arribat>): Int {
        val t = vist(c).optLong(seccio, 0L)
        return l.count { it.hora > t && !it.item.meu }
    }

    fun nouXat(c: Context, nom: String) = noVist(c, "xat:$nom", xat(nom))
    fun nousXats(c: Context) = xats().sumOf { nouXat(c, it) }
    fun nousXarxa(c: Context) = noVist(c, "xarxa", deTipus("post", "story"))
    fun nousClips(c: Context) = noVist(c, "clips", deTipus("clip", "video"))
    fun nousAvisos(c: Context) = noVist(c, "avisos", deTipus("popup"))
}
