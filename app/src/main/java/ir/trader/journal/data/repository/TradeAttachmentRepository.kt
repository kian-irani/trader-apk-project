package ir.trader.journal.data.repository

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import ir.trader.journal.data.local.TradeAttachmentDao
import ir.trader.journal.data.local.TradeAttachmentEntity
import ir.trader.journal.data.local.TradeRecordDao
import ir.trader.journal.domain.model.TradeAttachment
import ir.trader.journal.domain.model.TradeAttachmentImportResult
import ir.trader.journal.domain.model.TradeAttachmentPolicy
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class TradeAttachmentStorage(filesDirectory: File) {
    private val directory = File(filesDirectory, DIRECTORY_NAME)

    fun importImage(source: InputStream): String {
        check(directory.exists() || directory.mkdirs()) { "Unable to create private image storage" }
        val token = UUID.randomUUID().toString()
        val sourceFile = File(directory, ".source-$token")
        val stagedFile = File(directory, ".staged-$token")
        val finalName = "$token.jpg"
        val finalFile = File(directory, finalName)

        try {
            copyBounded(source, sourceFile)
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(sourceFile.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                throw IOException("Selected content is not a supported image")
            }

            val options = BitmapFactory.Options().apply {
                inSampleSize = TradeAttachmentPolicy.decodeSampleSize(bounds.outWidth, bounds.outHeight)
            }
            val decoded = BitmapFactory.decodeFile(sourceFile.absolutePath, options)
                ?: throw IOException("Selected image could not be decoded")
            try {
                val (targetWidth, targetHeight) =
                    TradeAttachmentPolicy.resizedDimensions(decoded.width, decoded.height)
                val outputBitmap = if (targetWidth == decoded.width && targetHeight == decoded.height) {
                    decoded
                } else {
                    Bitmap.createScaledBitmap(decoded, targetWidth, targetHeight, true)
                }
                try {
                    FileOutputStream(stagedFile).use { output ->
                        if (!outputBitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)) {
                            throw IOException("Selected image could not be encoded as JPEG")
                        }
                    }
                } finally {
                    if (outputBitmap !== decoded) outputBitmap.recycle()
                }
            } finally {
                decoded.recycle()
            }

            if (!stagedFile.isFile || stagedFile.length() <= 0L || !stagedFile.renameTo(finalFile)) {
                throw IOException("Processed image could not be stored")
            }
            return finalName
        } finally {
            sourceFile.delete()
            stagedFile.delete()
        }
    }

    fun fileFor(fileName: String): File? {
        if (!FILE_NAME_PATTERN.matches(fileName)) return null
        val file = File(directory, fileName)
        return if (file.canonicalFile.parentFile == directory.canonicalFile) file else null
    }

    fun deleteFile(fileName: String) {
        fileFor(fileName)?.delete()
    }

    fun clearAllFiles() {
        directory.listFiles()?.forEach { it.delete() }
    }

    fun pruneOrphanFiles(retainedFileNames: Set<String>) {
        directory.listFiles()?.forEach { file ->
            if (!FILE_NAME_PATTERN.matches(file.name) || file.name !in retainedFileNames) {
                file.delete()
            }
        }
    }

    private fun copyBounded(source: InputStream, destination: File) {
        var totalBytes = 0L
        source.use { input ->
            FileOutputStream(destination).use { output ->
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    totalBytes += read
                    if (totalBytes > TradeAttachmentPolicy.MAX_SOURCE_BYTES) {
                        throw IOException("Selected image exceeds the supported source size")
                    }
                    output.write(buffer, 0, read)
                }
            }
        }
        if (totalBytes == 0L) throw IOException("Selected image is empty")
    }

    private companion object {
        const val DIRECTORY_NAME = "trade-attachments"
        const val JPEG_QUALITY = 88
        val FILE_NAME_PATTERN = Regex("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.jpg")
    }
}

class RoomTradeAttachmentRepository(
    private val attachmentDao: TradeAttachmentDao,
    private val tradeDao: TradeRecordDao,
    private val storage: TradeAttachmentStorage,
    private val openInputStream: (Uri) -> InputStream?,
) {
    private val importMutex = Mutex()

    fun observeForTrade(tradeId: String): Flow<List<TradeAttachment>> =
        attachmentDao.observeForTrade(tradeId).map { rows ->
            rows.map { row ->
                TradeAttachment(
                    id = row.id,
                    tradeId = row.tradeId,
                    fileName = row.fileName,
                    createdAtEpochMillis = row.createdAtEpochMillis,
                )
            }
        }

    suspend fun addFromUris(tradeId: String, uris: List<Uri>): TradeAttachmentImportResult =
        importMutex.withLock {
            require(tradeId.isNotBlank())
            require(tradeDao.getById(tradeId) != null) { "Trade no longer exists" }
            val uniqueUris = uris.distinct()
            val existingCount = attachmentDao.countForTrade(tradeId)
            val allowed = TradeAttachmentPolicy.remainingSlots(existingCount)
            val selected = uniqueUris.take(allowed)
            val skippedCount = uniqueUris.size - selected.size
            if (selected.isEmpty()) {
                return@withLock TradeAttachmentImportResult(importedCount = 0, skippedCount = skippedCount)
            }

            val now = System.currentTimeMillis()
            val staged = mutableListOf<TradeAttachmentEntity>()
            try {
                selected.forEach { uri ->
                    val fileName = withContext(Dispatchers.IO) {
                        val input = openInputStream(uri)
                            ?: throw IOException("Selected image could not be opened")
                        storage.importImage(input)
                    }
                    staged += TradeAttachmentEntity(
                        id = UUID.randomUUID().toString(),
                        tradeId = tradeId,
                        fileName = fileName,
                        createdAtEpochMillis = now,
                    )
                }
                require(tradeDao.getById(tradeId) != null) { "Trade no longer exists" }
                attachmentDao.insertAll(staged)
                TradeAttachmentImportResult(importedCount = staged.size, skippedCount = skippedCount)
            } catch (failure: Throwable) {
                withContext(Dispatchers.IO) { staged.forEach { storage.deleteFile(it.fileName) } }
                throw failure
            }
        }

    suspend fun delete(attachmentId: String) {
        require(attachmentId.isNotBlank())
        val row = attachmentDao.getById(attachmentId) ?: return
        attachmentDao.deleteById(attachmentId)
        withContext(Dispatchers.IO) { storage.deleteFile(row.fileName) }
    }

    suspend fun pruneOrphanFiles() {
        attachmentDao.deleteForMissingTrades()
        val retained = attachmentDao.getAllFileNames().toSet()
        withContext(Dispatchers.IO) { storage.pruneOrphanFiles(retained) }
    }

    fun fileFor(fileName: String): File? = storage.fileFor(fileName)
}
