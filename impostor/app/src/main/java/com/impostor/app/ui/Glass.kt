package com.impostor.app.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.*

enum class Mood { Neutral, Crew, Impostor }

val PillShape = RoundedCornerShape(percent = 50)
fun cardShape(r: Int = Rd.lg) = RoundedCornerShape(r.dp)

// ───────────── Fondo ambiental: la luz que el vidrio refracta ─────────────

@Composable
fun AmbientBackground(mood: Mood, modifier: Modifier = Modifier) {
    val blue by animateColorAsState(
        when (mood) { Mood.Neutral -> AG.CrewGlow.copy(alpha = .40f); Mood.Crew -> AG.CrewGlow.copy(alpha = .80f); Mood.Impostor -> AG.CrewGlow.copy(alpha = .08f) },
        tween(600), label = "blue"
    )
    val red by animateColorAsState(
        when (mood) { Mood.Neutral -> AG.ImpostorGlow.copy(alpha = .28f); Mood.Crew -> AG.ImpostorGlow.copy(alpha = .04f); Mood.Impostor -> AG.ImpostorGlow.copy(alpha = .85f) },
        tween(600), label = "red"
    )
    val p by rememberInfiniteTransition(label = "drift").animateFloat(
        0f, 1f, infiniteRepeatable(tween(16000, easing = LinearEasing), RepeatMode.Reverse), label = "p"
    )
    Canvas(modifier.background(AG.Canvas)) {
        val r = size.maxDimension * .75f
        drawRect(Brush.radialGradient(listOf(blue, Color.Transparent), Offset(size.width * (.10f + .25f * p), size.height * (.10f + .08f * p)), r))
        drawRect(Brush.radialGradient(listOf(red, Color.Transparent), Offset(size.width * (.95f - .25f * p), size.height * (.88f - .08f * p)), r))
        drawRect(Brush.radialGradient(listOf(blue.copy(alpha = blue.alpha * .5f), Color.Transparent), Offset(size.width * .9f, size.height * (.35f + .1f * p)), r * .6f))
    }
}

// ───────────── Vidrio ─────────────

private val rim = Brush.verticalGradient(listOf(AG.GlassHighlight.copy(alpha = .34f), AG.GlassEdge, AG.GlassEdge.copy(alpha = .06f)))

/** Vidrio con desenfoque real del fondo (barras flotantes). Borde 1dp + brillo especular arriba + grano. */
fun Modifier.glassBlur(haze: HazeState, shape: Shape, tint: Color = AG.Surface, blur: Int = 32): Modifier =
    clip(shape)
        .hazeEffect(haze, HazeStyle(backgroundColor = AG.Canvas, tint = HazeTint(tint), blurRadius = blur.dp, noiseFactor = 0.035f))
        .border(1.dp, rim, shape)

/** Vidrio translúcido sin desenfoque (tarjetas dentro de una lista que se desplaza). */
fun Modifier.glassFlat(shape: Shape, tint: Color = AG.Surface, edge: Brush = rim): Modifier =
    clip(shape).background(tint).border(1.dp, edge, shape)

/** Pulsar = escala 0.97 con curva suave (150ms), nunca un cambio brusco de forma. */
fun Modifier.pressable(enabled: Boolean = true, onClick: () -> Unit): Modifier = composed {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val s by animateFloatAsState(if (pressed && enabled) .97f else 1f, tween(150), label = "press")
    graphicsLayer { scaleX = s; scaleY = s }.clickable(src, null, enabled = enabled, onClick = onClick)
}

// ───────────── Componentes ─────────────

@Composable
fun GlassCard(title: String? = null, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.fillMaxWidth().glassFlat(cardShape(Rd.lg)).padding(Sp.s5.dp),
        verticalArrangement = Arrangement.spacedBy(Sp.s3.dp)
    ) {
        if (title != null) Text(title, style = T.title3)
        content()
    }
}

/** Botón primario en cápsula. `color`/`onColor` por defecto: accent + ink-inverse. */
@Composable
fun PrimaryButton(
    text: String, modifier: Modifier = Modifier, enabled: Boolean = true,
    color: Color = AG.Accent, onColor: Color = AG.InkInverse, onClick: () -> Unit
) {
    Box(
        modifier.fillMaxWidth().height(56.dp).graphicsLayer { alpha = if (enabled) 1f else .4f }
            .clip(PillShape).background(color)
            .border(1.dp, Brush.verticalGradient(listOf(Color.White.copy(alpha = .45f), Color.White.copy(alpha = .05f))), PillShape)
            .pressable(enabled, onClick),
        contentAlignment = Alignment.Center
    ) { Text(text, style = T.headline, color = onColor) }
}

@Composable
fun GlassButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        modifier.glassFlat(PillShape).graphicsLayer { alpha = if (enabled) 1f else .4f }
            .pressable(enabled, onClick).padding(horizontal = Sp.s5.dp, vertical = Sp.s3.dp),
        contentAlignment = Alignment.Center
    ) { Text(text, style = T.headline) }
}

/** Control segmentado en cápsula; la opción activa usa accent-soft y texto ink. */
@Composable
fun Segmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().glassFlat(PillShape).padding(Sp.s1.dp)) {
        options.forEachIndexed { i, label ->
            val on = i == selected
            Box(
                Modifier.weight(1f).clip(PillShape)
                    .background(if (on) AG.AccentSoft else Color.Transparent)
                    .pressable { onSelect(i) }.padding(vertical = Sp.s3.dp),
                contentAlignment = Alignment.Center
            ) { Text(label, style = if (on) T.subheadline.copy(color = AG.Ink, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold) else T.subheadline.copy(color = AG.InkSecondary)) }
        }
    }
}

@Composable
fun Stepper(value: Int, onMinus: () -> Unit, onPlus: () -> Unit) {
    Row(Modifier.glassFlat(PillShape).padding(Sp.s1.dp), verticalAlignment = Alignment.CenterVertically) {
        StepperKey(onMinus) { Text("−", style = T.title2) }
        Text("$value", style = T.title3, modifier = Modifier.widthIn(min = 36.dp), textAlign = TextAlign.Center)
        StepperKey(onPlus) { Icon(Icons.Default.Add, "Más", tint = AG.Ink) }
    }
}

@Composable
private fun StepperKey(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(Modifier.size(40.dp).clip(CircleShape).background(AG.GlassEdge).pressable(onClick = onClick), contentAlignment = Alignment.Center) { content() }
}

/** Fila seleccionable (radio visual): activa = accent-soft + borde accent + check. */
@Composable
fun OptionRow(title: String, subtitle: String = "", selected: Boolean, onClick: () -> Unit) {
    val shape = cardShape(Rd.md)
    Row(
        Modifier.fillMaxWidth().clip(shape)
            .background(if (selected) AG.AccentSoft else AG.GlassEdge.copy(alpha = .06f))
            .border(if (selected) 1.5.dp else 1.dp, if (selected) AG.Accent else AG.GlassEdge, shape)
            .pressable(onClick = onClick).padding(Sp.s4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = T.headline)
            if (subtitle.isNotEmpty()) Text(subtitle, style = T.footnote.copy(color = AG.InkSecondary))
        }
        if (selected) Icon(Icons.Default.Check, null, tint = AG.Accent)
    }
}
