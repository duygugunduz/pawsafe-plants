package com.pawsafe.plants.ui.screens

import android.graphics.Bitmap
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.rounded.Share
import androidx.compose.ui.platform.LocalContext
import com.pawsafe.plants.ui.components.style
import com.pawsafe.plants.ui.components.trName
import com.pawsafe.plants.ui.theme.Sage
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.pawsafe.plants.data.Animal
import com.pawsafe.plants.data.Candidate
import com.pawsafe.plants.data.PlantInfo
import com.pawsafe.plants.data.Severity
import com.pawsafe.plants.data.Verdict
import com.pawsafe.plants.ui.components.AnimalCard
import com.pawsafe.plants.ui.components.DisclaimerNote
import com.pawsafe.plants.ui.components.PrimaryButton
import com.pawsafe.plants.ui.components.ScientificName
import com.pawsafe.plants.ui.components.SeverityChip
import com.pawsafe.plants.ui.components.TipCard
import com.pawsafe.plants.ui.components.possessive
import com.pawsafe.plants.ui.theme.Forest
import com.pawsafe.plants.ui.theme.InkMuted
import com.pawsafe.plants.ui.theme.MildColors
import com.pawsafe.plants.ui.theme.Outline
import com.pawsafe.plants.ui.theme.SageLight
import com.pawsafe.plants.ui.theme.UnknownColors
import kotlin.math.roundToInt

/** Ekran 5 (emin) ve Ekran 6 (emin değil) – aynı iskelet, farklı içerik. */
@Composable
fun ResultScreen(verdict: Verdict, photo: Bitmap?, onNewPhoto: () -> Unit, onBack: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri") }
            Text("Sonuç", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            // Paylaş: sonucu metin olarak telefonun paylaşım menüsüne verir (uygulama internete çıkmaz)
            val context = LocalContext.current
            IconButton(onClick = { shareResult(context, verdict) }) {
                Icon(Icons.Rounded.Share, contentDescription = "Sonucu paylaş")
            }
        }
        if (photo != null) {
            Spacer(Modifier.height(8.dp))
            Image(photo.asImageBitmap(), "Çekilen fotoğraf", contentScale = ContentScale.Crop,
                modifier = Modifier.size(132.dp).clip(MaterialTheme.shapes.medium))
        }
        Spacer(Modifier.height(14.dp))

        if (verdict.confident) ConfidentContent(verdict) else UncertainContent(verdict)

        Spacer(Modifier.height(16.dp))
        SourceLine(verdict.top.plant)
        Spacer(Modifier.height(8.dp))
        DisclaimerNote()
        Spacer(Modifier.height(16.dp))
        PrimaryButton(if (verdict.confident) "Yeni Fotoğraf" else "Tekrar Çek", onNewPhoto, icon = Icons.Rounded.PhotoCamera)
        Spacer(Modifier.height(12.dp))
    }
}

/** Ekran 5: tek tür, güven çubuğu ve seçili her hayvan için ayrı kart. */
@Composable
private fun ConfidentContent(v: Verdict) {
    val p = v.top.plant
    Text(p.trName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
    ScientificName(p.scientificName)
    Spacer(Modifier.height(12.dp))
    ConfidenceBar(v.top.prob)
    Spacer(Modifier.height(16.dp))
    // En tehlikeli kart en üstte: ciddi bir uyarı aşağıda kaybolmasın
    v.animals.sortedByDescending { dangerRank(p.forAnimal(it).severity) }
        .forEach { a ->
            AnimalCard(a, p.forAnimal(a), p.toxicParts)
            Spacer(Modifier.height(12.dp))
        }
}

/** Ekran 6: uyarı bandı + olası 3 tür; satıra dokununca o türün kartları açılır. */
@Composable
private fun UncertainContent(v: Verdict) {
    val petWord = if (v.animals.size == 2) "evcil hayvanların" else v.animals.first().possessive()
    val colors = if (v.warning) MildColors else UnknownColors
    Surface(shape = MaterialTheme.shapes.medium, color = colors.bg, border = BorderStroke(1.5.dp, colors.border), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Icon(if (v.warning) Icons.Rounded.Warning else Icons.Rounded.HelpOutline, null, tint = colors.fg, modifier = Modifier.size(48.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    if (v.warning) "DİKKAT – ZEHİRLİ OLABİLİR" else "EMİN DEĞİLİZ",
                    style = MaterialTheme.typography.headlineSmall, color = colors.fg, fontWeight = FontWeight.ExtraBold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    if (v.warning) "Bitkiden emin olamadık. Olası türlerden en az biri $petWord için zehirli olabilir."
                    else "Bitkiden emin olamadık. Olası türler aşağıda; hiçbiri için bilinen bir risk yok.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
    Spacer(Modifier.height(16.dp))
    Text("Olası Türler:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
    Spacer(Modifier.height(8.dp))
    v.candidates.forEachIndexed { i, c ->
        CandidateRow(i + 1, c, v.animals)
        Spacer(Modifier.height(8.dp))
    }
    Spacer(Modifier.height(4.dp))
    TipCard("İpucu: Daha yakından ve aydınlık bir yerde tekrar çekmeyi dene.")
}

@Composable
private fun CandidateRow(rank: Int, c: Candidate, animals: List<Animal>) {
    var open by remember { mutableStateOf(false) }
    Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, Outline), modifier = Modifier.fillMaxWidth()) {
        Column {
            Row(
                Modifier.fillMaxWidth().clickable { open = !open }.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Sıra numarası açık yeşil daire içinde
                Box(Modifier.size(30.dp).clip(CircleShape).background(SageLight), contentAlignment = Alignment.Center) {
                    Text("$rank", style = MaterialTheme.typography.titleMedium, color = Forest, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(c.plant.trName, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f, fill = false))
                        Spacer(Modifier.width(8.dp))
                        Text("%${(c.prob * 100).roundToInt()}", style = MaterialTheme.typography.titleMedium, color = InkMuted)
                    }
                    Spacer(Modifier.height(6.dp))
                    // Seçili her hayvan için derece rozeti (ikon + kısa yazı)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        animals.forEach { SeverityChip(c.plant.forAnimal(it), it) }
                    }
                }
                Icon(if (open) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, contentDescription = if (open) "Kapat" else "Ayrıntı", tint = InkMuted)
            }
            AnimatedVisibility(open) {
                Column(Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp)) {
                    ScientificName(c.plant.scientificName)
                    Spacer(Modifier.height(8.dp))
                    animals.forEach { a ->
                        AnimalCard(a, c.plant.forAnimal(a), c.plant.toxicParts)
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ConfidenceBar(prob: Float) {
    // Tasarımdaki gibi tek satır: "Güven: %97" + çubuk
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("Güven: %${(prob * 100).roundToInt()}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(12.dp))
        LinearProgressIndicator(
            progress = { prob }, color = Sage, trackColor = SageLight, drawStopIndicator = {},
            modifier = Modifier.weight(1f).height(8.dp).clip(MaterialTheme.shapes.small),
        )
    }
}

/** Kaynak satırı: kaydın kaynak bağlantıları (dokununca tarayıcıda açılır). */
@Composable
private fun SourceLine(p: PlantInfo) {
    val uri = LocalUriHandler.current
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        Text("Kaynak: ", style = MaterialTheme.typography.bodyMedium, color = InkMuted)
        p.sources.distinctBy { sourceName(it) }.forEachIndexed { i, url ->
            if (i > 0) Text(", ", style = MaterialTheme.typography.bodyMedium, color = InkMuted)
            Text(
                sourceName(url), color = Forest, fontWeight = FontWeight.SemiBold, textDecoration = TextDecoration.Underline,
                style = MaterialTheme.typography.bodyMedium, modifier = Modifier.clickable { uri.openUri(url) },
            )
        }
    }
}

/** Kart sıralaması için tehlike sırası: bilgi yok, güvenliden daha riskli sayılır. */
private fun dangerRank(s: Severity) = when (s) {
    Severity.SAFE -> 0; Severity.UNKNOWN -> 1; Severity.MILD -> 2; Severity.MODERATE -> 3; Severity.SEVERE -> 4
}

private fun sourceName(url: String) = when {
    "aspca" in url -> "ASPCA"
    "ncsu" in url -> "NC State"
    else -> url.substringAfter("//").substringBefore("/")
}

/** Paylaşım metni: tür, güven, seçili hayvan(lar) için derece ve yasal not. */
private fun shareResult(context: Context, v: Verdict) {
    val text = buildString {
        if (v.confident) {
            val p = v.top.plant
            appendLine("PawSafe sonucu: ${p.trName} (${p.scientificName}), güven %${(v.top.prob * 100).roundToInt()}")
            v.animals.forEach { a -> appendLine("${a.trName()}: ${p.forAnimal(a).let { it.caution.ifBlank { it.severity.style().label } }}") }
        } else {
            appendLine("PawSafe sonucu: bitkiden emin olunamadı." + if (v.warning) " DİKKAT – ZEHİRLİ OLABİLİR." else "")
            v.candidates.forEachIndexed { i, c -> appendLine("${i + 1}. ${c.plant.trName} (%${(c.prob * 100).roundToInt()})") }
        }
        append("Bu uygulama veteriner tavsiyesi yerine geçmez.")
    }
    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
    context.startActivity(Intent.createChooser(send, "Sonucu paylaş"))
}
