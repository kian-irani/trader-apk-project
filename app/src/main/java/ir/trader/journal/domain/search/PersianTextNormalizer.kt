package ir.trader.journal.domain.search

import java.util.Locale

/** Offline search normalization for Arabic/Persian letters, digits, joiners and diacritics. */
object PersianTextNormalizer {
    private val replacements = mapOf(
        'ي' to 'ی',
        'ى' to 'ی',
        'ك' to 'ک',
        'ۀ' to 'ه',
        'ة' to 'ه',
        'أ' to 'ا',
        'إ' to 'ا',
        'ٱ' to 'ا',
    )
    private val removed = setOf('\u200C', '\u200D', '\u0640', '\u200E', '\u200F', '\uFEFF')
    private val whitespace = Regex("\\s+")

    fun normalize(input: String): String {
        val normalized = buildString(input.length) {
            input.forEach { ch ->
                when {
                    ch in removed || ch in '\u064B'..'\u065F' || ch == '\u0670' -> Unit
                    ch in '٠'..'٩' -> append(('0'.code + ch.digitToInt()).toChar())
                    ch in '۰'..'۹' -> append(('0'.code + ch.digitToInt()).toChar())
                    else -> append(replacements[ch] ?: ch)
                }
            }
        }
        return normalized.lowercase(Locale.ROOT).trim().replace(whitespace, " ")
    }

    /** True when every normalized query token occurs in the combined searchable fields. */
    fun matches(query: String, vararg haystacks: String?): Boolean {
        val tokens = normalize(query).split(' ').filter(String::isNotEmpty)
        if (tokens.isEmpty()) return true
        val searchableText = haystacks.filterNotNull().joinToString(" ") { normalize(it) }
        return tokens.all { token -> token in searchableText }
    }
}
