package com.impostor.app.game

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import com.impostor.app.data.*

enum class Screen { HOME, CATEGORIES, REVEAL, DISCUSS, VOTE, GUESS, ELIMINATED, RESULT }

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

    // ── Estado de la partida en curso ──
    var alive by mutableStateOf<Set<Int>>(emptySet()); private set
    var starter by mutableIntStateOf(0); private set
    var votedOut by mutableIntStateOf(-1); private set
    var discussRound by mutableIntStateOf(0); private set
    var crewWon by mutableStateOf(true); private set
    var endReason by mutableStateOf(""); private set
    val votedWasImpostor get() = round?.impostors?.contains(votedOut) == true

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
        val r = round ?: return
        if (revealIndex + 1 >= r.players.size) {
            alive = r.players.indices.toSet(); starter = r.starter; discussRound = 0; votedOut = -1
            screen = Screen.DISCUSS
        } else revealIndex++
    }

    /** Se vota a un jugador. Si era impostor tiene una última oportunidad: adivinar la palabra. */
    fun vote(i: Int) {
        votedOut = i
        if (votedWasImpostor) screen = Screen.GUESS else { alive = alive - i; afterElimination() }
    }

    /** Resultado del intento del impostor expulsado. */
    fun guess(correct: Boolean) {
        if (correct) { finish(false, "El impostor ha adivinado la palabra."); return }
        alive = alive - votedOut
        afterElimination()
    }

    private fun afterElimination() {
        val r = round ?: return
        val imps = alive.count { it in r.impostors }
        val crew = alive.size - imps
        when {
            imps == 0 -> finish(true, if (r.impostors.size == 1) "Habéis descubierto al impostor." else "Habéis descubierto a todos los impostores.")
            crew <= imps -> finish(false, "Solo quedan impostores y un jugador: el impostor gana.")
            else -> screen = Screen.ELIMINATED
        }
    }

    fun continueDebate() {
        starter = (alive.filter { it !in (round?.impostors ?: emptySet()) }.ifEmpty { alive }).random(); discussRound++; votedOut = -1; screen = Screen.DISCUSS
    }

    private fun finish(crewWins: Boolean, reason: String) { crewWon = crewWins; endReason = reason; screen = Screen.RESULT }
}
