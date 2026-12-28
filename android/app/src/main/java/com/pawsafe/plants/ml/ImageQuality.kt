package com.pawsafe.plants.ml

import android.graphics.Bitmap

/**
 * Fotoğraf kalite kontrolü (Ekran 4b). Modelin gördüğü 224×224 kare üzerinde ölçülür,
 * Aşama 7.5'teki Python koduyla BİREBİR aynı tanımla:
 *   parlaklık = gri görüntünün ortalaması          (cv2.cvtColor BGR2GRAY -> mean)
 *   keskinlik = Laplacian varyansı                (cv2.Laplacian(g, CV_64F).var(), ksize=1)
 *
 * EŞİKLER GEÇİCİDİR: Aşama 7'de bu aralıkların içinde doğruluk düşmedi
 * (en karanlık %25'te bile 0.86, en bulanık %25'te 0.84). Bu yüzden uyarı yalnızca
 * veri setinin dışında kalan, gerçekten kötü fotoğraflarda çıkmalı. Kesin değerler
 * deney turunda DOĞRULAMA kümesinin uç yüzdeliklerinden belirlenecek (test kümesi değil).
 */
object ImageQuality {

    const val MIN_BRIGHTNESS = 25.0     // çok karanlık
    const val MAX_BRIGHTNESS = 240.0    // aşırı parlak / patlamış
    const val MIN_SHARPNESS = 25.0      // çok bulanık

    data class Report(val brightness: Double, val sharpness: Double) {
        val tooDark get() = brightness < MIN_BRIGHTNESS
        val tooBright get() = brightness > MAX_BRIGHTNESS
        val tooBlurry get() = sharpness < MIN_SHARPNESS
        val ok get() = !tooDark && !tooBright && !tooBlurry
    }

    fun measure(square: Bitmap): Report {
        val w = square.width
        val h = square.height
        val px = IntArray(w * h)
        square.getPixels(px, 0, w, 0, 0, w, h)

        // Gri ton: OpenCV'nin tamsayı formülü (0.299 R + 0.587 G + 0.114 B, yuvarlanarak 0–255)
        val g = IntArray(w * h) { i ->
            val p = px[i]
            val r = (p shr 16) and 0xFF
            val gr = (p shr 8) and 0xFF
            val b = p and 0xFF
            (r * 4899 + gr * 9617 + b * 1868 + 8192) shr 14
        }
        val brightness = g.average()

        // Laplacian (ksize=1): komşu 4 piksel toplamı - 4 × merkez.
        // Kenarlarda OpenCV'nin varsayılanı BORDER_REFLECT_101: dışarı taşan indeks aynalanır (-1 -> 1)
        fun at(x: Int, y: Int): Int {
            val xx = if (x < 0) -x else if (x >= w) 2 * w - 2 - x else x
            val yy = if (y < 0) -y else if (y >= h) 2 * h - 2 - y else y
            return g[yy * w + xx]
        }
        var sum = 0.0
        var sumSq = 0.0
        for (y in 0 until h) for (x in 0 until w) {
            val lap = (at(x - 1, y) + at(x + 1, y) + at(x, y - 1) + at(x, y + 1) - 4 * at(x, y)).toDouble()
            sum += lap
            sumSq += lap * lap
        }
        val n = (w * h).toDouble()
        val mean = sum / n
        val variance = sumSq / n - mean * mean
        return Report(brightness, variance)
    }
}
