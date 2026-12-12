package ir.trader.journal.domain.presentation

import ir.trader.journal.domain.model.TradeMistakeTag
import ir.trader.journal.domain.model.TradeRecord
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToLong

/** Direction of a result for color/semantics; UNKNOWN means the value is missing and must not look like zero. */
enum class PnlTone { PROFIT, LOSS, FLAT, UNKNOWN }

/** Pure presentation rules shared by the v2 components; no Android or UI imports so they run in the Fast Gate. */
object TraderPresentation {
    fun pnlTone(value: Double?, epsilon: Double = 1e-9): PnlTone = when {
        value == null || !value.isFinite() -> PnlTone.UNKNOWN
        value > epsilon -> PnlTone.PROFIT
        value < -epsilon -> PnlTone.LOSS
        else -> PnlTone.FLAT
    }

    fun clampPercent(value: Int): Int = value.coerceIn(0, 100)

    /** Maps finite values to 0..1 for a sparkline. Fewer than two finite values returns an empty list (no fake chart). */
    fun normalizeSeries(values: List<Double>): List<Float> {
        val finite = values.filter { it.isFinite() }
        if (finite.size < 2) return emptyList()
        val low = finite.min()
        val range = finite.max() - low
        if (range <= 0.0) return finite.map { 0.5f }
        return finite.map { ((it - low) / range).toFloat() }
    }

    /** Stable LTR text such as +1.25R or -0.50; unknown values render as an em dash, never as zero. */
    fun formatSigned(value: Double?, fractionDigits: Int = 2, suffix: String = ""): String {
        if (value == null || !value.isFinite()) return "—"
        val digits = fractionDigits.coerceIn(0, 6)
        val rounded = BigDecimal(value).setScale(digits, RoundingMode.HALF_UP)
        val sign = when {
            rounded.signum() > 0 -> "+"
            rounded.signum() < 0 -> "-"
            else -> ""
        }
        return sign + rounded.abs().toPlainString() + suffix
    }

    /** One tap on a stepper; avoids floating-point drift (0.1 + 0.2) and clamps to the allowed range. */
    fun step(
        current: Double,
        stepSize: Double,
        direction: Int,
        min: Double,
        max: Double,
        decimals: Int = 2,
    ): Double {
        require(stepSize > 0.0 && min <= max && decimals in 0..8)
        if (!current.isFinite()) return min
        val scale = 10.0.pow(decimals)
        val raw = current + stepSize * direction.coerceIn(-1, 1)
        return ((raw * scale).roundToLong() / scale).coerceIn(min, max)
    }
}

/** Semantic result colors as ARGB values so contrast can be unit-tested without Compose. */
object SemanticPalette {
    const val LIGHT_PROFIT = 0xFF0B6B3AL
    const val LIGHT_LOSS = 0xFFB3261EL
    const val LIGHT_WARNING = 0xFF8A5A00L
    const val LIGHT_PROFIT_CONTAINER = 0xFFDDF5E6L
    const val LIGHT_ON_PROFIT_CONTAINER = 0xFF0B3D20L
    const val LIGHT_LOSS_CONTAINER = 0xFFFFDAD6L
    const val LIGHT_ON_LOSS_CONTAINER = 0xFF410002L
    const val LIGHT_WARNING_CONTAINER = 0xFFFFE9B8L
    const val LIGHT_ON_WARNING_CONTAINER = 0xFF3D2800L

    const val DARK_PROFIT = 0xFF5BD98BL
    const val DARK_LOSS = 0xFFFF8A80L
    const val DARK_WARNING = 0xFFFFC857L
    const val DARK_PROFIT_CONTAINER = 0xFF123B26L
    const val DARK_ON_PROFIT_CONTAINER = 0xFFBFF0D2L
    const val DARK_LOSS_CONTAINER = 0xFF5C1A17L
    const val DARK_ON_LOSS_CONTAINER = 0xFFFFDAD6L
    const val DARK_WARNING_CONTAINER = 0xFF4A3500L
    const val DARK_ON_WARNING_CONTAINER = 0xFFFFE9B8L
}

/** WCAG 2.x relative luminance and contrast ratio for ARGB colors (alpha ignored). */
object ContrastMath {
    fun luminance(argb: Long): Double {
        fun channel(shift: Int): Double {
            val c = ((argb shr shift) and 0xFF) / 255.0
            return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(16) + 0.7152 * channel(8) + 0.0722 * channel(0)
    }

    fun ratio(first: Long, second: Long): Double {
        val a = luminance(first)
        val b = luminance(second)
        return (max(a, b) + 0.05) / (minOf(a, b) + 0.05)
    }
}

/**
 * Tap-only trade review (no typing): setup, emotion before/after on a 1..5 scale, mistake tags and plan adherence.
 * Ids are validated against the domain model so a bad UI state can never produce an invalid TradeRecord.
 */
data class TradeReviewDraft(
    val setupId: String? = null,
    val emotionBefore: Int? = null,
    val emotionAfter: Int? = null,
    val mistakeTags: Set<String> = emptySet(),
    val planAdherence: Boolean? = null,
) {
    fun sanitized(): TradeReviewDraft {
        val validTags = TradeMistakeTag.entries.map { it.name }.filter { it in mistakeTags }.toSet()
        return copy(
            setupId = setupId?.trim()?.takeIf { it.isNotEmpty() && it.length <= 64 },
            emotionBefore = emotionBefore?.takeIf { it in 1..5 },
            emotionAfter = emotionAfter?.takeIf { it in 1..5 },
            mistakeTags = validTags,
        )
    }

    /**
     * Applies the review to a trade. When the setup changes, the rule snapshot and checklist are cleared so the
     * caller can re-snapshot the new setup's rules; a missing checklist is a soft flag, never a blocker.
     */
    fun applyTo(trade: TradeRecord, nowEpochMillis: Long): TradeRecord {
        val clean = sanitized()
        val setupChanged = clean.setupId != trade.setupId
        return trade.copy(
            setupId = clean.setupId,
            setupRuleTitles = if (setupChanged) emptyMap() else trade.setupRuleTitles,
            setupChecklist = if (setupChanged) emptyMap() else trade.setupChecklist,
            emotionBefore = clean.emotionBefore,
            emotionAfter = clean.emotionAfter,
            mistakeTags = TradeMistakeTag.entries.map { it.name }.filter { it in clean.mistakeTags },
            planAdherence = clean.planAdherence,
            updatedAtEpochMillis = maxOf(nowEpochMillis, trade.updatedAtEpochMillis),
        )
    }

    companion object {
        fun from(trade: TradeRecord) = TradeReviewDraft(
            setupId = trade.setupId,
            emotionBefore = trade.emotionBefore,
            emotionAfter = trade.emotionAfter,
            mistakeTags = trade.mistakeTags.toSet(),
            planAdherence = trade.planAdherence,
        )
    }
}
