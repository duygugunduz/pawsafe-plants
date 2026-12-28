package com.pawsafe.plants.ml

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import org.json.JSONArray
import kotlin.math.abs

/**
 * ÖN İŞLEME EŞLEŞME TESTİ (yalnızca debug sürümünde referans görüntüler var).
 * Aşama 9'da Python'da kaydedilen 5 referans görüntüyü telefonda sınıflandırır ve
 * sonucu expected.json ile karşılaştırır. Ön işlemede gizli bir hata (renk sırası,
 * normalizasyon, etiket sırası) varsa burada ortaya çıkar.
 */
object ParityCheck {

    private const val TAG = "PawSafeParity"

    fun run(context: Context, classifier: PlantClassifier): String {
        val names = context.assets.list("reference") ?: emptyArray()
        if ("expected.json" !in names) return "Referans görüntüler yok (release sürümü)."

        val expected = JSONArray(
            context.assets.open("reference/expected.json").bufferedReader().readText()
        )
        val sb = StringBuilder("ÖN İŞLEME EŞLEŞME TESTİ\n\n")
        var allTop3Same = true
        var maxDiff = 0f
        val times = mutableListOf<Long>()

        for (i in 0 until expected.length()) {
            val e = expected.getJSONObject(i)
            val file = e.getString("file")
            val opts = BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.ARGB_8888 }
            val bmp = context.assets.open("reference/$file").use { BitmapFactory.decodeStream(it, null, opts)!! }

            val r = classifier.classify(bmp)
            times += r.inferenceMs
            val exp = e.getJSONArray("top3")

            // 1) İlk 3 tahminin isimleri ve sırası aynı mı?
            val expLabels = (0 until exp.length()).map { exp.getJSONObject(it).getString("label") }
            val sameTop3 = expLabels == r.top3.map { it.label }
            if (!sameTop3) allTop3Same = false

            // 2) Olasılıklar ne kadar farklı? (Python değerleri 4 basamağa yuvarlanmış)
            var diff = 0f
            for (k in 0 until exp.length()) {
                val o = exp.getJSONObject(k)
                val idx = classifier.labels.indexOf(o.getString("label"))
                diff = maxOf(diff, abs(r.probs[idx] - o.getDouble("prob").toFloat()))
            }
            maxDiff = maxOf(maxDiff, diff)

            val p = r.top3[0]
            val line = "$file: ${p.label.substringBefore(" (")} " +
                "%.4f (Python %.4f) | ilk 3 aynı: %s | fark %.4f".format(
                    p.prob, exp.getJSONObject(0).getDouble("prob"), if (sameTop3) "EVET" else "HAYIR", diff
                )
            sb.appendLine(line)
            Log.i(TAG, line)
        }

        val summary = "\nİlk 3 tahmin hepsinde aynı: ${if (allTop3Same) "EVET" else "HAYIR"}\n" +
            "En büyük olasılık farkı: %.4f\n".format(maxDiff) +
            "Tahmin süreleri (ms): $times"
        sb.append(summary)
        Log.i(TAG, summary.replace("\n", " "))
        return sb.toString()
    }
}
