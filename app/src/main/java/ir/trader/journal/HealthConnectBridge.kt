package ir.trader.journal

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.util.concurrent.atomic.AtomicBoolean
import java.util.function.Consumer

/** Read-only Health Connect adapter. Permission scope is limited to SleepSessionRecord. */
class HealthConnectBridge(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val readInProgress = AtomicBoolean(false)
    private val client by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        HealthConnectClient.getOrCreate(appContext)
    }

    data class SleepSession(
        val sourceId: String,
        val sourcePackage: String,
        val startEpochMs: Long,
        val endEpochMs: Long,
        val startOffsetSeconds: Int?,
        val endOffsetSeconds: Int?
    )

    fun availabilityStatus(): String = when (HealthConnectClient.getSdkStatus(appContext)) {
        HealthConnectClient.SDK_AVAILABLE -> "available"
        HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> "provider_update_required"
        else -> "unavailable"
    }

    fun hasSleepPermission(onResult: Consumer<Boolean>, onError: Consumer<String>) {
        if (availabilityStatus() != "available") {
            onResult.accept(false)
            return
        }
        scope.launch {
            try {
                val granted = client.permissionController.getGrantedPermissions()
                val allowed = granted.containsAll(requiredPermissions())
                withContext(Dispatchers.Main) { onResult.accept(allowed) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                withContext(Dispatchers.Main) { onError.accept("Health Connect permission check failed") }
            }
        }
    }

    fun readSleepSessions(
        startEpochMs: Long,
        endEpochMs: Long,
        onResult: Consumer<List<SleepSession>>,
        onError: Consumer<String>
    ) {
        if (availabilityStatus() != "available") {
            onError.accept("Health Connect is unavailable")
            return
        }
        if (startEpochMs <= 0L || endEpochMs <= startEpochMs) {
            onError.accept("Invalid Health Connect time range")
            return
        }
        if (!readInProgress.compareAndSet(false, true)) {
            onError.accept("A Health Connect sleep import is already in progress")
            return
        }

        scope.launch {
            try {
                val sessions = HealthConnectPagination.readAllPages(
                    pageSize = HealthConnectPagination.PAGE_SIZE,
                    maxPages = HealthConnectPagination.MAX_PAGES,
                    maxRecords = HealthConnectPagination.MAX_RECORDS,
                    timeoutMillis = HealthConnectPagination.TIMEOUT_MILLIS
                ) { pageToken ->
                    val request = ReadRecordsRequest<SleepSessionRecord>(
                        timeRangeFilter = TimeRangeFilter.between(
                            Instant.ofEpochMilli(startEpochMs),
                            Instant.ofEpochMilli(endEpochMs)
                        ),
                        ascendingOrder = false,
                        pageSize = HealthConnectPagination.PAGE_SIZE,
                        pageToken = pageToken
                    )
                    val response = client.readRecords(request)
                    HealthConnectPagination.Page(
                        records = response.records.map { record ->
                            SleepSession(
                                sourceId = record.metadata.id,
                                sourcePackage = record.metadata.dataOrigin.packageName,
                                startEpochMs = record.startTime.toEpochMilli(),
                                endEpochMs = record.endTime.toEpochMilli(),
                                startOffsetSeconds = record.startZoneOffset?.totalSeconds,
                                endOffsetSeconds = record.endZoneOffset?.totalSeconds
                            )
                        },
                        nextPageToken = response.pageToken
                    )
                }
                withContext(Dispatchers.Main) { onResult.accept(sessions) }
            } catch (_: TimeoutCancellationException) {
                withContext(Dispatchers.Main) { onError.accept("Health Connect sleep read timed out") }
            } catch (_: SecurityException) {
                withContext(Dispatchers.Main) { onError.accept("permission_required") }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                withContext(Dispatchers.Main) { onError.accept("Health Connect sleep read failed") }
            } finally {
                readInProgress.set(false)
            }
        }
    }

    fun close() {
        scope.cancel()
    }

    companion object {
        @JvmStatic
        fun requiredPermissions(): Set<String> = setOf(
            HealthPermission.getReadPermission(SleepSessionRecord::class)
        )
    }
}
