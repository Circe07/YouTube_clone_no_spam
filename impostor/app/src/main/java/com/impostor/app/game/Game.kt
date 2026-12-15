package com.impostor.app.game

import com.impostor.app.data.*
import kotlin.random.Random

data class Round(
    val category: Category,
    val word: Word,
    val hint: String?,          // pista que ve el impostor (si el modo es HINT)
    val players: List<String>,  // en orden de reparto
    val impostors: Set<Int>,    // índices en players
    val starter: Int,
    val hintMode: HintMode
)

/**
 * Elige palabra y pista intentando que NUNCA se repita lo que tus amigos ya vieron:
 *  - Palabras: evita las últimas [RECENT_LIMIT] jugadas; si se agotan, reinicia solo las de las categorías activas.
 *  - Pistas: cada palabra tiene un banco; se usa una pista que no haya salido aún para esa palabra.
 *    Cuando se agotan todas, se reinicia el ciclo pero sin repetir la última usada.
 */
class RoundFactory(private val storage: Storage, private val random: Random = Random.Default) {

    fun create(all: List<Category>, players: List<String>, settings: Settings): Round {
        val active = all.filter { settings.enabledCategories.isEmpty() || it.id in settings.enabledCategories }
            .ifEmpty { all }
        val pool = active.flatMap { c -> c.words.map { c to it } }

        var recent = storage.recentWords
        var candidates = pool.filter { it.second.key !in recent }
        if (candidates.isEmpty()) {
            val keys = pool.map { it.second.key }.toSet()
            recent = recent.filter { it !in keys }
            candidates = pool
        }
        // Aleatoriedad real: primero se sortea la categoría (todas pesan igual) y luego la palabra,
        // así las categorías pequeñas no quedan eclipsadas por las grandes.
        val byCategory = candidates.groupBy({ it.first }, { it.second })
        val category = byCategory.keys.random(random)
        val word = byCategory.getValue(category).random(random)
        storage.recentWords = (recent + word.key).takeLast(RECENT_LIMIT)

        val hint = if (settings.hintMode == HintMode.HINT) pickHint(word) else null

        val n = players.size
        val k = settings.impostors.coerceIn(1, maxImpostors(n))
        val impostors = (0 until n).shuffled(random).take(k).toSet()
        // Empieza siempre un jugador inocente: al impostor le resulta muy difícil hablar el primero.
        val starter = (0 until n).filter { it !in impostors }.random(random)
        return Round(category, word, hint, players, impostors, starter, settings.hintMode)
    }

    private fun pickHint(word: Word): String {
        val used = storage.usedHints.toMutableMap()
        var usedForWord = used[word.key].orEmpty()
        val all = word.hints.indices.toSet()
        var free = all - usedForWord
        if (free.isEmpty()) {
            val last = storage.lastHints[word.key]
            usedForWord = emptySet()
            free = if (last != null && all.size > 1) all - last else all
        }
        val idx = free.random(random)
        used[word.key] = usedForWord + idx
        storage.usedHints = used
        storage.lastHints = storage.lastHints + (word.key to idx)
        return word.hints[idx]
    }

    companion object {
        const val RECENT_LIMIT = 250
        fun maxImpostors(players: Int) = ((players - 1) / 2).coerceAtLeast(1)
    }
}
