package com.pawsafe.plants.ml

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.SystemClock
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel
import kotlin.math.abs
import kotlin.math.roundToInt

/** Bir tahmin: sınıf adı (labels.txt'teki hâliyle) ve olasılığı (0–1). */
data class Prediction(val label: String, val prob: Float)

/** Bir sınıflandırma sonucu: ilk 3 tahmin, tüm olasılıklar, "bu bir bitki mi?" olasılığı ve modelin süresi. */
data class ClassifyResult(
    val top3: List<Prediction>,
    val probs: FloatArray,
    val plantProb: Float,
    val inferenceMs: Long,
)

/**
 * PawSafe sınıflandırıcısı. Ön işleme src/preprocess.py ile BİREBİR aynı sırayı izler:
 *   1) EXIF yönü  -> görüntüyü yükleyen kod uygular (ImageLoader), buraya düz gelir
 *   2) Saydam alanlar beyaz, renk sırası RGB
 *   3) Kısa kenar 224 (Pillow BILINEAR, kenar yumuşatmalı)  4) Ortadan 224×224 kırp
 *   5) x / 127.5 - 1  -> [-1, 1], float32
 */
class PlantClassifier(context: Context) {

    companion object {
        const val IMG = 224
        const val MODEL_FILE = "pawsafe_fp16_v4.tflite"
    }

    /** labels.txt: satır i = modelin i. çıktısı. Sıra bozulursa isimler kayar (Aşama 9, soru 2). */
    val labels: List<String> = context.assets.open("labels.txt").bufferedReader()
        .readLines().map { it.trim() }.filter { it.isNotEmpty() }

    private val interpreter: Interpreter

    // Modele gidecek giriş tamponu: 1×224×224×3 float32 = 602.112 bayt. Her seferinde yeniden kullanılır.
    private val input: ByteBuffer =
        ByteBuffer.allocateDirect(IMG * IMG * 3 * 4).order(ByteOrder.nativeOrder())
    // Modelin iki çıkışı var: 47 tür olasılığı ve "bitki mi?" olasılığı (tek sayı)
    private val speciesOut: Array<FloatArray>
    private val plantOut = Array(1) { FloatArray(1) }
    private val outputs: Map<Int, Any>

    init {
        // Modeli bellek eşlemesiyle aç (RAM'e kopyalanmaz)
        val fd = context.assets.openFd(MODEL_FILE)
        val model = FileInputStream(fd.fileDescriptor).use {
            it.channel.map(FileChannel.MapMode.READ_ONLY, fd.startOffset, fd.declaredLength)
        }
        interpreter = Interpreter(model, Interpreter.Options().setNumThreads(4))
        // Çıkışların sırası dönüştürücüye bağlıdır; bu yüzden sıraya değil boyuta bakarak eşleştiriyoruz
        val sizes = (0 until interpreter.outputTensorCount).map { interpreter.getOutputTensor(it).shape()[1] }
        require(sizes.size == 2 && 1 in sizes) { "Modelde 'bitki mi?' çıkışı yok: $sizes" }
        val nOut = sizes.max()
        // Güvenlik kontrolü: etiket sayısı model çıkışıyla aynı olmalı
        require(nOut == labels.size) { "Model $nOut sınıf veriyor, labels.txt'te ${labels.size} satır var" }
        speciesOut = Array(1) { FloatArray(nOut) }
        outputs = sizes.withIndex().associate { (i, n) -> i to if (n == 1) plantOut else speciesOut }
        // Isınma: ilk çalıştırma hızlandırıcının (XNNPACK) hazırlığı yüzünden yavaş olur.
        // Model yüklenirken bir kez boş girdiyle çalıştırırız; kullanıcının ilk fotoğrafı da hızlı olur.
        interpreter.runForMultipleInputsOutputs(arrayOf<Any>(input), outputs)
    }

    /** 2–4. adımlar: herhangi bir Bitmap'i beyaz zeminli 224×224 kareye çevirir. */
    fun toModelSquare(src: Bitmap): Bitmap {
        val w = src.width
        val h = src.height
        val s = IMG.toFloat() / minOf(w, h)
        // Python: nw, nh = max(224, round(w*s)), max(224, round(h*s))
        val nw = maxOf(IMG, (w * s).roundToInt())
        val nh = maxOf(IMG, (h * s).roundToInt())
        val left = (nw - IMG) / 2
        val top = (nh - IMG) / 2

        // Saydam alanlar beyaz olsun: kaynağı beyaz zemine 1:1 çiz
        val duz = if (src.hasAlpha()) Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also {
            Canvas(it).apply { drawColor(Color.WHITE); drawBitmap(src, 0f, 0f, null) }
        } else src

        // Pillow gibi iki geçiş: önce yatay (w -> nw), sonra dikey (h -> nh). Yalnızca 224'lük orta kare hesaplanır.
        val yatay = weights(w, nw, left)
        val dikey = weights(h, nh, top)
        val ilk = dikey.minOf { it.start }
        val son = dikey.maxOf { it.start + it.w.size }
        val ara = IntArray((son - ilk) * IMG * 3)
        val satir = IntArray(w)
        for (y in ilk until son) {
            duz.getPixels(satir, 0, w, 0, y, w, 1)
            for (x in 0 until IMG) {
                val k = yatay[x]
                var r = 0f; var g = 0f; var b = 0f
                for (i in k.w.indices) {
                    val p = satir[k.start + i]; val c = k.w[i]
                    r += c * ((p shr 16) and 0xFF); g += c * ((p shr 8) and 0xFF); b += c * (p and 0xFF)
                }
                val o = ((y - ilk) * IMG + x) * 3
                ara[o] = r.roundToInt(); ara[o + 1] = g.roundToInt(); ara[o + 2] = b.roundToInt()
            }
        }
        val px = IntArray(IMG * IMG)
        for (y in 0 until IMG) {
            val k = dikey[y]
            for (x in 0 until IMG) {
                var r = 0f; var g = 0f; var b = 0f
                for (i in k.w.indices) {
                    val o = ((k.start + i - ilk) * IMG + x) * 3; val c = k.w[i]
                    r += c * ara[o]; g += c * ara[o + 1]; b += c * ara[o + 2]
                }
                px[y * IMG + x] = Color.rgb(r.roundToInt(), g.roundToInt(), b.roundToInt())
            }
        }
        return Bitmap.createBitmap(px, IMG, IMG, Bitmap.Config.ARGB_8888)
    }

    /** Bir çıkış pikselinin hangi kaynak piksellerden, hangi ağırlıklarla hesaplanacağı. */
    private class Weights(val start: Int, val w: FloatArray)

    /**
     * Pillow'un BILINEAR ağırlıkları. Küçültürken her çıkış pikseli, altına düşen TÜM kaynak piksellerin
     * ağırlıklı ortalamasıdır. Android'in hazır ölçeklemesi yalnızca 2×2 komşuya bakar; büyük fotoğrafta
     * pikselleri atlar ve model farklı bir görüntü görür (26 Aralık'ta telefonda bulunan hata).
     */
    private fun weights(inSize: Int, outSize: Int, offset: Int): Array<Weights> {
        val scale = inSize.toDouble() / outSize
        val support = maxOf(scale, 1.0)
        return Array(IMG) { i ->
            val center = (i + offset + 0.5) * scale
            val lo = maxOf(0, (center - support + 0.5).toInt())
            val hi = minOf(inSize, (center + support + 0.5).toInt())
            val k = DoubleArray(hi - lo) { maxOf(0.0, 1.0 - abs((it + lo + 0.5 - center) / support)) }
            val sum = k.sum()
            Weights(lo, FloatArray(k.size) { (k[it] / sum).toFloat() })
        }
    }

    /** 5. adım: 224×224 kareyi [-1, 1] aralığında RGB float dizisine yazar. */
    private fun fillInput(square: Bitmap) {
        val px = IntArray(IMG * IMG)
        square.getPixels(px, 0, IMG, 0, 0, IMG, IMG)
        input.rewind()
        for (p in px) {
            // Android pikseli ARGB tamsayısıdır; sırayı açıkça R, G, B olarak yazıyoruz
            input.putFloat(((p shr 16) and 0xFF) / 127.5f - 1f)   // R
            input.putFloat(((p shr 8) and 0xFF) / 127.5f - 1f)    // G
            input.putFloat((p and 0xFF) / 127.5f - 1f)            // B
        }
        input.rewind()
    }

    /** Görüntüyü sınıflandırır ve en olası 3 türü döndürür. */
    fun classify(bitmap: Bitmap): ClassifyResult {
        // Donanım (HARDWARE) bitmap'lerin pikselleri okunamaz; gerekirse yazılım kopyası al
        val soft = if (bitmap.config == Bitmap.Config.HARDWARE)
            bitmap.copy(Bitmap.Config.ARGB_8888, false) else bitmap
        fillInput(toModelSquare(soft))

        val t0 = SystemClock.elapsedRealtime()
        interpreter.runForMultipleInputsOutputs(arrayOf<Any>(input), outputs)
        val ms = SystemClock.elapsedRealtime() - t0

        val probs = speciesOut[0].copyOf()
        val top3 = probs.indices.sortedByDescending { probs[it] }.take(3)
            .map { Prediction(labels[it], probs[it]) }
        return ClassifyResult(top3, probs, plantOut[0][0], ms)
    }

    fun close() = interpreter.close()
}
