package com.impostor.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.impostor.app.data.HintMode
import com.impostor.app.game.GameViewModel
import com.impostor.app.game.Screen
import kotlinx.coroutines.delay

@Composable
fun AppRoot(vm: GameViewModel) {
    BackHandler(enabled = vm.screen != Screen.HOME) {
        vm.go(if (vm.screen == Screen.CATEGORIES) Screen.HOME else Screen.HOME)
    }
    Box(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1A1033), Bg)))
            .systemBarsPadding().imePadding()
    ) {
        when (vm.screen) {
            Screen.HOME -> HomeScreen(vm)
            Screen.CATEGORIES -> CategoriesScreen(vm)
            Screen.REVEAL -> RevealScreen(vm)
            Screen.DISCUSS -> DiscussScreen(vm)
            Screen.RESULT -> ResultScreen(vm)
        }
    }
}

// ───────────────────────── Componentes ─────────────────────────

@Composable
private fun Card(title: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Surface1).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDim)
        content()
    }
}

@Composable
private fun BigButton(text: String, enabled: Boolean = true, color: Color = Accent, onClick: () -> Unit) {
    Button(
        onClick, enabled = enabled, modifier = Modifier.fillMaxWidth().height(60.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, disabledContainerColor = Surface2)
    ) { Text(text, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold) }
}

@Composable
private fun Stepper(value: String, onMinus: () -> Unit, onPlus: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        FilledTonalIconButton(onMinus) { Text("−", fontSize = 22.sp) }
        Text(value, Modifier.widthIn(min = 40.dp), textAlign = TextAlign.Center, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        FilledTonalIconButton(onPlus) { Icon(Icons.Default.Add, null) }
    }
}

// ───────────────────────── Inicio ─────────────────────────

@Composable
private fun HomeScreen(vm: GameViewModel) {
    val s = vm.settings
    Column(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.weight(1f), contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🕵️", fontSize = 56.sp)
                    Text("EL IMPOSTOR", fontSize = 34.sp, fontWeight = FontWeight.Black, color = Accent)
                    Text("Sin anuncios · Sin internet · Sin categorías bloqueadas", color = TextDim, fontSize = 12.sp)
                }
            }
            item {
                Card("Jugadores (${vm.players.size})") {
                    vm.players.forEachIndexed { i, name ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = name, onValueChange = { vm.renamePlayer(i, it) },
                                modifier = Modifier.weight(1f), singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                leadingIcon = { Text("${i + 1}", color = TextDim, fontWeight = FontWeight.Bold) }
                            )
                            IconButton({ vm.removePlayer(i) }, enabled = vm.players.size > 3) {
                                Icon(Icons.Default.Close, "Quitar", tint = if (vm.players.size > 3) TextDim else Surface2)
                            }
                        }
                    }
                    OutlinedButton(
                        { vm.addPlayer() }, Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
                        enabled = vm.players.size < 20
                    ) { Icon(Icons.Default.Add, null); Spacer(Modifier.width(6.dp)); Text("Añadir jugador") }
                    if (vm.players.size < 3) Text("Mínimo 3 jugadores", color = Accent, fontSize = 12.sp)
                }
            }
            item {
                Card("¿Qué ve el impostor?") {
                    HintMode.entries.forEach { m ->
                        val on = s.hintMode == m
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                                .background(if (on) Accent2.copy(alpha = .35f) else Surface2)
                                .border(if (on) 2.dp else 0.dp, if (on) Accent2 else Color.Transparent, RoundedCornerShape(14.dp))
                                .clickable { vm.update { copy(hintMode = m) } }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(m.emoji, fontSize = 26.sp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(m.label, fontWeight = FontWeight.Bold)
                                Text(m.description, color = TextDim, fontSize = 12.sp)
                            }
                            RadioButton(on, { vm.update { copy(hintMode = m) } })
                        }
                    }
                }
            }
            item {
                Card("Ajustes") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Impostores", fontWeight = FontWeight.SemiBold)
                            Text("Máx. ${vm.maxImpostors} con ${vm.players.size} jugadores", color = TextDim, fontSize = 12.sp)
                        }
                        Stepper(
                            "${s.impostors.coerceAtMost(vm.maxImpostors)}",
                            { if (s.impostors > 1) vm.update { copy(impostors = impostors - 1) } },
                            { if (s.impostors < vm.maxImpostors) vm.update { copy(impostors = impostors + 1) } }
                        )
                    }
                    Text("Temporizador de debate", fontWeight = FontWeight.SemiBold)
                    val times = listOf(0, 2, 3, 5, 8, 10)
                    ChipRow(times.map { if (it == 0) "Sin" else "$it min" }, times.indexOf(s.timerMinutes).coerceAtLeast(0)) { i ->
                        vm.update { copy(timerMinutes = times[i]) }
                    }
                }
            }
            item {
                Card("Categorías") {
                    Text(
                        "${vm.effectiveCategories.size} de ${vm.categories.size} activas · ${vm.activeWordCount} palabras",
                        color = Color.White
                    )
                    OutlinedButton({ vm.go(Screen.CATEGORIES) }, Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                        Text("Elegir categorías")
                    }
                }
            }
        }
        Box(Modifier.padding(16.dp)) { BigButton("¡JUGAR!", vm.canPlay) { vm.start() } }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChipRow(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEachIndexed { i, label ->
            FilterChip(
                selected = i == selected, onClick = { onSelect(i) }, label = { Text(label) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Accent2, selectedLabelColor = Color.White
                )
            )
        }
    }
}

// ───────────────────────── Categorías ─────────────────────────

@Composable
private fun CategoriesScreen(vm: GameViewModel) {
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton({ vm.go(Screen.HOME) }) { Icon(Icons.Default.ArrowBack, "Volver") }
            Text("Categorías", fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            TextButton({ vm.selectAll() }) { Text("Todas") }
        }
        LazyVerticalGrid(
            GridCells.Fixed(2), Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            items(vm.categories, key = { it.id }) { c ->
                val on = c.id in vm.effectiveCategories
                Column(
                    Modifier.clip(RoundedCornerShape(18.dp))
                        .background(if (on) Accent2.copy(alpha = .35f) else Surface1)
                        .clickable { vm.toggleCategory(c.id) }
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(c.emoji, fontSize = 34.sp)
                    Text(c.name, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 1)
                    Text("${c.words.size} palabras", color = TextDim, fontSize = 12.sp)
                }
            }
        }
        Box(Modifier.padding(vertical = 12.dp)) { BigButton("Listo", color = Accent2) { vm.go(Screen.HOME) } }
    }
}

// ───────────────────────── Reparto de roles ─────────────────────────

@Composable
private fun RevealScreen(vm: GameViewModel) {
    val round = vm.round ?: return
    val i = vm.revealIndex
    val name = round.players[i]
    val isImpostor = i in round.impostors
    var holding by remember(i) { mutableStateOf(false) }
    var seen by remember(i) { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Jugador ${i + 1} de ${round.players.size}", color = TextDim)
        Text(name, fontSize = 36.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
        Text(
            if (holding) "Suelta para ocultar" else "Solo tú debes mirar. Mantén pulsada la tarjeta.",
            color = TextDim, textAlign = TextAlign.Center
        )
        Box(
            Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(28.dp))
                .background(
                    when {
                        !holding -> Surface2
                        isImpostor -> Color(0xFF5A1426)
                        else -> Color(0xFF123F34)
                    }
                )
                .pointerInput(i) {
                    detectTapGestures(onPress = {
                        holding = true; seen = true
                        tryAwaitRelease()
                        holding = false
                    })
                },
            contentAlignment = Alignment.Center
        ) {
            if (!holding) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("👆", fontSize = 64.sp)
                    Text("Mantén pulsado para ver tu rol", fontSize = 18.sp, color = TextDim)
                }
            } else if (isImpostor) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(20.dp)) {
                    Text("🕵️", fontSize = 64.sp)
                    Text("ERES EL IMPOSTOR", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Accent, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(14.dp))
                    when (round.hintMode) {
                        HintMode.HINT -> {
                            Text("Tu pista", color = TextDim)
                            Text(round.hint ?: "", fontSize = 32.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        }
                        HintMode.CATEGORY -> {
                            Text("Categoría", color = TextDim)
                            Text("${round.category.emoji} ${round.category.name}", fontSize = 28.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        }
                        HintMode.NONE -> Text("No tienes ninguna pista. ¡Disimula!", color = TextDim, textAlign = TextAlign.Center)
                    }
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(20.dp)) {
                    Text("La palabra es", color = TextDim)
                    Text(round.word.text, fontSize = 40.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center, color = Good)
                    Spacer(Modifier.height(10.dp))
                    Text("${round.category.emoji} ${round.category.name}", color = TextDim)
                }
            }
        }
        val last = i + 1 >= round.players.size
        BigButton(if (last) "¡Empezar a jugar!" else "Entendido, siguiente", enabled = seen && !holding, color = Accent2) {
            vm.nextReveal()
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
    LaunchedEffect(running) {
        while (running && total > 0 && left > 0) { delay(1000); left-- }
    }
    Column(
        Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically)
    ) {
        Text("Empieza", color = TextDim, fontSize = 18.sp)
        Text(round.players[round.starter], fontSize = 40.sp, fontWeight = FontWeight.Black, color = Accent2, textAlign = TextAlign.Center)
        Text("Por turnos, di una palabra relacionada. Después votad quién es el impostor.", color = TextDim, textAlign = TextAlign.Center)
        if (total > 0) {
            Text(
                "%d:%02d".format(left / 60, left % 60), fontSize = 72.sp, fontWeight = FontWeight.Black,
                color = if (left <= 10) Accent else Color.White
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton({ running = !running }) { Text(if (running) "Pausar" else "Seguir") }
                OutlinedButton({ left += 30 }) { Text("+30 s") }
            }
            if (left == 0) Text("¡Se acabó el tiempo! A votar.", color = Accent, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(10.dp))
        BigButton("Revelar impostor") { vm.go(Screen.RESULT) }
    }
}

// ───────────────────────── Resultado ─────────────────────────

@Composable
private fun ResultScreen(vm: GameViewModel) {
    val round = vm.round ?: return
    val impostors = round.impostors.sorted().map { round.players[it] }
    Column(
        Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
    ) {
        Text(if (impostors.size == 1) "El impostor era…" else "Los impostores eran…", color = TextDim, fontSize = 18.sp)
        Text("🕵️ " + impostors.joinToString(" y "), fontSize = 34.sp, fontWeight = FontWeight.Black, color = Accent, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Card("La palabra") {
            Text(round.word.text, fontSize = 34.sp, fontWeight = FontWeight.Black, color = Good)
            Text("${round.category.emoji} ${round.category.name}", color = TextDim)
            if (round.hint != null) Text("Pista del impostor: ${round.hint}", color = TextDim)
        }
        Spacer(Modifier.height(8.dp))
        BigButton("Otra ronda") { vm.start() }
        OutlinedButton({ vm.go(Screen.HOME) }, Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp)) {
            Text("Menú principal")
        }
    }
}
