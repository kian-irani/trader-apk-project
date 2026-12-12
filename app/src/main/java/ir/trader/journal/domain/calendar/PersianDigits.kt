package ir.trader.journal.domain.calendar

/** Locale-neutral digit conversion for Persian and Arabic-Indic numeric input/output. */
object PersianDigits {
    fun toAscii(value: String): String = buildString(value.length) {
        value.forEach { character ->
            append(
                when (character) {
                    in '\u06F0'..'\u06F9' -> ('0'.code + character.code - '\u06F0'.code).toChar()
                    in '\u0660'..'\u0669' -> ('0'.code + character.code - '\u0660'.code).toChar()
                    else -> character
                },
            )
        }
    }

    fun toPersian(value: String): String = buildString(value.length) {
        value.forEach { character ->
            append(if (character in '0'..'9') ('\u06F0'.code + character.code - '0'.code).toChar() else character)
        }
    }
}
