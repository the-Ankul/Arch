package com.ankul.clearnotes.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF2D6A4F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD8EFE4),
    onPrimaryContainer = Color(0xFF0E3423),
    secondary = Color(0xFF9C6B3B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF3E7D8),
    onSecondaryContainer = Color(0xFF3E260C),
    background = Color(0xFFF6F8F5),
    onBackground = Color(0xFF182620),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF182620),
    surfaceVariant = Color(0xFFEAF0EC),
    onSurfaceVariant = Color(0xFF475C52),
    outline = Color(0xFFBDCBC3)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7FD1AE),
    onPrimary = Color(0xFF083222),
    primaryContainer = Color(0xFF1D4938),
    onPrimaryContainer = Color(0xFFD5F3E5),
    secondary = Color(0xFFE3C08A),
    onSecondary = Color(0xFF3A280B),
    secondaryContainer = Color(0xFF4E3919),
    onSecondaryContainer = Color(0xFFF8E7C8),
    background = Color(0xFF0F1614),
    onBackground = Color(0xFFE5EEEA),
    surface = Color(0xFF16201D),
    onSurface = Color(0xFFE5EEEA),
    surfaceVariant = Color(0xFF22302C),
    onSurfaceVariant = Color(0xFFAABCB4),
    outline = Color(0xFF3B4D47)
)

@Composable
fun ClearNotesTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
