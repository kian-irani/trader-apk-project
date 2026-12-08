package ir.trader.journal.data.backup

import android.content.Context
import android.util.AtomicFile
import java.io.File
import java.io.FileNotFoundException
import java.nio.charset.StandardCharsets

/**
 * Durable marker containing the pre-restore snapshot.
 *
 * The journal is stored in app-private internal storage and written through AtomicFile. Its
 * presence means a restore did not reach its final commit point; startup must roll back both
 * stores before exposing application data.
 */
class FullAppRestoreJournal private constructor(
    private val atomicFile: AtomicFile,
) {
    constructor(context: Context) : this(
        AtomicFile(File(context.applicationContext.noBackupFilesDir, FILE_NAME)),
    )

    internal constructor(file: File) : this(AtomicFile(file))

    @Synchronized
    fun write(previous: FullAppBackupPayload) {
        val encoded = FullAppBackupCodec.encode(previous)
        // Never persist a recovery point that the bounded decoder cannot read after restart.
        FullAppBackupCodec.decode(encoded)
        val bytes = encoded.toByteArray(StandardCharsets.UTF_8)
        val output = atomicFile.startWrite()
        try {
            output.write(bytes)
            atomicFile.finishWrite(output)
        } catch (failure: Throwable) {
            atomicFile.failWrite(output)
            throw failure
        }
    }

    @Synchronized
    fun read(): FullAppBackupPayload? = try {
        atomicFile.openRead().bufferedReader(StandardCharsets.UTF_8).use { reader ->
            FullAppBackupCodec.decode(reader.readText())
        }
    } catch (missing: FileNotFoundException) {
        null
    }

    @Synchronized
    fun clear() {
        atomicFile.delete()
    }

    private companion object {
        const val FILE_NAME = "full-app-restore-journal.json"
    }
}
