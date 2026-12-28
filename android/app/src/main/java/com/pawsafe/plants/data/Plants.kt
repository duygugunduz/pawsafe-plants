package com.pawsafe.plants.data

import android.content.Context
import org.json.JSONObject

/** Zehirlilik derecesi. UNKNOWN = güvenilir kaynakta bilgi yok (plants.json'da null). */
enum class Severity { SAFE, MILD, MODERATE, SEVERE, UNKNOWN }

enum class Animal { CAT, DOG }

/**
 * Bir hayvan için zehirlilik bilgisi. toxic = null ise bilgi yok.
 * caution: kaynak "sorunlu" diyor ama derece/belirti vermiyorsa gösterilecek uyarı (yoksa boş).
 */
data class AnimalInfo(val toxic: Boolean?, val severity: Severity, val symptoms: List<String>, val caution: String = "")

/** plants.json'daki bir kayıt. label = modelin sınıf adı (labels.txt ile birebir aynı). */
data class PlantInfo(
    val label: String,
    val trName: String,
    val scientificName: String,
    val cat: AnimalInfo,
    val dog: AnimalInfo,
    val toxicParts: String,
    val sources: List<String>,
) {
    fun forAnimal(a: Animal) = if (a == Animal.CAT) cat else dog
}

/**
 * Bilgi tablosu. ÖNEMLİ TASARIM İLKESİ: model yalnızca türü tanır;
 * zehirlilik, derece ve belirtiler BURADAN, kaynaklı tablodan okunur.
 */
class PlantRepository(context: Context) {

    private val plants: Map<String, PlantInfo>

    init {
        val root = JSONObject(context.assets.open("plants.json").bufferedReader().readText())
        plants = root.keys().asSequence().associateWith { key -> parse(key, root.getJSONObject(key)) }
    }

    /** Sınıf adına göre kayıt. Bulunamazsa hata: labels.txt ile plants.json uyumsuz demektir. */
    operator fun get(label: String): PlantInfo =
        plants[label] ?: error("plants.json'da kayıt yok: $label")

    val size get() = plants.size

    private fun parse(label: String, o: JSONObject) = PlantInfo(
        label = label,
        trName = o.optString("tr_name").ifBlank { label.substringBefore(" (") },
        scientificName = o.optString("scientific_name"),
        cat = parseAnimal(o.getJSONObject("cat")),
        dog = parseAnimal(o.getJSONObject("dog")),
        toxicParts = o.optString("toxic_parts"),
        sources = o.getJSONArray("sources").let { a -> (0 until a.length()).map { a.getString(it) } },
    )

    private fun parseAnimal(o: JSONObject): AnimalInfo {
        val toxic = if (o.isNull("toxic")) null else o.getBoolean("toxic")
        val severity = when (if (o.isNull("severity")) null else o.getString("severity")) {
            "safe" -> Severity.SAFE
            "mild" -> Severity.MILD
            "moderate" -> Severity.MODERATE
            "severe" -> Severity.SEVERE
            else -> Severity.UNKNOWN          // null veya beklenmeyen değer: güvenli tarafta kal
        }
        val s = o.optJSONArray("symptoms")
        val symptoms = if (s == null) emptyList() else (0 until s.length()).map { s.getString(it) }
        return AnimalInfo(toxic, severity, symptoms, o.optString("caution"))
    }
}
