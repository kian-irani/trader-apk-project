package ir.trader.journal.data.repository

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.room.Room
import ir.trader.journal.data.backup.FullAppBackupCodec
import ir.trader.journal.data.backup.FullAppBackupPayload
import ir.trader.journal.data.backup.FullAppRoomBackupRepository
import ir.trader.journal.data.local.TradeRecordEntity
import ir.trader.journal.data.local.TraderDatabase
import ir.trader.journal.domain.model.TradeAttachmentPolicy
import ir.trader.journal.data.repository.ReminderBackupSnapshot
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TradeAttachmentRepositoryTest {
    @Test
    fun photoImportEnforcesTwentyFilesAndPersistsNormalizedJpegs() = runBlocking {
        val context = RuntimeEnvironment.getApplication()
        val storage = TradeAttachmentStorage(context.filesDir)
        storage.clearAllFiles()
        val database = newDatabase()
        try {
            database.tradeRecordDao().upsert(sampleTrade())
            val image = pngBytes(2_000, 1_000)
            val repository = RoomTradeAttachmentRepository(
                database.tradeAttachmentDao(),
                database.tradeRecordDao(),
                storage,
            ) { ByteArrayInputStream(image) }

            val result = repository.addFromUris(
                tradeId = "trade-photo-test",
                uris = (1..21).map { Uri.parse("content://picker/image/$it") },
            )

            assertEquals(20, result.importedCount)
            assertEquals(1, result.skippedCount)
            val rows = database.tradeAttachmentDao().getForTrade("trade-photo-test")
            assertEquals(20, rows.size)
            val photo = requireNotNull(storage.fileFor(rows.first().fileName))
            assertTrue(photo.isFile)
            val bytes = photo.readBytes()
            assertEquals(0xff, bytes[0].toInt() and 0xff)
            assertEquals(0xd8, bytes[1].toInt() and 0xff)
            val decoded = BitmapFactory.decodeFile(photo.absolutePath)
            assertNotNull(decoded)
            assertTrue(maxOf(decoded!!.width, decoded.height) <= 1600)
            decoded.recycle()

            repository.delete(rows.first().id)
            assertFalse(photo.exists())
            assertEquals(19, database.tradeAttachmentDao().getForTrade("trade-photo-test").size)

            val remainingFiles = rows.drop(1).map { requireNotNull(storage.fileFor(it.fileName)) }
            RoomTradeRepository(database.tradeRecordDao(), database.tradeAttachmentDao(), storage)
                .deleteTrade("trade-photo-test")
            assertTrue(database.tradeAttachmentDao().getForTrade("trade-photo-test").isEmpty())
            assertTrue(remainingFiles.none { it.exists() })
        } finally {
            database.close()
            storage.clearAllFiles()
        }
    }

    @Test
    fun failedSourceStreamDoesNotCreateRowsOrLeaveTemporaryFiles() = runBlocking {
        val context = RuntimeEnvironment.getApplication()
        val storage = TradeAttachmentStorage(context.filesDir)
        storage.clearAllFiles()
        val database = newDatabase()
        try {
            database.tradeRecordDao().upsert(sampleTrade())
            val repository = RoomTradeAttachmentRepository(
                database.tradeAttachmentDao(),
                database.tradeRecordDao(),
                storage,
            ) { throw IOException("Photo source stream failed") }

            val failed = runCatching {
                repository.addFromUris("trade-photo-test", listOf(Uri.parse("content://picker/broken")))
            }.isFailure

            assertTrue(failed)
            assertTrue(database.tradeAttachmentDao().getForTrade("trade-photo-test").isEmpty())
            val folder = File(context.filesDir, "trade-attachments")
            assertTrue(folder.listFiles().orEmpty().isEmpty())
        } finally {
            database.close()
            storage.clearAllFiles()
        }
    }

    @Test
    fun sourceImageLargerThanTwentyFiveMiBIsRejectedAndTemporaryFilesAreRemoved() {
        val context = RuntimeEnvironment.getApplication()
        val storage = TradeAttachmentStorage(context.filesDir)
        storage.clearAllFiles()

        val failure = runCatching {
            storage.importImage(oversizedInputStream(TradeAttachmentPolicy.MAX_SOURCE_BYTES.toLong() + 1L))
        }

        assertTrue(failure.isFailure)
        assertTrue(File(context.filesDir, "trade-attachments").listFiles().orEmpty().isEmpty())
    }

    @Test
    fun revokedPickerUriFailsWithoutLeavingRowsOrTemporaryFiles() = runBlocking {
        val context = RuntimeEnvironment.getApplication()
        val storage = TradeAttachmentStorage(context.filesDir)
        storage.clearAllFiles()
        val database = newDatabase()
        try {
            database.tradeRecordDao().upsert(sampleTrade())
            val repository = RoomTradeAttachmentRepository(
                database.tradeAttachmentDao(),
                database.tradeRecordDao(),
                storage,
            ) { throw SecurityException("Photo access was revoked") }

            val failed = runCatching {
                repository.addFromUris("trade-photo-test", listOf(Uri.parse("content://picker/revoked")))
            }.isFailure

            assertTrue(failed)
            assertTrue(database.tradeAttachmentDao().getForTrade("trade-photo-test").isEmpty())
            assertTrue(File(context.filesDir, "trade-attachments").listFiles().orEmpty().isEmpty())
        } finally {
            database.close()
            storage.clearAllFiles()
        }
    }

    @Test
    fun fullAppRestoreExcludesPhotoMetadataAndRemovesPrivateFiles() = runBlocking {
        val context = RuntimeEnvironment.getApplication()
        val storage = TradeAttachmentStorage(context.filesDir)
        storage.clearAllFiles()
        val database = newDatabase()
        try {
            database.tradeRecordDao().upsert(sampleTrade())
            val attachments = RoomTradeAttachmentRepository(
                database.tradeAttachmentDao(),
                database.tradeRecordDao(),
                storage,
            ) { ByteArrayInputStream(pngBytes(64, 32)) }
            attachments.addFromUris("trade-photo-test", listOf(Uri.parse("content://picker/restore-test")))
            val stored = database.tradeAttachmentDao().getForTrade("trade-photo-test").single()
            val photo = requireNotNull(storage.fileFor(stored.fileName))
            assertTrue(photo.exists())

            val roomBackup = FullAppRoomBackupRepository(database, storage)
            val snapshot = roomBackup.exportSnapshot()
            val encoded = FullAppBackupCodec.encode(
                FullAppBackupPayload(snapshot, ReminderBackupSnapshot(emptyList(), emptyList())),
            )
            assertFalse(encoded.contains(stored.fileName))
            assertFalse(encoded.contains("trade_attachments"))

            roomBackup.restoreSnapshot(snapshot.copy(tradeRecords = emptyList()))
            roomBackup.removeAttachmentsWithoutTrades()

            assertTrue(database.tradeAttachmentDao().getForTrade("trade-photo-test").isEmpty())
            assertFalse(photo.exists())
        } finally {
            database.close()
            storage.clearAllFiles()
        }
    }

    private fun newDatabase() = Room.inMemoryDatabaseBuilder(
        RuntimeEnvironment.getApplication(),
        TraderDatabase::class.java,
    ).allowMainThreadQueries().build()

    private fun oversizedInputStream(size: Long): InputStream = object : InputStream() {
        private var remainingBytes = size

        override fun read(): Int {
            if (remainingBytes == 0L) return -1
            remainingBytes--
            return 0
        }

        override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
            if (remainingBytes == 0L) return -1
            val count = minOf(length.toLong(), remainingBytes).toInt()
            buffer.fill(0, offset, offset + count)
            remainingBytes -= count
            return count
        }
    }

    private fun sampleTrade() = TradeRecordEntity(
        id = "trade-photo-test",
        symbol = "XAUUSD",
        direction = "BUY",
        entryPrice = 2_000.0,
        stopLoss = 1_990.0,
        takeProfit = 2_020.0,
        exitPrice = null,
        volume = 0.1,
        openedAtEpochMillis = 1_000L,
        closedAtEpochMillis = null,
        profitLoss = null,
        notes = null,
        createdAtEpochMillis = 1_000L,
        updatedAtEpochMillis = 1_000L,
    )

    private fun pngBytes(width: Int, height: Int): ByteArray {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        return try {
            ByteArrayOutputStream().use { output ->
                check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output))
                output.toByteArray()
            }
        } finally {
            bitmap.recycle()
        }
    }
}
