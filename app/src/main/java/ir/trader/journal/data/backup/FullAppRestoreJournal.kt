package ir.trader.journal.data.backup

import android.content.Context
import android.util.AtomicFile
import java.io.File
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
        AtomicFile(File(context.applicationContext.filesDir, FILE_NAME)),
    )

    internal constructor(file: File, useFile: Boolean = true) : this(AtomicFile(file))

    @Synchronized
    fun write(previous: FullAppBackupPayload) {
        val bytes = FullAppBackupCodec.encode(previous).toByteArray(StandardCharsets.UTF_8)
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
    fun read(): FullAppBackupPayload? {
        if (!atomicFile.baseFile.exists() && !atomicFile.backupFile.exists()) return null
        return atomicFile.openRead().bufferedReader(StandardCharsets.UTF_8).use { reader ->
            FullAppBackupCodec.decode(reader.readText())
        }
    }

    @Synchronized
    fun clear() {
        atomicFile.delete()
    }

    private companion object {
        const val FILE_NAME = "full-app-restore-journal.json"
    }
}
