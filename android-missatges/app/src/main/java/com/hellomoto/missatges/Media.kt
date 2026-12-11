package com.hellomoto.missatges

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.util.LruCache
import java.io.File

/** Copia les fotos i vídeos del guió a la memòria de l'app i els carrega. */
object Media {
    private val cache = LruCache<String, Bitmap>(40)
    @Volatile private var llest = false

    @Synchronized
    fun ensure(c: Context) {
        if (llest) return
        val dir = File(c.filesDir, "mobil")
        val ver = try { c.packageManager.getPackageInfo(c.packageName, 0).lastUpdateTime } catch (_: Exception) { 0L }
        if (Prefs.getLong(c, "media_ver") != ver || !dir.exists()) {
            dir.mkdirs()
            val noms = try { c.assets.list("mobil") ?: emptyArray() } catch (_: Exception) { emptyArray<String>() }
            for (n in noms) {
                try {
                    c.assets.open("mobil/$n").use { inp ->
                        File(dir, n).outputStream().use { out -> inp.copyTo(out) }
                    }
                } catch (_: Exception) {}
            }
            Prefs.putLong(c, "media_ver", ver)
        }
        llest = true
    }

    fun file(c: Context, nom: String): File {
        ensure(c)
        return File(File(c.filesDir, "mobil"), nom)
    }

    fun bitmap(c: Context, nom: String, max: Int = 1080): Bitmap? {
        if (nom.isEmpty()) return null
        val k = "$nom@$max"
        cache.get(k)?.let { return it }
        val f = file(c, nom)
        if (!f.exists()) return null
        val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(f.path, o)
        var s = 1
        while (o.outWidth / (s * 2) >= max || o.outHeight / (s * 2) >= max) s *= 2
        val b = BitmapFactory.decodeFile(f.path, BitmapFactory.Options().apply { inSampleSize = s }) ?: return null
        cache.put(k, b)
        return b
    }

    fun thumb(c: Context, video: String): Bitmap? {
        if (video.isEmpty()) return null
        val k = "thumb:$video"
        cache.get(k)?.let { return it }
        val f = file(c, video)
        if (!f.exists()) return null
        val r = MediaMetadataRetriever()
        return try {
            r.setDataSource(f.path)
            val b = r.getFrameAtTime(1_000_000L) ?: r.frameAtTime
            if (b != null) cache.put(k, b)
            b
        } catch (_: Exception) {
            null
        } finally {
            try { r.release() } catch (_: Exception) {}
        }
    }
}
