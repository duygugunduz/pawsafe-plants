package com.pawsafe.plants.data

import android.content.Context

/** Kullanıcının seçtiği hayvan(lar). */
enum class PetChoice(val animals: List<Animal>) {
    CAT(listOf(Animal.CAT)),
    DOG(listOf(Animal.DOG)),
    BOTH(listOf(Animal.CAT, Animal.DOG)),
}

/** Hayvan seçimini telefonda saklar (SharedPreferences: küçük anahtar–değer deposu). */
class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("pawsafe", Context.MODE_PRIVATE)

    /** null = henüz seçilmedi -> ilk açılış ekranı gösterilir. */
    var petChoice: PetChoice?
        get() = sp.getString("pet", null)?.let { runCatching { PetChoice.valueOf(it) }.getOrNull() }
        set(v) = sp.edit().putString("pet", v?.name).apply()
}
