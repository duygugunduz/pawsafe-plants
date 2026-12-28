package com.pawsafe.plants

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Debug
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.pawsafe.plants.ml.ImageLoader
import com.pawsafe.plants.ml.PlantClassifier
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlin.concurrent.thread

/**
 * Tahmin SIRASINDAKİ bellek (PSS) ve süre. Arayüz açık değildir; kullanıcının galerisine erişilmez:
 * uygulamadaki referans görüntü 3000×4000'e büyütülüp geçici bir JPEG olarak yazılır.
 */
@RunWith(AndroidJUnit4::class)
class MemoryTest {
    private fun pssMb() = Debug.getPss() / 1024

    @Test
    fun tahminSirasindaBellek() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val foto = File(context.cacheDir, "bellek_testi.jpg")
        val ad = context.assets.list("reference")!!.first { !it.endsWith(".json") }
        context.assets.open("reference/$ad").use { BitmapFactory.decodeStream(it) }.let { kucuk ->
            val buyuk = Bitmap.createScaledBitmap(kucuk, 3000, 4000, true)
            foto.outputStream().use { buyuk.compress(Bitmap.CompressFormat.JPEG, 92, it) }
            buyuk.recycle(); kucuk.recycle()
        }
        Runtime.getRuntime().gc(); Thread.sleep(1500)
        val bos = pssMb()

        val c = PlantClassifier(context)
        Thread.sleep(1000)
        val modelli = pssMb()

        // Ayrı bir iş parçacığı, tahminler sürerken belleği sürekli okur
        val okumalar = mutableListOf<Long>()
        var suruyor = true
        val izleyici = thread { while (suruyor) { okumalar += pssMb(); Thread.sleep(20) } }
        val sureler = mutableListOf<Long>(); val toplam = mutableListOf<Long>()
        repeat(30) {
            val t0 = System.currentTimeMillis()
            val r = c.classify(ImageLoader.load(context, Uri.fromFile(foto)))
            toplam += System.currentTimeMillis() - t0; sureler += r.inferenceMs
        }
        suruyor = false; izleyici.join()
        c.close(); foto.delete()

        Log.i("PawSafeBellek", "bos=$bos modelli=$modelli tahminde_ortanca=${okumalar.sorted()[okumalar.size / 2]} " +
            "tahminde_en_cok=${okumalar.max()} okuma=${okumalar.size} MB | model_ms ortanca=${sureler.sorted()[15]} " +
            "en_az=${sureler.min()} en_cok=${sureler.max()} | foto_dahil_ms ortanca=${toplam.sorted()[15]}")
        assertTrue(okumalar.size > 10)
    }
}
