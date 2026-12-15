package com.impostor.app.ui

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.sp
import com.impostor.app.R

/** Tokens de "Aleh Glass" (tema oscuro) + colores propios del juego: azul = buenos, rojo = impostor. */
object AG {
    // Lienzo y vidrio
    val Canvas = Color(0xFF000000)
    val CanvasRaised = Color(0xFF1C1C1E)
    val Surface = Color(0x8528282A)        // surface        rgba(40,40,42,.52)
    val SurfaceStrong = Color(0xC228282A)  // surface-strong rgba(40,40,42,.76)
    val GlassEdge = Color(0x1FFFFFFF)      // glass-edge     rgba(255,255,255,.12)
    val GlassHighlight = Color(0x2EFFFFFF) // glass-highlight rgba(255,255,255,.18)

    // Texto
    val Ink = Color(0xFFF5F5F7)
    val InkSecondary = Color(0xFFAEAEB2)
    val InkTertiary = Color(0xFF8E8E93)
    val InkInverse = Color(0xFF0B0B0C)

    // Acento (azul) y estados
    val Accent = Color(0xFF84B7EE)
    val AccentPressed = Color(0xFF679FE9)
    val AccentSoft = Color(0x3884B7EE)
    val Danger = Color(0xFFF2A5A1)
    val FocusRing = Color(0xFF6AB2FF)

    // Roles del juego
    val CrewGlow = Color(0xFF3D7BFF)       // luz azul de los buenos
    val CrewGlass = Color(0x473D7BFF)
    val ImpostorGlow = Color(0xFFFF453A)   // luz roja del impostor
    val ImpostorGlass = Color(0x4DFF453A)
    val ImpostorButton = Color(0xFFD7352F) // texto blanco encima: contraste ≥ 4.5:1
}

// Espaciado (space-1..8) y radios (radius-*)
object Sp { val s1 = 4; val s2 = 8; val s3 = 12; val s4 = 16; val s5 = 20; val s6 = 24; val s7 = 32; val s8 = 40 }
object Rd { val xs = 6; val sm = 10; val md = 14; val lg = 20; val xl = 28; val xxl = 36 }

@OptIn(ExperimentalTextApi::class)
private fun jakarta(weight: Int) = Font(
    R.font.plus_jakarta_sans, FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight))
)

val Jakarta = FontFamily(jakarta(400), jakarta(600), jakarta(700), jakarta(800))

private fun ts(size: Int, line: Int, weight: Int) =
    TextStyle(fontFamily = Jakarta, fontSize = size.sp, lineHeight = line.sp, fontWeight = FontWeight(weight), color = AG.Ink)

/** Escala tipográfica de Aleh Glass. */
object T {
    val display = ts(34, 41, 700)
    val title1 = ts(28, 34, 700)
    val title2 = ts(22, 28, 700)
    val title3 = ts(20, 25, 600)
    val headline = ts(17, 22, 600)
    val body = ts(17, 22, 400)
    val callout = ts(16, 21, 400)
    val subheadline = ts(15, 20, 400)
    val footnote = ts(13, 18, 400)
    val caption = ts(12, 16, 400)
    val captionStrong = ts(12, 16, 600)
}

private val scheme = darkColorScheme(
    primary = AG.Accent, onPrimary = AG.InkInverse,
    secondary = AG.CrewGlow, onSecondary = Color.White,
    background = AG.Canvas, onBackground = AG.Ink,
    surface = AG.CanvasRaised, onSurface = AG.Ink,
    surfaceVariant = AG.Surface, onSurfaceVariant = AG.InkSecondary,
    error = AG.Danger, outline = AG.GlassEdge
)

/** Siempre oscuro: es un juego de fiesta y el vidrio luce más sobre negro. */
@Composable
fun ImpostorTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, content = content)
}
