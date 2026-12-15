package com.impostor.app.data

import android.content.Context
import androidx.core.content.edit

/** Todo se guarda localmente en el móvil (SharedPreferences). Nada sale del dispositivo. */
class Storage(context: Context) {
    private val p = context.getSharedPreferences("impostor", Context.MODE_PRIVATE)

    var players: List<String>
        get() = p.getString("players", null)?.split("\n")?.filter { it.isNotBlank() }
            ?: listOf("Jugador 1", "Jugador 2", "Jugador 3")
        set(v) = p.edit { putString("players", v.joinToString("\n")) }

    var settings: Settings
        get() = Settings(
            impostors = p.getInt("impostors", 1),
            hintMode = runCatching { HintMode.valueOf(p.getString("hintMode", "HINT")!!) }.getOrDefault(HintMode.HINT),
            timerMinutes = p.getInt("timer", 5),
            enabledCategories = p.getStringSet("cats", emptySet()) ?: emptySet()
        )
        set(s) = p.edit {
            putInt("impostors", s.impostors)
            putString("hintMode", s.hintMode.name)
            putInt("timer", s.timerMinutes)
            putStringSet("cats", s.enabledCategories)
        }

    /** Pistas ya usadas por palabra: "categoria/palabra" -> índices usados. */
    var usedHints: Map<String, Set<Int>>
        get() = p.getStringSet("usedHints", emptySet()).orEmpty().mapNotNull {
            val i = it.lastIndexOf('#'); if (i < 0) null else it.substring(0, i) to it.substring(i + 1).toIntOrNull()
        }.groupBy({ it.first }, { it.second }).mapValues { e -> e.value.filterNotNull().toSet() }
        set(v) = p.edit {
            putStringSet("usedHints", v.flatMap { (k, s) -> s.map { "$k#$it" } }.toSet())
        }

    /** Última pista mostrada por palabra ("categoria/palabra#indice"), para no repetirla al reiniciar el ciclo. */
    var lastHints: Map<String, Int>
        get() = p.getStringSet("lastHints", emptySet()).orEmpty().mapNotNull {
            val i = it.lastIndexOf('#'); val n = it.substring(i + 1).toIntOrNull()
            if (i < 0 || n == null) null else it.substring(0, i) to n
        }.toMap()
        set(v) = p.edit { putStringSet("lastHints", v.map { (k, n) -> "$k#$n" }.toSet()) }

    /** Quién ha sido impostor últimamente (nombres, el más reciente al final) para repartir el rol con justicia. */
    var impostorHistory: List<String>
        get() = p.getString("impHistory", "")!!.split("\n").filter { it.isNotEmpty() }
        set(v) = p.edit { putString("impHistory", v.joinToString("\n")) }

    /** Últimas palabras jugadas (más reciente al final) para no repetirlas pronto. */
    var recentWords: List<String>
        get() = p.getString("recent", "")!!.split("\n").filter { it.isNotEmpty() }
        set(v) = p.edit { putString("recent", v.joinToString("\n")) }
}
