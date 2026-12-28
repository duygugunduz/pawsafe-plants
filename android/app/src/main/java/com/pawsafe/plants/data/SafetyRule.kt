package com.pawsafe.plants.data

import com.pawsafe.plants.ml.ClassifyResult

/** Doğrulama kümesinde seçilen güven eşiği (Aşama 7: kapsama 0.694, emin olunanlarda doğruluk 0.961). */
const val CONFIDENCE_THRESHOLD = 0.85f

/** "Bu bir bitki mi?" eşiği: doğrulama kümesindeki ev bitkilerinin en az %99'u geçecek şekilde seçildi (hücre 13.2). */
const val PLANT_THRESHOLD = 0.50f

data class Candidate(val plant: PlantInfo, val prob: Float)

/**
 * Ekrana gidecek karar.
 * confident = true  -> tek tür gösterilir (Ekran 5)
 * confident = false -> ilk 3 tür gösterilir (Ekran 6); warning = "Dikkat – zehirli olabilir"
 */
data class Verdict(
    val confident: Boolean,
    val candidates: List<Candidate>,      // ilk 3, olasılığa göre sıralı
    val animals: List<Animal>,
    val warning: Boolean,
    val inferenceMs: Long,
) {
    val top get() = candidates.first()
}

/**
 * GÜVENLİK KURALI (CLAUDE.md, Bölüm 2):
 * Güven < eşik ise ilk 3 tahmin gösterilir. İlk 3'ten biri bile seçili hayvan için
 * zehirliyse VEYA bilgisi yoksa sonuç "Dikkat – zehirli olabilir" olur.
 * Şüphede uygulama güvenli tarafı seçer.
 */
object SafetyRule {
    /** Girdi denetimi: fotoğrafta bitki var mı? */
    fun isPlant(result: ClassifyResult) = result.plantProb >= PLANT_THRESHOLD

    fun decide(result: ClassifyResult, repo: PlantRepository, animals: List<Animal>): Verdict {
        val cands = result.top3.map { Candidate(repo[it.label], it.prob) }
        val confident = cands.first().prob >= CONFIDENCE_THRESHOLD
        val risky = { c: Candidate -> animals.any { c.plant.forAnimal(it).severity != Severity.SAFE } }
        val warning = if (confident) risky(cands.first()) else cands.any(risky)
        return Verdict(confident, cands, animals, warning, result.inferenceMs)
    }
}
