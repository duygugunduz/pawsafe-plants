package com.pawsafe.plants.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import com.pawsafe.plants.R
import com.pawsafe.plants.ui.components.AnimalFace
import com.pawsafe.plants.ui.components.LeafCorners
import com.pawsafe.plants.ui.theme.Forest
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pawsafe.plants.data.PetChoice
import com.pawsafe.plants.ui.components.DisclaimerNote
import com.pawsafe.plants.ui.components.PawLogo
import com.pawsafe.plants.ui.components.PrimaryButton
import com.pawsafe.plants.ui.components.SecondaryButton
import com.pawsafe.plants.ui.components.TipCard
import com.pawsafe.plants.ui.components.emoji
import com.pawsafe.plants.ui.components.possessive
import com.pawsafe.plants.ui.components.trName
import com.pawsafe.plants.ui.theme.ForestDark
import com.pawsafe.plants.ui.theme.Sage
import com.pawsafe.plants.ui.theme.SageLight

/** Ekran 2 – Ana ekran (tasarım panosuna göre): başlık, seçili hayvan, bitki çizimi, iki buton. */
@Composable
fun HomeScreen(pet: PetChoice, onCamera: () -> Unit, onGallery: () -> Unit, onSettings: () -> Unit) {
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LeafCorners()
        Column(
            Modifier.fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Üst satır: ortada uygulama adı, sağda ayarlar
            Box(Modifier.fillMaxWidth()) {
                Text(
                    "PawSafe", style = MaterialTheme.typography.headlineSmall.copy(fontSize = 28.sp, fontWeight = FontWeight.ExtraBold),
                    color = Forest, modifier = Modifier.align(Alignment.Center),
                )
                IconButton(onClick = onSettings, modifier = Modifier.align(Alignment.CenterEnd)) {
                    Icon(Icons.Outlined.Settings, contentDescription = "Ayarlar", tint = ForestDark, modifier = Modifier.size(28.dp))
                }
            }
            Spacer(Modifier.height(6.dp))
            // Seçili hayvan etiketi (hap şeklinde)
            Row(
                Modifier.clip(RoundedCornerShape(50)).background(SageLight)
                    .border(1.dp, Sage.copy(alpha = 0.6f), RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Seçili: ", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium), color = ForestDark)
                pet.animals.forEach { AnimalFace(it, 22.dp); Spacer(Modifier.width(4.dp)) }
                Text(pet.trName(), style = MaterialTheme.typography.labelLarge, color = ForestDark)
            }

            // Tasarımdaki monstera çizimi (panodan kesildi; dekoratif)
            Spacer(Modifier.height(12.dp))
            Image(painterResource(R.drawable.home_monstera), null, Modifier.fillMaxWidth().aspectRatio(690f / 468f))
            Spacer(Modifier.height(12.dp))

            Text(
                "Bitkinin fotoğrafını çek,\n${pet.possessive()} için güvenli mi öğren.",
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 20.sp, lineHeight = 27.sp, fontWeight = FontWeight.Bold),
                color = ForestDark, textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(24.dp))
            // Ana buton en belirgin öğe; galeri ikincil
            PrimaryButton("Fotoğraf Çek", onCamera, icon = Icons.Rounded.PhotoCamera)
            Spacer(Modifier.height(12.dp))
            SecondaryButton("Galeriden Seç", onGallery, icon = Icons.Rounded.PhotoLibrary)
            Spacer(Modifier.height(18.dp))
            TipCard("İpucu: Aydınlıkta, yapraklar kareyi dolduracak kadar yakından çek.", Modifier.padding(horizontal = 24.dp))
            Spacer(Modifier.height(14.dp))
            DisclaimerNote(shield = true, modifier = Modifier.padding(horizontal = 56.dp))
            Spacer(Modifier.height(24.dp))
        }
    }
}
