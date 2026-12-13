package ir.trader.journal.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Immutable revision row. The Room table exposes append-only DAO operations;
 * row mutation is only permitted as part of a full atomic backup restore.
 */
@Entity(
    tableName = "trade_edit_history",
    indices = [
        Index(value = ["tradeId"]),
        Index(value = ["tradeId", "revision"], unique = true),
    ],
    foreignKeys = [
        ForeignKey(
            entity = TradeRecordEntity::class,
            parentColumns = ["id"],
            childColumns = ["tradeId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class TradeEditHistoryEntity(
    @PrimaryKey val id: String,
    val tradeId: String,
    val revision: Int,
    val editedAtEpochMillis: Long,
    val reason: String?,
    val changesJson: String,
)
