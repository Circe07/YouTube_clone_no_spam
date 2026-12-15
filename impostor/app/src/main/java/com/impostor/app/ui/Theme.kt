package com.impostor.app.ui

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Bg = Color(0xFF0F0B1E)
val Surface1 = Color(0xFF1B1433)
val Surface2 = Color(0xFF2A2048)
val Accent = Color(0xFFFF4D6D)
val Accent2 = Color(0xFF7C5CFF)
val Good = Color(0xFF3DDC97)
val TextDim = Color(0xFFB4ABD1)

private val scheme = darkColorScheme(
    primary = Accent, onPrimary = Color.White,
    secondary = Accent2, onSecondary = Color.White,
    background = Bg, onBackground = Color.White,
    surface = Surface1, onSurface = Color.White,
    surfaceVariant = Surface2, onSurfaceVariant = TextDim,
    outline = Color(0xFF4A3F73)
)

/** Siempre oscuro: es un juego de fiesta y se usa de noche. */
@Composable
fun ImpostorTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, content = content)
}
