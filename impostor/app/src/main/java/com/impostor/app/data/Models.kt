package com.impostor.app.data

/** Una palabra con su banco de pistas. Cada partida usa UNA pista distinta de las ya usadas. */
data class Word(val key: String, val text: String, val hints: List<String>)

data class Category(val id: String, val emoji: String, val name: String, val words: List<Word>)

enum class HintMode(val label: String) {
    NONE("Sin pista"),
    CATEGORY("Ve la categoría"),
    HINT("Ve una pista")
}

data class Settings(
    val impostors: Int = 1,
    val hintMode: HintMode = HintMode.HINT,
    val timerMinutes: Int = 5, // 0 = sin temporizador
    val enabledCategories: Set<String> = emptySet() // vacío = todas
)
