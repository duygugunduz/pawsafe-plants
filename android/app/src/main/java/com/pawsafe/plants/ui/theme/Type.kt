package com.pawsafe.plants.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Şimdilik Android'in varsayılan yazı tipi. Nunito Sans dosyaları res/font'a eklenince
// yalnızca bu satır değişecek; tüm ekranlar otomatik olarak yeni yazı tipini kullanacak.
val AppFont: FontFamily = FontFamily.Default

private fun style(size: Int, weight: FontWeight, line: Int) =
    TextStyle(fontFamily = AppFont, fontWeight = weight, fontSize = size.sp, lineHeight = line.sp)

val Typography = Typography(
    displaySmall = style(34, FontWeight.ExtraBold, 40),   // "PawSafe" logosu
    headlineSmall = style(24, FontWeight.Bold, 30),       // bitki adı
    titleLarge = style(20, FontWeight.Bold, 26),          // ekran başlıkları
    titleMedium = style(17, FontWeight.Bold, 22),         // kart başlıkları, derece yazısı
    bodyLarge = style(16, FontWeight.Normal, 23),
    bodyMedium = style(14, FontWeight.Normal, 20),
    labelLarge = style(16, FontWeight.Bold, 20),          // buton yazısı
    labelMedium = style(13, FontWeight.SemiBold, 18),
)
