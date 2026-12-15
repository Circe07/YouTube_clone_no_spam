package com.impostor.app.game

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import com.impostor.app.data.*

enum class Screen { HOME, CATEGORIES, REVEAL, DISCUSS, RESULT }

class GameViewModel(app: Application) : AndroidViewModel(app) {
    private val storage = Storage(app)
    private val factory = RoundFactory(storage)

    val categories: List<Category> = WordRepository.categories(app)

    var players by mutableStateOf(storage.players); private set
    var settings by mutableStateOf(storage.settings); private set
    var screen by mutableStateOf(Screen.HOME); private set
    var round by mutableStateOf<Round?>(null); private set
    var revealIndex by mutableIntStateOf(0); private set
    /** Cambia en cada reparto: así las cartas vuelven a estar selladas. */
    var roundId by mutableIntStateOf(0); private set

    val allIds get() = categories.map { it.id }.toSet()
    val effectiveCategories get() = settings.enabledCategories.ifEmpty { allIds }
    val activeWordCount get() = categories.filter { it.id in effectiveCategories }.sumOf { it.words.size }
    val maxImpostors get() = RoundFactory.maxImpostors(players.size)
    val canPlay get() = players.size >= 3 && players.all { it.isNotBlank() } && effectiveCategories.isNotEmpty()

    fun replacePlayers(list: List<String>) {
        players = list; storage.players = list
        if (settings.impostors > maxImpostors) update { copy(impostors = maxImpostors) }
    }
    fun addPlayer() { if (players.size < 20) replacePlayers(players + "Jugador ${players.size + 1}") }
    fun removePlayer(i: Int) { if (players.size > 3) replacePlayers(players.filterIndexed { idx, _ -> idx != i }) }
    fun renamePlayer(i: Int, name: String) = replacePlayers(players.mapIndexed { idx, n -> if (idx == i) name.take(16) else n })

    fun update(block: Settings.() -> Settings) { settings = settings.block(); storage.settings = settings }

    fun toggleCategory(id: String) {
        val cur = effectiveCategories
        val next = if (id in cur) cur - id else cur + id
        if (next.isNotEmpty()) update { copy(enabledCategories = if (next == allIds) emptySet() else next) }
    }
    fun selectAll() = update { copy(enabledCategories = emptySet()) }

    fun go(s: Screen) { screen = s }

    fun start() {
        val cleaned = players.mapIndexed { i, n -> n.trim().ifEmpty { "Jugador ${i + 1}" } }
        replacePlayers(cleaned)
        round = factory.create(categories, cleaned, settings)
        revealIndex = 0
        roundId++
        screen = Screen.REVEAL
    }

    fun nextReveal() {
        if (revealIndex + 1 >= (round?.players?.size ?: 0)) screen = Screen.DISCUSS else revealIndex++
    }
}
