package com.hellomoto.missatges

import android.content.Context
import org.json.JSONObject

/** Un element del guió: missatge, publicació, story, clip, vídeo o pop-up. */
class Item(val key: String, val fase: String, private val j: JSONObject) {
    fun s(k: String): String = j.optString(k, "")

    val tipus: String = s("tipus")
    val grups: List<Int>? = j.optJSONArray("grups")?.let { a -> (0 until a.length()).map { a.optInt(it) } }
    val xat: String = s("xat")
    val de: String = s("de")
    val text: String = s("text")
    val imatge: String = s("imatge").ifEmpty { s("foto") }
    val video: String = s("video")
    val veu: String = s("veu")
    val app: String = s("app")
    val icona: String = s("icona")
    val titol: String = s("titol")
    val autor: String = s("autor")
    val meu: Boolean = j.optBoolean("meu", false) || de == "jo"
    val magrada: Boolean = j.optBoolean("magrada", false)
    val likes: Long = j.optLong("likes", 0L)
    val vistes: Long = j.optLong("vistes", 0L)
    val espera: Double? = if (j.has("espera")) j.optDouble("espera") else null
    val comentaris: List<Pair<String, String>> = j.optJSONArray("comentaris")?.let { a ->
        (0 until a.length()).mapNotNull { i ->
            val c = a.optJSONArray(i) ?: return@mapNotNull null
            c.optString(0, "") to c.optString(1, "")
        }
    } ?: emptyList()

    fun per(g: Int): Boolean = grups?.contains(g) ?: true
}

class Fase(val id: String, val nom: String, val items: List<Item>)

class XatInfo(val nom: String, val icona: String, val grup: Boolean)

object Guio {
    var fases: List<Fase> = emptyList()
        private set
    var xats: Map<String, XatInfo> = emptyMap()
        private set
    var jo: String = "Àlex"
        private set
    private var perKey: Map<String, Item> = emptyMap()
    private var carregat = false

    @Synchronized
    fun load(c: Context) {
        if (carregat) return
        val txt = try {
            c.assets.open("mobil/guio.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        } catch (_: Exception) { "{}" }
        val root = try { JSONObject(txt) } catch (_: Exception) { JSONObject() }
        jo = root.optString("jo", "Àlex")
        val xo = root.optJSONObject("xats")
        val xm = LinkedHashMap<String, XatInfo>()
        if (xo != null) {
            val keys = xo.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val o = xo.optJSONObject(k) ?: JSONObject()
                xm[k] = XatInfo(k, o.optString("icona", ""), o.optBoolean("grup", false))
            }
        }
        xats = xm
        val fa = root.optJSONArray("fases")
        val list = ArrayList<Fase>()
        val map = HashMap<String, Item>()
        if (fa != null) {
            for (i in 0 until fa.length()) {
                val f = fa.optJSONObject(i) ?: continue
                val id = f.optString("id", "F$i")
                val its = f.optJSONArray("items")
                val items = ArrayList<Item>()
                if (its != null) {
                    for (n in 0 until its.length()) {
                        val o = its.optJSONObject(n) ?: continue
                        val it = Item("$id#$n", id, o)
                        items.add(it)
                        map[it.key] = it
                    }
                }
                list.add(Fase(id, f.optString("nom", id), items))
            }
        }
        fases = list
        perKey = map
        carregat = true
    }

    fun item(key: String): Item? = perKey[key]
    fun fase(id: String): Fase? = fases.firstOrNull { it.id == id }
    fun xatInfo(nom: String): XatInfo = xats[nom] ?: XatInfo(nom, "", false)
}
