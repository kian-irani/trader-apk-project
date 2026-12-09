package ir.trader.journal.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TraderSpacingTest {
    @Test
    fun spacingTokensKeepTheirDocumentedScale() {
        val tokens = listOf(
            TraderSpacing.xxs,
            TraderSpacing.xs,
            TraderSpacing.compact,
            TraderSpacing.sm,
            TraderSpacing.formGap,
            TraderSpacing.md,
            TraderSpacing.sectionGap,
            TraderSpacing.lg,
            TraderSpacing.xl,
            TraderSpacing.xxl,
            TraderSpacing.xxxl,
        )
        val values = tokens.map { it.value }

        assertEquals(listOf(2f, 4f, 6f, 8f, 10f, 12f, 14f, 16f, 20f, 24f, 32f), values)
        assertTrue(values.zipWithNext().all { (left, right) -> left < right })
    }
}
