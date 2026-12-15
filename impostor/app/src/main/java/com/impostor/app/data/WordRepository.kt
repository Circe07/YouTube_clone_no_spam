package com.impostor.app.data

import android.content.Context

/**
 * Carga las categorías desde los .txt de assets/words
 * Formato:  "## id|emoji|Nombre"  y luego líneas  "palabra|pista1;pista2;pista3..."
 */
object WordRepository {
    @Volatile private var cache: List<Category>? = null

    fun categories(context: Context): List<Category> = cache ?: synchronized(this) {
        cache ?: load(context).also { cache = it }
    }

    private fun load(context: Context): List<Category> {
        val result = mutableListOf<Category>()
        val files = context.assets.list("words")?.sorted().orEmpty()
        for (file in files) {
            var id = ""; var emoji = ""; var name = ""
            var words = mutableListOf<Word>()
            fun flush() {
                if (id.isNotEmpty() && words.isNotEmpty()) result += Category(id, emoji, name, words)
                words = mutableListOf()
            }
            context.assets.open("words/$file").bufferedReader().useLines { lines ->
                for (raw in lines) {
                    val line = raw.trim()
                    if (line.isEmpty() || line.startsWith("//")) continue
                    if (line.startsWith("##")) {
                        flush()
                        val p = line.removePrefix("##").trim().split("|")
                        id = p[0].trim(); emoji = p[1].trim(); name = p[2].trim()
                    } else {
                        val p = line.split("|")
                        if (p.size < 2) continue
                        val text = p[0].trim()
                        val hints = p[1].split(";").map { it.trim() }.filter { it.isNotEmpty() }
                        if (hints.isNotEmpty()) words += Word("$id/$text", text, hints)
                    }
                }
            }
            flush()
        }
        return result
    }
}
