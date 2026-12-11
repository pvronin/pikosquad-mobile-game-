package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val PikoLightColorScheme = lightColorScheme(
    primary = PikoOrange,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE5C2),
    onPrimaryContainer = PikoInk,
    secondary = PikoBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD9E8FF),
    onSecondaryContainer = PikoInk,
    tertiary = PikoMint,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD0F4F0),
    onTertiaryContainer = PikoInk,
    background = PikoCream,
    onBackground = PikoInk,
    surface = PikoCardBg,
    onSurface = PikoInk,
    surfaceVariant = PikoCreamDark,
    onSurfaceVariant = PikoMutedInk,
    error = PikoCoral,
    onError = Color.White,
    outline = PikoOutline
)

private val PikoShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PikoLightColorScheme,
        typography = Typography,
        shapes = PikoShapes,
        content = content
    )
}
