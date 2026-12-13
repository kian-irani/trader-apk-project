package ir.trader.journal.domain.model

data class TradeAttachment(
    val id: String,
    val tradeId: String,
    val fileName: String,
    val createdAtEpochMillis: Long,
)

data class TradeAttachmentImportResult(
    val importedCount: Int,
    val skippedCount: Int,
)

object TradeAttachmentPolicy {
    const val MAX_ATTACHMENTS_PER_TRADE = 20
    const val MAX_IMAGE_DIMENSION_PX = 1600
    const val MAX_SOURCE_BYTES = 25 * 1024 * 1024

    fun remainingSlots(existingCount: Int): Int {
        require(existingCount >= 0) { "Attachment count cannot be negative" }
        return (MAX_ATTACHMENTS_PER_TRADE - existingCount).coerceAtLeast(0)
    }

    fun resizedDimensions(width: Int, height: Int): Pair<Int, Int> {
        require(width > 0 && height > 0) { "Image dimensions must be positive" }
        val scale = minOf(1.0, MAX_IMAGE_DIMENSION_PX.toDouble() / maxOf(width, height))
        return (width * scale).toInt().coerceAtLeast(1) to
            (height * scale).toInt().coerceAtLeast(1)
    }

    fun decodeSampleSize(width: Int, height: Int): Int {
        require(width > 0 && height > 0) { "Image dimensions must be positive" }
        var sampleSize = 1
        while (maxOf(width, height) / sampleSize > MAX_IMAGE_DIMENSION_PX * 2) {
            sampleSize *= 2
        }
        return sampleSize
    }
}
