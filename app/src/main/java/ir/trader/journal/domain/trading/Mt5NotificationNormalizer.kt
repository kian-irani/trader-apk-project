package ir.trader.journal.domain.trading

import java.text.Normalizer
import java.util.Locale

/**
 * Canonicalizes a single notification in memory before parsing.
 *
 * It deliberately preserves broker symbol prefixes/suffixes and rejects ambiguous grouping or
 * numeric punctuation. The original notification is never returned or attached to the event.
 */
internal object Mt5NotificationNormalizer {
    private val accountHeader = Regex("""'[\p{Nd}]+'\s*:""")
    private val groupedNotificationLine = Regex(
        """(?i)^(?:(?:'[\p{Nd}]+'\s*:\s*)?(?:order|deal)\s*#\s*[\p{Nd}]+.*|(?:'[\p{Nd}]+'\s*:\s*)?position(?:\s+#\s*[\p{Nd}]+)?\s+(?:buy|sell)\s+.*)$""",
    )
    private val whitespace = Regex("""[\p{Z}\s]+""")

    fun normalize(raw: String): String? {
        if (raw.isBlank()) return null
        val unicodeNormalized = Normalizer.normalize(raw, Normalizer.Form.NFKC)
            .replace("\r\n", "\n")
            .replace('\r', '\n')

        val lines = unicodeNormalized.split('\n')
        if (lines.drop(1).any { groupedNotificationLine.matches(it.trim()) }) return null
        if (accountHeader.findAll(unicodeNormalized).count() > 1) return null

        val canonical = buildString {
            var offset = 0
            while (offset < unicodeNormalized.length) {
                val codePoint = unicodeNormalized.codePointAt(offset)
                offset += Character.charCount(codePoint)
                val type = Character.getType(codePoint)
                when {
                    type == Character.FORMAT.toInt() -> Unit
                    codePoint == 0x066B -> append('.')
                    type == Character.DECIMAL_DIGIT_NUMBER.toInt() -> {
                        val digit = Character.digit(codePoint, 10)
                        if (digit < 0) return null
                        append(('0'.code + digit).toChar())
                    }
                    else -> appendCodePoint(codePoint)
                }
            }
        }

        return whitespace.replace(canonical, " ")
            .replace(Regex("""#\s+"""), "#")
            .trim()
            .uppercase(Locale.ROOT)
            .takeIf(String::isNotEmpty)
    }
}
