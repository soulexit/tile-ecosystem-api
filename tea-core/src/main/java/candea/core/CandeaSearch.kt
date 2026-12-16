package candea.core

// Synced from Candea (candea-core/src/main/java/candea/core/CandeaSearch.kt) by tools/sync_from_candea.py. Change it in Candea, not here.

import java.text.Normalizer
import java.util.Locale

/**
 * Finding things as people type: case, accents and Turkish dotless ı don't matter. Matches where a
 * name (or a word in it) starts with what's typed come first, then names that contain it.
 */
object CandeaSearch {
    private val marks = Regex("\\p{M}+")

    /** [text] folded for matching: "Müzik" and "MUZIK" both become "muzik". */
    fun key(text: String): String =
        Normalizer.normalize(text.lowercase(Locale.ROOT).replace('ı', 'i'), Normalizer.Form.NFD).replace(marks, "")

    /**
     * The [items] matching [query], or null with nothing typed. [texts] are what's matched (a name,
     * an artist…); [numbers] match by their digits once three or more digits are typed, wherever
     * they are, so "532 12" finds "+90 532 123 45 67".
     */
    fun <T> find(items: List<T>, query: String, numbers: (T) -> List<String> = { emptyList() }, texts: (T) -> List<String>): List<T>? {
        val q = key(query.trim())
        if (q.isEmpty()) return null
        val digits = q.filter { it.isDigit() }.takeIf { it.length >= 3 && it.length * 2 >= q.count { c -> !c.isWhitespace() } }
        val keyed = items.map { item -> item to texts(item).map(::key) }
        val starts = keyed.filter { (_, keys) -> keys.any { k -> k.startsWith(q) || k.split(' ', '-', '.', ',').any { it.startsWith(q) } } }.map { it.first }
        val startSet = starts.toHashSet()
        val contains = keyed.filter { (item, keys) -> item !in startSet && keys.any { q in it } }.map { it.first }
        val found = starts + contains
        if (digits == null) return found
        val foundSet = found.toHashSet()
        return found + items.filter { item -> item !in foundSet && numbers(item).any { digits in it.filter(Char::isDigit) } }
    }
}
