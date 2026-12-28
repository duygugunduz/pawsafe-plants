package com.pawsafe.plants.ui.theme

import androidx.compose.ui.graphics.Color

// --- PawSafe "Soft Botanical" paleti (Duygu'nun tasarım standartları) ---
val Forest = Color(0xFF244B3B)        // ana renk: orman yeşili (butonlar, başlıklar)
val ForestDark = Color(0xFF1B3A2D)    // başlık kartı / basılı buton
val Sage = Color(0xFF7DB46C)          // adaçayı: yaprak, vurgu
val SageLight = Color(0xFFE3EFDF)     // seçili kart zemini, ikon daireleri
val Cream = Color(0xFFFCF9EF)         // arka plan
val CardWhite = Color(0xFFFFFDF8)     // kart zemini (kırık beyaz)
val Outline = Color(0xFFE4E0D3)       // kart çerçevesi
val Ink = Color(0xFF1F2D26)           // ana yazı
val InkMuted = Color(0xFF5E6B63)      // ikincil yazı

// --- Zehirlilik dereceleri: her zaman renk + ikon + YAZI birlikte kullanılır ---
// "fg" yazı/ikon rengi (koyu, okunaklı), "bg" kart zemini (açık), "border" kart kenarı
data class SeverityColors(val fg: Color, val bg: Color, val border: Color)

val SafeColors = SeverityColors(Color(0xFF1E6B3F), Color(0xFFE7F4EA), Color(0xFF6DBB86))
val MildColors = SeverityColors(Color(0xFF7A5300), Color(0xFFFFF5D6), Color(0xFFE5B729))
val ModerateColors = SeverityColors(Color(0xFF9A4300), Color(0xFFFFEBDA), Color(0xFFF08A3C))
val SevereColors = SeverityColors(Color(0xFFB3261E), Color(0xFFFDE8E6), Color(0xFFE5534B))
val UnknownColors = SeverityColors(Color(0xFF4F5A54), Color(0xFFEEEFEB), Color(0xFFB7BDB8))
