package com.pawsafe.plants.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pawsafe.plants.R
import com.pawsafe.plants.data.PetChoice
import com.pawsafe.plants.ui.components.PetSelector
import com.pawsafe.plants.ui.components.PrimaryButton
import com.pawsafe.plants.ui.components.trName
import com.pawsafe.plants.ui.theme.ForestDark
import com.pawsafe.plants.ui.theme.InkMuted

// Tasarım panelindeki zemin rengi (resimlerin kenarları bu renkle kaynaşsın diye birebir aynı)
private val OnbBackground = Color(0xFFFCF9EF)

/**
 * Ekran 1 – Giriş. İlk açılışta hayvan seçimi; sonraki açılışlarda aynı ekran "Tekrar hoş geldin!" ve Başla düğmesiyle gelir (seçim yok; kullanıcı Başla'ya basınca ana ekran açılır; hayvan Ayarlar'dan değişir).
 * Görseller Duygu'nun tasarım panelinden kesildi: res/drawable-nodpi/onb_*, face_*; yaprak ve pati vektörleri src/make_art.py ile üretilir.
 */
@Composable
fun OnboardingScreen(
    welcomeBack: PetChoice? = null,          // doluysa: sonraki açılış -> hayvan seçimi yok, karşılama var
    onWelcomeDone: () -> Unit = {},
    onDone: (PetChoice) -> Unit = {},
) {
    var selected by rememberSaveable { mutableStateOf<PetChoice?>(null) }

    Box(Modifier.fillMaxSize().background(OnbBackground)) {
        // Köşe yaprakları: yalnızca süs, içeriğin arkasında kalır
        Image(painterResource(R.drawable.leaf_tl), null, Modifier.align(Alignment.TopStart).width(86.dp))
        Image(painterResource(R.drawable.leaf_bl), null, Modifier.align(Alignment.BottomStart).width(70.dp))
        Image(painterResource(R.drawable.leaf_br), null, Modifier.align(Alignment.BottomEnd).width(60.dp))

        Column(
            Modifier.fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(12.dp))
            // Logo: vektör pati + gerçek yazı (her ekranda keskin)
            Image(painterResource(R.drawable.onb_paw), null, Modifier.width(96.dp).aspectRatio(190f / 170f))
            Text("PawSafe", fontSize = 46.sp, lineHeight = 50.sp, fontWeight = FontWeight.ExtraBold, color = ForestDark)
            Text("Plants", fontSize = 30.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold, color = Color(0xFF5E9646))
            Spacer(Modifier.height(14.dp))
            Text(
                "Evcil hayvanın için\nzehirli bitkileri tanı.",
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 19.sp, lineHeight = 25.sp, fontWeight = FontWeight.Medium),
                color = ForestDark, textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            // Kahraman görseli: kedi ve köpek (tam genişlik, oranı korunur)
            Image(
                painterResource(R.drawable.onb_hero), "Bir kedi ve bir köpek",
                Modifier.fillMaxWidth().aspectRatio(841f / 365f), contentScale = ContentScale.FillWidth,
            )

            if (welcomeBack != null) {
                Column(Modifier.padding(horizontal = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(Modifier.height(28.dp))
                    Text(
                        "Tekrar hoş geldin!",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 26.sp, fontWeight = FontWeight.Bold),
                        color = ForestDark, modifier = Modifier.semantics { heading() },
                    )
                    Image(painterResource(R.drawable.onb_divider), null, Modifier.width(210.dp).padding(vertical = 8.dp))
                    Text(
                        "Seçili: ${welcomeBack.trName()}",
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp), color = InkMuted,
                    )
                    Spacer(Modifier.height(24.dp))
                    PrimaryButton(
                        "Başla", onClick = onWelcomeDone,
                        trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                    Spacer(Modifier.height(16.dp))
                }
            } else
            Column(Modifier.padding(horizontal = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Evinde hangi hayvan var?",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 23.sp, fontWeight = FontWeight.Bold),
                    color = ForestDark, modifier = Modifier.semantics { heading() },
                )
                Image(painterResource(R.drawable.onb_divider), null, Modifier.width(210.dp).padding(vertical = 8.dp))
                PetSelector(selected) { selected = it }

                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Info, null, tint = ForestDark, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Bunu sonra Ayarlar'dan\ndeğiştirebilirsin.", style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp), color = InkMuted)
                }
                Spacer(Modifier.height(18.dp))
                // Seçim yapılmadan buton pasif; tasarımdaki gibi ok simgesi yazının sağında
                PrimaryButton(
                    "Devam Et", onClick = { selected?.let(onDone) }, enabled = selected != null,
                    trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
