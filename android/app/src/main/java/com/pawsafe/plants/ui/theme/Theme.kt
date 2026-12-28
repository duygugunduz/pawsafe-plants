package com.pawsafe.plants.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Tasarım kararı: yalnızca açık tema. Telefonun duvar kâğıdına göre renk değiştiren
// "dinamik renk" kapalı; derece renklerinin anlamı her telefonda aynı kalmalı.
private val PawSafeColors = lightColorScheme(
    primary = Forest,
    onPrimary = Color.White,
    primaryContainer = SageLight,
    onPrimaryContainer = Forest,
    secondary = Sage,
    background = Cream,
    onBackground = Ink,
    surface = CardWhite,
    onSurface = Ink,
    onSurfaceVariant = InkMuted,
    outline = Outline,
)

private val PawSafeShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),   // kartlar: 18–22 dp
    large = RoundedCornerShape(28.dp),    // butonlar (hap şekli) ve büyük paneller
)

@Composable
fun PawSafeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PawSafeColors,
        typography = Typography,
        shapes = PawSafeShapes,
        content = content,
    )
}
