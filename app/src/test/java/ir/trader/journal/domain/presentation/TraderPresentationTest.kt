package ir.trader.journal.domain.presentation

import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TraderPresentationTest {
    @Test
    fun pnlToneSeparatesProfitLossFlatAndUnknown() {
        assertEquals(PnlTone.PROFIT, TraderPresentation.pnlTone(1.5))
        assertEquals(PnlTone.LOSS, TraderPresentation.pnlTone(-0.01))
        assertEquals(PnlTone.FLAT, TraderPresentation.pnlTone(0.0))
        assertEquals(PnlTone.UNKNOWN, TraderPresentation.pnlTone(null))
        assertEquals(PnlTone.UNKNOWN, TraderPresentation.pnlTone(Double.NaN))
    }

    @Test
    fun percentIsClamped() {
        assertEquals(0, TraderPresentation.clampPercent(-5))
        assertEquals(42, TraderPresentation.clampPercent(42))
        assertEquals(100, TraderPresentation.clampPercent(180))
    }

    @Test
    fun seriesNormalizationNeverInventsAChart() {
        assertTrue(TraderPresentation.normalizeSeries(emptyList()).isEmpty())
        assertTrue(TraderPresentation.normalizeSeries(listOf(1.0)).isEmpty())
        assertTrue(TraderPresentation.normalizeSeries(listOf(1.0, Double.NaN)).isEmpty())
        assertEquals(listOf(0f, 0.5f, 1f), TraderPresentation.normalizeSeries(listOf(-2.0, 0.0, 2.0)))
        assertEquals(listOf(0.5f, 0.5f), TraderPresentation.normalizeSeries(listOf(3.0, 3.0)))
    }

    @Test
    fun signedFormattingIsStableAndNeverShowsNegativeZero() {
        assertEquals("+1.50R", TraderPresentation.formatSigned(1.5, 2, "R"))
        assertEquals("-0.50", TraderPresentation.formatSigned(-0.5))
        assertEquals("0.00", TraderPresentation.formatSigned(-0.004))
        assertEquals("0.00", TraderPresentation.formatSigned(0.0))
        assertEquals("—", TraderPresentation.formatSigned(null))
        assertEquals("—", TraderPresentation.formatSigned(Double.POSITIVE_INFINITY))
    }

    @Test
    fun stepperAvoidsFloatingPointDriftAndClamps() {
        var value = 0.0
        repeat(3) { value = TraderPresentation.step(value, 0.1, 1, 0.0, 5.0, decimals = 1) }
        assertEquals(0.3, value, 0.0)
        assertEquals(0.0, TraderPresentation.step(0.1, 0.5, -1, 0.0, 5.0, decimals = 2), 0.0)
        assertEquals(5.0, TraderPresentation.step(4.9, 0.5, 1, 0.0, 5.0, decimals = 2), 0.0)
        assertEquals(0.0, TraderPresentation.step(Double.NaN, 0.5, 1, 0.0, 5.0), 0.0)
    }

    @Test
    fun reviewDraftClearsOldSetupSnapshotWhenSetupChanges() {
        val trade = TradeRecord(
            id = "review-domain",
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 2_000.0,
            openedAtEpochMillis = 10L,
            createdAtEpochMillis = 10L,
            updatedAtEpochMillis = 10L,
            setupId = "old",
            setupRuleTitles = mapOf("old-rule" to "Old rule"),
            setupChecklist = mapOf("old-rule" to true),
        )

        val reviewed = TradeReviewDraft(setupId = "new").applyTo(trade, 20L)

        assertEquals("new", reviewed.setupId)
        assertEquals(emptyMap<String, String>(), reviewed.setupRuleTitles)
        assertEquals(emptyMap<String, Boolean>(), reviewed.setupChecklist)
        assertEquals(20L, reviewed.updatedAtEpochMillis)
    }

    @Test
    fun semanticColorsMeetWcagAaOnEverySurfaceTheyAreUsedOn() {
        val lightSurfaces = listOf(0xFFFFFFFFL, 0xFFF5F7FAL, 0xFFE7EEF3L)
        val darkSurfaces = listOf(0xFF111E2BL, 0xFF09131FL, 0xFF1B2B3AL, 0xFF000000L)
        listOf(SemanticPalette.LIGHT_PROFIT, SemanticPalette.LIGHT_LOSS, SemanticPalette.LIGHT_WARNING).forEach { color ->
            lightSurfaces.forEach { assertAa(color, it) }
        }
        listOf(SemanticPalette.DARK_PROFIT, SemanticPalette.DARK_LOSS, SemanticPalette.DARK_WARNING).forEach { color ->
            darkSurfaces.forEach { assertAa(color, it) }
        }
        assertAa(SemanticPalette.LIGHT_ON_PROFIT_CONTAINER, SemanticPalette.LIGHT_PROFIT_CONTAINER)
        assertAa(SemanticPalette.LIGHT_ON_LOSS_CONTAINER, SemanticPalette.LIGHT_LOSS_CONTAINER)
        assertAa(SemanticPalette.LIGHT_ON_WARNING_CONTAINER, SemanticPalette.LIGHT_WARNING_CONTAINER)
        assertAa(SemanticPalette.DARK_ON_PROFIT_CONTAINER, SemanticPalette.DARK_PROFIT_CONTAINER)
        assertAa(SemanticPalette.DARK_ON_LOSS_CONTAINER, SemanticPalette.DARK_LOSS_CONTAINER)
        assertAa(SemanticPalette.DARK_ON_WARNING_CONTAINER, SemanticPalette.DARK_WARNING_CONTAINER)
    }

    @Test
    fun contrastMathMatchesKnownWcagValues() {
        assertEquals(21.0, ContrastMath.ratio(0xFF000000L, 0xFFFFFFFFL), 0.01)
        assertEquals(1.0, ContrastMath.ratio(0xFF336699L, 0xFF336699L), 0.0001)
    }

    private fun assertAa(foreground: Long, background: Long) {
        val ratio = ContrastMath.ratio(foreground, background)
        assertTrue("contrast $ratio for " + foreground.toString(16) + " on " + background.toString(16), ratio >= 4.5)
    }

    private fun trade() = TradeRecord(
        id = "t1",
        symbol = "XAUUSD",
        direction = TradeDirection.BUY,
        entryPrice = 2000.0,
        stopLoss = 1990.0,
        openedAtEpochMillis = 1_000L,
        setupId = "old",
        setupRuleTitles = mapOf("r1" to "Rule"),
        setupChecklist = mapOf("r1" to true),
        createdAtEpochMillis = 1_000L,
        updatedAtEpochMillis = 2_000L,
    )

    @Test
    fun reviewDraftOnlyProducesValidTradeRecords() {
        val draft = TradeReviewDraft(
            setupId = " new ",
            emotionBefore = 9,
            emotionAfter = 4,
            mistakeTags = setOf("FOMO", "NOT_A_TAG", "OVERRISK"),
            planAdherence = false,
        )
        val updated = draft.applyTo(trade(), nowEpochMillis = 5_000L)
        assertEquals("new", updated.setupId)
        assertEquals(null, updated.emotionBefore)
        assertEquals(4, updated.emotionAfter)
        assertEquals(listOf("FOMO", "OVERRISK"), updated.mistakeTags)
        assertEquals(false, updated.planAdherence)
        assertEquals(5_000L, updated.updatedAtEpochMillis)
        assertTrue(updated.setupRuleTitles.isEmpty() && updated.setupChecklist.isEmpty())
    }

    @Test
    fun reviewKeepsRuleSnapshotWhenSetupIsUnchangedAndNeverMovesTimeBackwards() {
        val original = trade()
        val updated = TradeReviewDraft.from(original).applyTo(original, nowEpochMillis = 1L)
        assertEquals(original.setupRuleTitles, updated.setupRuleTitles)
        assertEquals(original.setupChecklist, updated.setupChecklist)
        assertEquals(2_000L, updated.updatedAtEpochMillis)
    }
}
