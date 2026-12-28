package com.pawsafe.plants.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pawsafe.plants.ml.ImageQuality
import com.pawsafe.plants.ui.components.PrimaryButton
import com.pawsafe.plants.ui.components.SecondaryButton
import com.pawsafe.plants.ui.theme.MildColors

/** Ekran 4b – Fotoğraf kalite uyarısı. Arkada çekilen fotoğraf karartılmış görünür. */
@Composable
fun QualityScreen(photo: Bitmap, report: ImageQuality.Report, onRetake: () -> Unit, onContinue: () -> Unit) {
    val (title, body) = when {
        report.tooDark -> "Fotoğraf çok karanlık" to "Daha aydınlık bir yerde, bitkiye yakından tekrar çek."
        report.tooBright -> "Fotoğraf çok parlak" to "Doğrudan ışığa karşı çekme; bitkiye yakından tekrar çek."
        else -> "Fotoğraf net değil" to "Telefonu sabit tut, bitkiye yakından ve aydınlık bir yerde tekrar çek."
    }
    Box(Modifier.fillMaxSize()) {
        Image(photo.asImageBitmap(), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)))
        Surface(
            shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp,
            modifier = Modifier.align(Alignment.Center).padding(24.dp),
        ) {
            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Rounded.Warning, null, tint = MildColors.border, modifier = Modifier.size(64.dp))
                Spacer(Modifier.height(12.dp))
                Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text(body, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
                Spacer(Modifier.height(20.dp))
                PrimaryButton("Tekrar Çek", onRetake)
                Spacer(Modifier.height(10.dp))
                SecondaryButton("Yine de Devam Et", onContinue)
            }
        }
    }
}
