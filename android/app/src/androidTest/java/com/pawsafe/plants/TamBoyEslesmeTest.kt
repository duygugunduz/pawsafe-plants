package com.pawsafe.plants

import android.net.Uri
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.pawsafe.plants.ml.ImageLoader
import com.pawsafe.plants.ml.PlantClassifier
import org.json.JSONArray
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlin.math.abs

/** TAM BOY fotoğraflarda uygulama ile Python aynı sonucu veriyor mu? Fotoğraflar /data/local/tmp/eslesme içinden okunur. */
@RunWith(AndroidJUnit4::class)
class TamBoyEslesmeTest {
    @Test
    fun tamBoyFotografEslesmesi() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val dir = File("/data/local/tmp/eslesme")
        val bek = JSONArray(File(dir, "beklenen.json").readText())
        val c = PlantClassifier(context)
        var ayni = 0; var enBuyuk = 0f
        for (i in 0 until bek.length()) {
            val e = bek.getJSONObject(i); val p = e.getJSONArray("probs")
            val b = FloatArray(p.length()) { p.getDouble(it).toFloat() }
            val r = c.classify(ImageLoader.load(context, Uri.fromFile(File(dir, e.getString("file")))))
            val fark = b.indices.maxOf { abs(b[it] - r.probs[it]) }
            val esit = c.labels[b.indices.maxBy { b[it] }] == r.top3[0].label
            if (esit) ayni++
            enBuyuk = maxOf(enBuyuk, fark)
            Log.i("PawSafeTamBoy", "${e.getString("file")} ${r.top3.joinToString { "${it.label.substringBefore(" (")} %.2f".format(it.prob) }} | fark %.3f aynı=$esit".format(fark))
        }
        c.close()
        Log.i("PawSafeTamBoy", "ilk tahmin aynı: $ayni/${bek.length()} en büyük fark %.3f".format(enBuyuk))
        // Telefonun JPEG çözücüsü birebir aynı değildir; ölçülen en büyük fark 0,016. Başa baş türlerde sıra değişebilir.
        assertTrue("En büyük fark $enBuyuk", enBuyuk < 0.03f)
    }
}
