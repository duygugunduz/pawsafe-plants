package com.pawsafe.plants.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Info
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.text.font.FontWeight
import com.pawsafe.plants.ui.components.LeafCorners
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import com.pawsafe.plants.ui.theme.ForestDark
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.pawsafe.plants.data.PetChoice
import com.pawsafe.plants.ui.components.PetSelector
import com.pawsafe.plants.ui.theme.Forest
import com.pawsafe.plants.ui.theme.InkMuted
import com.pawsafe.plants.ui.theme.Outline

/** Ekran 7 – Ayarlar: hayvan seçimi, hakkında, kaynaklar, yasal not (ayrı bölümler). */
@Composable
fun SettingsScreen(pet: PetChoice, plantCount: Int, onPetChange: (PetChoice) -> Unit, onBack: () -> Unit) {
    val uri = LocalUriHandler.current
  Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    LeafCorners(top = false)
    Column(
        Modifier.fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
    ) {
        // Tasarımdaki gibi başlık ortada, geri oku solda
        Box(Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri") }
            Text("Ayarlar", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center))
        }
        Spacer(Modifier.height(12.dp))
        Text("Hayvan Seçimi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        PetSelector(pet, compact = true, onSelect = onPetChange)

        Spacer(Modifier.height(20.dp))
        Section(Icons.Outlined.Info, "Hakkında") {
            Text("$plantCount ev bitkisi türünü tanır. Model: ConvNeXt-Tiny (transfer öğrenme), test doğruluğu %93,5.", style = MaterialTheme.typography.bodyLarge)
            Text("Tamamen çevrimdışı çalışır; fotoğrafın telefondan dışarı gönderilmez.", style = MaterialTheme.typography.bodyLarge)
            Text("Model emin değilse (güven < %85) en olası 3 tür gösterilir; birinde risk varsa uyarı verilir.", style = MaterialTheme.typography.bodyLarge, color = InkMuted)
        }
        Section(Icons.Outlined.Eco, "Kaynaklar") {
            Link("ASPCA – Toxic and Non-Toxic Plants") { uri.openUri("https://www.aspca.org/pet-care/aspca-poison-control/toxic-and-non-toxic-plants") }
            Link("NC State Extension – Plant Toolbox") { uri.openUri("https://plants.ces.ncsu.edu/") }
        }
        Section(Icons.Outlined.Balance, "Yasal Not") {
            Text("Bu uygulama veteriner tavsiyesi yerine geçmez. Acil durumda hemen veterinerinize başvurun.", style = MaterialTheme.typography.bodyLarge)
        }
        Spacer(Modifier.height(72.dp))   // alttaki yapraklar metnin üstüne binmesin
    }
  }
}

@Composable
private fun Section(icon: ImageVector, title: String, content: @Composable () -> Unit) {
    // Tasarımdaki gibi kartsız sade satır: solda büyük çizgi ikon, sağda başlık + içerik, altta ince çizgi
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(vertical = 14.dp), verticalAlignment = Alignment.Top) {
            Icon(icon, null, tint = ForestDark, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(16.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                content()
            }
        }
        HorizontalDivider(color = Outline)
    }
}

@Composable
private fun Link(text: String, onClick: () -> Unit) {
    Text(
        text, color = Forest, textDecoration = TextDecoration.Underline,
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.clickable(onClick = onClick).padding(vertical = 6.dp),
    )
}
