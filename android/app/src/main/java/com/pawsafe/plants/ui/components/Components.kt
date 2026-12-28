package com.pawsafe.plants.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dangerous
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pawsafe.plants.R
import com.pawsafe.plants.data.Animal
import com.pawsafe.plants.data.AnimalInfo
import com.pawsafe.plants.data.PetChoice
import com.pawsafe.plants.data.Severity
import com.pawsafe.plants.ui.theme.Forest
import com.pawsafe.plants.ui.theme.InkMuted
import com.pawsafe.plants.ui.theme.MildColors
import com.pawsafe.plants.ui.theme.ModerateColors
import com.pawsafe.plants.ui.theme.Outline
import com.pawsafe.plants.ui.theme.SafeColors
import com.pawsafe.plants.ui.theme.Sage
import com.pawsafe.plants.ui.theme.SageLight
import com.pawsafe.plants.ui.theme.SevereColors
import com.pawsafe.plants.ui.theme.SeverityColors
import com.pawsafe.plants.ui.theme.UnknownColors

// ---------------------------------------------------------------------------
// Derece görünümü: renk + ikon + yazı + yönlendirme. Renk HİÇBİR ZAMAN tek başına değil.
// ---------------------------------------------------------------------------
data class SeverityStyle(
    val colors: SeverityColors,
    val icon: ImageVector,
    val label: String,
    val guidance: String,
)

fun Severity.style(): SeverityStyle = when (this) {
    Severity.SAFE -> SeverityStyle(SafeColors, Icons.Rounded.CheckCircle, "GÜVENLİ", "Bilinen bir zehirlilik yok.")
    Severity.MILD -> SeverityStyle(MildColors, Icons.Rounded.Warning, "HAFİF ZEHİRLİ", "Belirti görürseniz veterinerinize danışın.")
    Severity.MODERATE -> SeverityStyle(ModerateColors, Icons.Rounded.Warning, "ORTA ZEHİRLİ", "Veterinerinizi arayın.")
    Severity.SEVERE -> SeverityStyle(SevereColors, Icons.Rounded.Dangerous, "CİDDİ ZEHİRLİ", "Hemen veterinere gidin!")
    Severity.UNKNOWN -> SeverityStyle(UnknownColors, Icons.Rounded.QuestionMark, "BİLGİ YOK", "Güvenilir kaynakta bilgi bulunamadı; dikkatli olun.")
}

/** Türkçe büyük harf kuralı: "kedi" -> "KEDİ" (İngilizce kuralla "KEDI" olurdu). */
val TR: java.util.Locale = java.util.Locale.forLanguageTag("tr-TR")

fun Animal.emoji() = if (this == Animal.CAT) "🐱" else "🐶"
/** Tasarım panelinden kesilen çizim yüz (emoji yerine). */
fun Animal.faceRes() = if (this == Animal.CAT) R.drawable.face_cat else R.drawable.face_dog

@Composable
fun AnimalFace(animal: Animal, height: Dp, modifier: Modifier = Modifier) {
    Image(painterResource(animal.faceRes()), null, modifier.height(height))
}
fun Animal.trName() = if (this == Animal.CAT) "Kedi" else "Köpek"
fun Animal.possessive() = if (this == Animal.CAT) "kedin" else "köpeğin"

fun PetChoice.emoji() = animals.joinToString("") { it.emoji() }
fun PetChoice.trName() = when (this) {
    PetChoice.CAT -> "Kedi"; PetChoice.DOG -> "Köpek"; PetChoice.BOTH -> "Kedi ve köpek"
}
fun PetChoice.possessive() = when (this) {
    PetChoice.CAT -> "kedin"; PetChoice.DOG -> "köpeğin"; PetChoice.BOTH -> "evcil hayvanların"
}

// ---------------------------------------------------------------------------
// Logo
// ---------------------------------------------------------------------------
@Composable
fun PawLogo(size: Dp, modifier: Modifier = Modifier) {
    Image(painterResource(R.drawable.ic_pawsafe_logo), contentDescription = null, modifier = modifier.size(size))
}

@Composable
fun Wordmark(big: Boolean = true) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("PawSafe", style = MaterialTheme.typography.displaySmall.copy(fontSize = if (big) 40.sp else 30.sp), color = Forest)
        Text("Plants", style = MaterialTheme.typography.displaySmall.copy(fontSize = if (big) 32.sp else 24.sp, lineHeight = 30.sp), color = Sage)
    }
}

// ---------------------------------------------------------------------------
// Butonlar (yükseklik 56 dp, hap şekli)
// ---------------------------------------------------------------------------
@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null, enabled: Boolean = true, trailingIcon: ImageVector? = null) {
    Button(
        onClick = onClick, enabled = enabled,
        modifier = modifier.fillMaxWidth().height(56.dp),
        shape = MaterialTheme.shapes.large,
        colors = ButtonDefaults.buttonColors(containerColor = Forest, disabledContainerColor = Forest.copy(alpha = 0.35f), disabledContentColor = Color.White),
    ) {
        if (icon != null) { Icon(icon, null); Spacer(Modifier.width(10.dp)) }
        Text(text, style = MaterialTheme.typography.labelLarge)
        if (trailingIcon != null) { Spacer(Modifier.width(10.dp)); Icon(trailingIcon, null) }
    }
}

@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(56.dp),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.5.dp, Forest),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = Forest),
    ) {
        if (icon != null) { Icon(icon, null); Spacer(Modifier.width(10.dp)) }
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

// ---------------------------------------------------------------------------
// Hayvan seçimi (Ekran 1 ve Ayarlar'da aynı bileşen)
// ---------------------------------------------------------------------------
@Composable
fun PetSelector(selected: PetChoice?, compact: Boolean = false, onSelect: (PetChoice) -> Unit) {
    if (compact) {
        // Ayarlar (Ekran 7): üç küçük kart yan yana
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(
                Triple(PetChoice.CAT, listOf(R.drawable.face_cat), "Kedi"),
                Triple(PetChoice.DOG, listOf(R.drawable.face_dog), "Köpek"),
                Triple(PetChoice.BOTH, listOf(R.drawable.face_cat, R.drawable.face_dog), "İkisi de"),
            ).forEach { (choice, faces, label) ->
                PetOption(faces, label, selected == choice, Modifier.weight(1f), small = true) { onSelect(choice) }
            }
        }
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PetOption(listOf(R.drawable.face_cat), "Kedi", selected == PetChoice.CAT, Modifier.weight(1f)) { onSelect(PetChoice.CAT) }
            PetOption(listOf(R.drawable.face_dog), "Köpek", selected == PetChoice.DOG, Modifier.weight(1f)) { onSelect(PetChoice.DOG) }
        }
        PetOption(listOf(R.drawable.face_cat, R.drawable.face_dog), "İkisi de", selected == PetChoice.BOTH, Modifier.fillMaxWidth(), horizontal = true) { onSelect(PetChoice.BOTH) }
    }
}

@Composable
private fun PetOption(faces: List<Int>, label: String, selected: Boolean, modifier: Modifier, horizontal: Boolean = false, small: Boolean = false, onClick: () -> Unit) {
    val shape = MaterialTheme.shapes.medium
    Box(
        modifier
            .clip(shape)
            .background(if (selected) SageLight else Color.White)
            .border(if (selected) 2.5.dp else 1.dp, if (selected) Forest else Outline, shape)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = label + if (selected) ", seçili" else "" }
            .padding(vertical = if (horizontal) 14.dp else if (small) 12.dp else 18.dp, horizontal = if (small) 6.dp else 16.dp),
    ) {
        if (horizontal) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                // Tasarımdaki çizim yüzler (dekoratif; anlamı yanındaki yazı taşır)
                faces.forEach { Image(painterResource(it), null, Modifier.height(48.dp)) }
                Spacer(Modifier.width(20.dp))
                Text(label, style = MaterialTheme.typography.titleMedium)
            }
        } else {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                if (small) Row(Modifier.height(48.dp), verticalAlignment = Alignment.CenterVertically) {
                    faces.forEach { Image(painterResource(it), null, Modifier.height(if (faces.size > 1) 30.dp else 48.dp)) }
                } else Image(painterResource(faces.first()), null, Modifier.height(64.dp))
                Spacer(Modifier.height(8.dp))
                Text(label, style = MaterialTheme.typography.titleMedium)
            }
        }
        if (selected) {
            // Seçili kartta sağ üstte yeşil tik (tasarımdaki gibi)
            Box(
                Modifier.align(Alignment.TopEnd).size(28.dp).clip(CircleShape).background(Forest),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(18.dp)) }
        }
    }
}

// ---------------------------------------------------------------------------
// Derece rozeti (küçük) ve hayvan kartı (büyük)
// ---------------------------------------------------------------------------
@Composable
fun SeverityChip(info: AnimalInfo, animal: Animal) {
    val severity = info.severity
    val s = severity.style()
    // Kısa yazı da var: "Hafif" ve "Orta" aynı ikonu kullanıyor, renk tek başına ayırt ettirmesin
    val short = when (severity) {
        Severity.SAFE -> "Güvenli"; Severity.MILD -> "Hafif"; Severity.MODERATE -> "Orta"
        Severity.SEVERE -> "Ciddi"; Severity.UNKNOWN -> if (info.caution.isNotBlank()) "Sorunlu" else "Bilgi yok"
    }
    Row(
        Modifier.clip(RoundedCornerShape(50)).background(s.colors.bg).padding(horizontal = 8.dp, vertical = 4.dp)
            .semantics { contentDescription = "${animal.trName()}: $short" },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AnimalFace(animal, 16.dp)
        Spacer(Modifier.width(4.dp))
        Icon(s.icon, null, tint = s.colors.fg, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(short, color = s.colors.fg, style = MaterialTheme.typography.labelMedium)
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
/** Ekran 5'teki büyük kart: bir hayvan için derece, yönlendirme, belirtiler, zehirli kısım. */
@Composable
fun AnimalCard(animal: Animal, info: AnimalInfo, toxicParts: String) {
    val s = info.severity.style()
    val severe = info.severity == Severity.SEVERE
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = s.colors.bg,
        border = BorderStroke(if (severe) 3.dp else 1.5.dp, s.colors.border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AnimalFace(animal, if (severe) 48.dp else 42.dp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(animal.trName().uppercase(TR), style = MaterialTheme.typography.labelMedium, color = InkMuted)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(s.icon, null, tint = s.colors.fg, modifier = Modifier.size(if (severe) 28.dp else 24.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            // Uyarı varsa "bilgi yok" demek yanlış olur: bilinen tek şey sorunlu olduğu
                            if (info.caution.isNotBlank()) "DERECESİ BİLİNMİYOR" else s.label, color = s.colors.fg, fontWeight = FontWeight.ExtraBold,
                            style = if (severe) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleLarge,
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(info.caution.ifBlank { s.guidance }, style = MaterialTheme.typography.bodyLarge, fontWeight = if (severe) FontWeight.Bold else FontWeight.Normal, color = if (severe) s.colors.fg else MaterialTheme.colorScheme.onSurface)

            if (info.symptoms.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text("Görülebilecek rahatsızlıklar:", style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp))
                Spacer(Modifier.height(4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    info.symptoms.forEach { sym ->
                        Row(Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(7.dp).clip(CircleShape).background(s.colors.fg))
                            Spacer(Modifier.width(6.dp))
                            Text(sym.replaceFirstChar { it.uppercase(TR) }, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            if (info.toxic == true && toxicParts.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    "Zehirli kısım: " + toxicParts.replaceFirstChar { it.uppercase(TR) },
                    style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Küçük bilgi kutuları
// ---------------------------------------------------------------------------
@Composable
fun TipCard(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).background(Color(0xFFFFF7E0)).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Lightbulb, null, tint = Color(0xFFE0A800))
        Spacer(Modifier.width(10.dp))
        val prefix = "İpucu:"
        Text(
            if (text.startsWith(prefix)) buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(prefix) }
                append(text.removePrefix(prefix))
            } else AnnotatedString(text),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

/** Tasarımdaki köşe yaprakları (yalnızca süs). Ekranın en arkasına, Box içinde konur. */
@Composable
fun BoxScope.LeafCorners(top: Boolean = false) {
    Image(painterResource(R.drawable.leaf_bl), null, Modifier.align(Alignment.BottomStart).width(64.dp))
    Image(painterResource(R.drawable.leaf_br), null, Modifier.align(Alignment.BottomEnd).width(56.dp))
    if (top) Image(painterResource(R.drawable.leaf_tl), null, Modifier.align(Alignment.TopStart).width(80.dp))
}

@Composable
fun DisclaimerNote(modifier: Modifier = Modifier, shield: Boolean = false) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        Icon(if (shield) Icons.Rounded.VerifiedUser else Icons.Rounded.Info, null, tint = if (shield) Forest else InkMuted, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text("Bu uygulama veteriner tavsiyesi yerine geçmez.", style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp), color = InkMuted, textAlign = TextAlign.Center)
    }
}

@Composable
fun ScientificName(name: String) {
    Text(name, style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic, color = InkMuted, textAlign = TextAlign.Center)
}
