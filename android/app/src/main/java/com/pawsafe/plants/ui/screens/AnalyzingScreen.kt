package com.pawsafe.plants.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.pawsafe.plants.ui.theme.Forest
import com.pawsafe.plants.ui.theme.SageLight

/** Ekran 4a – Analiz ediliyor. Sade: dönen gösterge + küçük fotoğraf önizlemesi. */
@Composable
fun AnalyzingScreen(photo: Bitmap?) {
    Box(Modifier.fillMaxSize().background(OverlayColor), contentAlignment = Alignment.Center) {
        // Tasarımdaki gibi arkada fotoğrafın bulanık hâli (blur Android 12+; eskilerde yalnızca karartma)
        if (photo != null) {
            Image(photo.asImageBitmap(), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().blur(24.dp))
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)))
        }
        Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp, modifier = Modifier.fillMaxWidth(0.74f)) {
            Column(Modifier.padding(vertical = 36.dp, horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(100.dp), color = Forest, trackColor = SageLight, strokeWidth = 6.dp)
                    Box(Modifier.size(62.dp).clip(androidx.compose.foundation.shape.CircleShape).background(Forest), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Eco, null, tint = Color.White, modifier = Modifier.size(34.dp))
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("Bitki tanınıyor…", style = MaterialTheme.typography.titleLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                if (photo != null) {
                    Spacer(Modifier.height(16.dp))
                    Image(photo.asImageBitmap(), null, contentScale = ContentScale.Crop, modifier = Modifier.size(130.dp).clip(MaterialTheme.shapes.medium))
                }
            }
        }
    }
}

private val OverlayColor = androidx.compose.ui.graphics.Color(0xFF2B3A32)
