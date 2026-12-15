package com.impostor.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.impostor.app.R
import com.impostor.app.data.HintMode
import com.impostor.app.game.GameViewModel
import com.impostor.app.game.Screen
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.delay

@Composable
fun AppRoot(vm: GameViewModel) {
    BackHandler(enabled = vm.screen != Screen.HOME) { vm.go(Screen.HOME) }
    val haze = remember { HazeState() }
    var mood by remember { mutableStateOf(Mood.Neutral) }
    // El ambiente solo cambia mientras se ve un rol o el resultado
    val ambient = if (vm.screen == Screen.RESULT) Mood.Impostor else if (vm.screen == Screen.REVEAL) mood else Mood.Neutral

    Box(Modifier.fillMaxSize().background(AG.Canvas)) {
        AmbientBackground(ambient, Modifier.fillMaxSize().hazeSource(haze))
        Box(Modifier.fillMaxSize().systemBarsPadding().imePadding()) {
            when (vm.screen) {
                Screen.HOME -> HomeScreen(vm, haze)
                Screen.CATEGORIES -> CategoriesScreen(vm, haze)
                Screen.REVEAL -> RevealScreen(vm) { mood = it }
                Screen.DISCUSS -> DiscussScreen(vm)
                Screen.RESULT -> ResultScreen(vm)
            }
        }
    }
}

// ───────────────────────── Inicio ─────────────────────────

@Composable
private fun HomeScreen(vm: GameViewModel, haze: HazeState) {
    val s = vm.settings
    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize().hazeSource(haze),
            contentPadding = PaddingValues(start = Sp.s4.dp, end = Sp.s4.dp, top = Sp.s4.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(Sp.s4.dp)
        ) {
            item {
                Column(Modifier.fillMaxWidth().padding(vertical = Sp.s4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(104.dp).glassFlat(CircleShape, AG.Surface), contentAlignment = Alignment.Center) {
                        Image(painterResource(R.drawable.ic_fg), null, Modifier.size(96.dp))
                    }
                    Spacer(Modifier.height(Sp.s4.dp))
                    Text("El Impostor", style = T.display)
                    Text("Sin anuncios. Sin internet. Todo desbloqueado.", style = T.subheadline.copy(color = AG.InkSecondary), textAlign = TextAlign.Center)
                }
            }
            item {
                GlassCard("Jugadores · ${vm.players.size}") {
                    vm.players.forEachIndexed { i, name -> PlayerRow(i, name, vm) }
                    GlassButton("Añadir jugador", Modifier.fillMaxWidth(), enabled = vm.players.size < 20) { vm.addPlayer() }
                    if (vm.players.size < 3) Text("Añade al menos 3 jugadores para empezar.", style = T.footnote.copy(color = AG.Danger))
                }
            }
            item {
                GlassCard("¿Qué ve el impostor?") {
                    HintMode.entries.forEach { m ->
                        OptionRow(m.label, m.description, s.hintMode == m) { vm.update { copy(hintMode = m) } }
                    }
                }
            }
            item {
                GlassCard("Ajustes") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Impostores", style = T.headline)
                            Text("Máximo ${vm.maxImpostors} con ${vm.players.size} jugadores", style = T.footnote.copy(color = AG.InkSecondary))
                        }
                        Stepper(
                            s.impostors.coerceAtMost(vm.maxImpostors),
                            { if (s.impostors > 1) vm.update { copy(impostors = impostors - 1) } },
                            { if (s.impostors < vm.maxImpostors) vm.update { copy(impostors = impostors + 1) } }
                        )
                    }
                    Text("Debate (minutos)", style = T.headline)
                    val times = listOf(0, 2, 3, 5, 8, 10)
                    Segmented(times.map { if (it == 0) "Sin" else "$it" }, times.indexOf(s.timerMinutes).coerceAtLeast(0)) { i ->
                        vm.update { copy(timerMinutes = times[i]) }
                    }
                }
            }
            item {
                GlassCard("Categorías") {
                    Text(
                        "${vm.effectiveCategories.size} de ${vm.categories.size} activas · ${vm.activeWordCount} palabras",
                        style = T.callout.copy(color = AG.InkSecondary)
                    )
                    GlassButton("Elegir categorías", Modifier.fillMaxWidth()) { vm.go(Screen.CATEGORIES) }
                }
            }
        }
        // Barra flotante de vidrio (equivalente a la TabBar de Aleh Glass)
        Box(
            Modifier.align(Alignment.BottomCenter).padding(Sp.s4.dp).fillMaxWidth()
                .glassBlur(haze, PillShape).padding(Sp.s2.dp)
        ) { PrimaryButton("Empezar partida", enabled = vm.canPlay) { vm.start() } }
    }
}

@Composable
private fun PlayerRow(i: Int, name: String, vm: GameViewModel) {
    val shape = cardShape(Rd.md)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Row(
            Modifier.weight(1f).clip(shape).background(AG.GlassEdge.copy(alpha = .06f)).border(1.dp, AG.GlassEdge, shape)
                .padding(horizontal = Sp.s4.dp, vertical = Sp.s3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${i + 1}", style = T.headline.copy(color = AG.InkTertiary), modifier = Modifier.width(26.dp))
            BasicTextField(
                value = name, onValueChange = { vm.renamePlayer(i, it) }, singleLine = true,
                textStyle = T.body, cursorBrush = SolidColor(AG.Accent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done), modifier = Modifier.weight(1f)
            )
        }
        val canRemove = vm.players.size > 3
        Box(
            Modifier.padding(start = Sp.s2.dp).size(44.dp).pressable(canRemove) { vm.removePlayer(i) },
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Default.Close, "Quitar jugador", tint = if (canRemove) AG.InkSecondary else AG.InkTertiary.copy(alpha = .3f)) }
    }
}

// ───────────────────────── Categorías ─────────────────────────

@Composable
private fun CategoriesScreen(vm: GameViewModel, haze: HazeState) {
    Box(Modifier.fillMaxSize()) {
        LazyVerticalGrid(
            GridCells.Fixed(2), Modifier.fillMaxSize().hazeSource(haze),
            contentPadding = PaddingValues(start = Sp.s4.dp, end = Sp.s4.dp, top = 88.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(Sp.s3.dp), horizontalArrangement = Arrangement.spacedBy(Sp.s3.dp)
        ) {
            items(vm.categories, key = { it.id }) { c ->
                val on = c.id in vm.effectiveCategories
                val shape = cardShape(Rd.lg)
                Column(
                    Modifier.fillMaxWidth().clip(shape)
                        .background(if (on) AG.AccentSoft else AG.Surface)
                        .border(if (on) 1.5.dp else 1.dp, if (on) AG.Accent else AG.GlassEdge, shape)
                        .pressable { vm.toggleCategory(c.id) }.padding(Sp.s4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(c.emoji, fontSize = 32.sp) // el emoji identifica el contenido de la categoría
                    Spacer(Modifier.height(Sp.s2.dp))
                    Text(c.name, style = T.headline, maxLines = 1)
                    Text("${c.words.size} palabras", style = T.footnote.copy(color = AG.InkSecondary))
                }
            }
        }
        // NavBar flotante
        Row(
            Modifier.align(Alignment.TopCenter).padding(horizontal = Sp.s4.dp, vertical = Sp.s2.dp).fillMaxWidth()
                .glassBlur(haze, PillShape).padding(horizontal = Sp.s2.dp, vertical = Sp.s1.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(44.dp).pressable { vm.go(Screen.HOME) }, contentAlignment = Alignment.Center) {
                Icon(Icons.Default.ArrowBack, "Volver", tint = AG.Ink)
            }
            Text("Categorías", style = T.headline, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            Box(Modifier.height(44.dp).pressable { vm.selectAll() }.padding(horizontal = Sp.s3.dp), contentAlignment = Alignment.Center) {
                Text("Todas", style = T.headline.copy(color = AG.Accent))
            }
        }
        Box(
            Modifier.align(Alignment.BottomCenter).padding(Sp.s4.dp).fillMaxWidth().glassBlur(haze, PillShape).padding(Sp.s2.dp)
        ) { PrimaryButton("Guardar categorías") { vm.go(Screen.HOME) } }
    }
}

// ───────────────────────── Reparto de roles ─────────────────────────

private const val SEALED = 0   // nadie ha abierto la carta
private const val REVEALED = 1 // se está viendo el rol
private const val OPENED = 2   // ya se abrió y se ocultó: no se puede volver a abrir

@Composable
private fun RevealScreen(vm: GameViewModel, onMood: (Mood) -> Unit) {
    val round = vm.round ?: return
    val i = vm.revealIndex
    val name = round.players[i]
    val isImpostor = i in round.impostors
    // Cada jugador tiene su propia carta: sellada → abierta (una sola vez) → cerrada.
    var phase by rememberSaveable(i, vm.roundId) { mutableIntStateOf(SEALED) }
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(phase, i) {
        onMood(if (phase != REVEALED) Mood.Neutral else if (isImpostor) Mood.Impostor else Mood.Crew)
    }
    DisposableEffect(Unit) { onDispose { onMood(Mood.Neutral) } }

    Column(
        Modifier.fillMaxSize().padding(Sp.s5.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Sp.s4.dp)
    ) {
        Text("Jugador ${i + 1} de ${round.players.size}", style = T.subheadline.copy(color = AG.InkSecondary))
        Text(name, style = T.display, textAlign = TextAlign.Center)

        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().clip(cardShape(Rd.xxl))) {
            val h = constraints.maxHeight.toFloat()
            val scope = rememberCoroutineScope()
            val lift = remember(i, vm.roundId) { Animatable(0f) } // 0 = cubierta, -h = cubierta fuera

            // Capa inferior: el rol (solo existe mientras se abre o se está viendo)
            if (phase != OPENED && (phase == REVEALED || lift.value < 0f)) {
                RoleCard(round, i, isImpostor)
            }

            // Cubierta: carta sellada / carta ya abierta
            if (phase != REVEALED) {
                val opened = phase == OPENED
                Column(
                    Modifier.fillMaxSize()
                        .graphicsLayer { translationY = lift.value }
                        .glassFlat(
                            cardShape(Rd.xxl), AG.SurfaceStrong,
                            Brush.verticalGradient(listOf(if (opened) AG.Danger.copy(alpha = .7f) else AG.GlassHighlight, AG.GlassEdge))
                        )
                        .then(
                            if (opened) Modifier else Modifier.pointerInput(i, vm.roundId) {
                                detectVerticalDragGestures(
                                    onDragEnd = {
                                        scope.launch {
                                            if (-lift.value > h * .55f) {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                lift.animateTo(-h, tween(220))
                                                phase = REVEALED
                                            } else lift.animateTo(0f, spring())
                                        }
                                    },
                                    onDragCancel = { scope.launch { lift.animateTo(0f, spring()) } },
                                    onVerticalDrag = { change, dy ->
                                        change.consume()
                                        scope.launch { lift.snapTo((lift.value + dy).coerceIn(-h, 0f)) }
                                    }
                                )
                            }
                        )
                        .padding(Sp.s6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
                ) {
                    if (opened) {
                        Icon(Icons.Default.Check, null, tint = AG.Danger, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.height(Sp.s3.dp))
                        Text("Carta abierta", style = T.title2, textAlign = TextAlign.Center)
                        Text(
                            "Si la has abierto tú, pasa el móvil. Si no, alguien la ha mirado antes: reparte de nuevo.",
                            style = T.subheadline.copy(color = AG.InkSecondary), textAlign = TextAlign.Center
                        )
                    } else {
                        Icon(Icons.Default.Lock, null, tint = AG.Accent, modifier = Modifier.size(36.dp))
                        Spacer(Modifier.height(Sp.s3.dp))
                        Text("Carta sellada", style = T.title2, textAlign = TextAlign.Center)
                        Text("Nadie la ha abierto todavía.", style = T.subheadline.copy(color = AG.InkSecondary), textAlign = TextAlign.Center)
                        Spacer(Modifier.height(Sp.s7.dp))
                        Icon(Icons.Default.KeyboardArrowUp, null, tint = AG.InkSecondary, modifier = Modifier.size(32.dp))
                        Text("Desliza hacia arriba para ver tu rol", style = T.headline, textAlign = TextAlign.Center)
                        Text("Que nadie más mire la pantalla.", style = T.footnote.copy(color = AG.InkSecondary), textAlign = TextAlign.Center)
                    }
                }
            }
        }

        when (phase) {
            REVEALED -> PrimaryButton("Ocultar rol") { phase = OPENED }
            OPENED -> {
                val last = i + 1 >= round.players.size
                PrimaryButton(if (last) "Empezar el debate" else "Siguiente jugador") { vm.nextReveal() }
                Text(
                    "Repartir de nuevo", style = T.subheadline.copy(color = AG.Danger),
                    modifier = Modifier.pressable { vm.start() }.padding(Sp.s2.dp)
                )
            }
            else -> Spacer(Modifier.height(56.dp)) // el botón de pasar no existe hasta haber visto el rol
        }
    }
}

@Composable
private fun RoleCard(round: com.impostor.app.game.Round, i: Int, isImpostor: Boolean) {
    val tint = if (isImpostor) AG.ImpostorGlass else AG.CrewGlass
    val edge = if (isImpostor) AG.ImpostorGlow.copy(alpha = .7f) else AG.CrewGlow.copy(alpha = .8f)
    Column(
        Modifier.fillMaxSize().glassFlat(cardShape(Rd.xxl), tint, Brush.verticalGradient(listOf(edge, AG.GlassEdge))).padding(Sp.s6.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        if (isImpostor) {
            Text("Eres el", style = T.headline.copy(color = AG.InkSecondary))
            Text("IMPOSTOR", style = T.display.copy(color = AG.Danger, fontSize = 40.sp))
            Spacer(Modifier.height(Sp.s5.dp))
            when (round.hintMode) {
                HintMode.HINT -> {
                    Text("Tu pista", style = T.subheadline.copy(color = AG.InkSecondary))
                    Text(round.hint ?: "", style = T.title1, textAlign = TextAlign.Center)
                }
                HintMode.CATEGORY -> {
                    Text("Categoría", style = T.subheadline.copy(color = AG.InkSecondary))
                    Text(round.category.name, style = T.title1, textAlign = TextAlign.Center)
                }
                HintMode.NONE -> Text("No tienes ninguna pista. Disimula.", style = T.callout.copy(color = AG.InkSecondary), textAlign = TextAlign.Center)
            }
        } else {
            Text("La palabra es", style = T.headline.copy(color = AG.InkSecondary))
            Text(round.word.text, style = T.display.copy(color = AG.Accent, fontSize = 42.sp, lineHeight = 48.sp), textAlign = TextAlign.Center)
            Spacer(Modifier.height(Sp.s3.dp))
            Text(round.category.name, style = T.subheadline.copy(color = AG.InkSecondary))
        }
    }
}

// ───────────────────────── Debate ─────────────────────────

@Composable
private fun DiscussScreen(vm: GameViewModel) {
    val round = vm.round ?: return
    val total = vm.settings.timerMinutes * 60
    var left by remember { mutableIntStateOf(total) }
    var running by remember { mutableStateOf(true) }
    LaunchedEffect(running) { while (running && total > 0 && left > 0) { delay(1000); left-- } }

    Column(
        Modifier.fillMaxSize().padding(Sp.s5.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Sp.s4.dp, Alignment.CenterVertically)
    ) {
        Column(
            Modifier.fillMaxWidth().glassFlat(cardShape(Rd.xxl), AG.SurfaceStrong).padding(Sp.s7.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Sp.s2.dp)
        ) {
            Text("Empieza", style = T.headline.copy(color = AG.InkSecondary))
            Text(round.players[round.starter], style = T.display.copy(color = AG.Accent), textAlign = TextAlign.Center)
            Text("Por turnos, di una palabra relacionada. Después votad quién es el impostor.", style = T.subheadline.copy(color = AG.InkSecondary), textAlign = TextAlign.Center)
            if (total > 0) {
                Spacer(Modifier.height(Sp.s4.dp))
                Text(
                    "%d:%02d".format(left / 60, left % 60),
                    style = T.display.copy(fontSize = 64.sp, lineHeight = 72.sp, color = if (left <= 10) AG.Danger else AG.Ink)
                )
                if (left == 0) Text("Se acabó el tiempo. A votar.", style = T.headline.copy(color = AG.Danger))
            }
        }
        if (total > 0) Row(horizontalArrangement = Arrangement.spacedBy(Sp.s3.dp)) {
            GlassButton(if (running) "Pausar" else "Seguir") { running = !running }
            GlassButton("+30 s") { left += 30 }
        }
        Spacer(Modifier.height(Sp.s2.dp))
        PrimaryButton("Revelar impostor", color = AG.ImpostorButton, onColor = Color.White) { vm.go(Screen.RESULT) }
    }
}

// ───────────────────────── Resultado ─────────────────────────

@Composable
private fun ResultScreen(vm: GameViewModel) {
    val round = vm.round ?: return
    val impostors = round.impostors.sorted().map { round.players[it] }
    Column(
        Modifier.fillMaxSize().padding(Sp.s5.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Sp.s4.dp, Alignment.CenterVertically)
    ) {
        Column(
            Modifier.fillMaxWidth().glassFlat(cardShape(Rd.xxl), AG.ImpostorGlass, Brush.verticalGradient(listOf(AG.ImpostorGlow.copy(alpha = .7f), AG.GlassEdge)))
                .padding(Sp.s7.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Sp.s2.dp)
        ) {
            Text(if (impostors.size == 1) "El impostor era" else "Los impostores eran", style = T.headline.copy(color = AG.InkSecondary))
            Text(impostors.joinToString(" y "), style = T.display.copy(color = AG.Danger), textAlign = TextAlign.Center)
        }
        GlassCard("La palabra") {
            Text(round.word.text, style = T.title1.copy(color = AG.Accent))
            Text(round.category.name, style = T.subheadline.copy(color = AG.InkSecondary))
            if (round.hint != null) Text("Pista del impostor: ${round.hint}", style = T.subheadline.copy(color = AG.InkSecondary))
        }
        Spacer(Modifier.height(Sp.s2.dp))
        PrimaryButton("Otra ronda") { vm.start() }
        GlassButton("Menú principal", Modifier.fillMaxWidth()) { vm.go(Screen.HOME) }
    }
}
