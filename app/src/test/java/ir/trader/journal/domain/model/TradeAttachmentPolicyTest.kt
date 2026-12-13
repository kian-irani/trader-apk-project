package ir.trader.journal.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TradeAttachmentPolicyTest {
    @Test
    fun capsAttachmentCountAndReportsRemainingSlots() {
        assertEquals(20, TradeAttachmentPolicy.remainingSlots(0))
        assertEquals(1, TradeAttachmentPolicy.remainingSlots(19))
        assertEquals(0, TradeAttachmentPolicy.remainingSlots(20))
        assertEquals(0, TradeAttachmentPolicy.remainingSlots(21))
        assertTrue(runCatching { TradeAttachmentPolicy.remainingSlots(-1) }.isFailure)
    }

    @Test
    fun resizesWithoutUpscalingAndPreservesAspectRatio() {
        assertEquals(1600 to 900, TradeAttachmentPolicy.resizedDimensions(3200, 1800))
        assertEquals(800 to 600, TradeAttachmentPolicy.resizedDimensions(800, 600))
        assertEquals(1600 to 1600, TradeAttachmentPolicy.resizedDimensions(4000, 4000))
    }

    @Test
    fun samplesLargeImagesBeforeFullDecode() {
        assertEquals(4, TradeAttachmentPolicy.decodeSampleSize(12_800, 8_000))
        assertEquals(1, TradeAttachmentPolicy.decodeSampleSize(1600, 900))
        assertTrue(runCatching { TradeAttachmentPolicy.resizedDimensions(0, 100) }.isFailure)
    }
}
