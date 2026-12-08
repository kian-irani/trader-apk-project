package ir.trader.journal.data.health

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.Instant

/**
 * A validated, read-only snapshot of a Health Connect sleep session.
 *
 * Source identity and offsets are retained here so a later persistence layer can
 * distinguish imported sessions from user-entered records without guessing.
 */
data class HealthConnectSleepSession(
    val sourceRecordId: String,
    val startTime: Instant,
    val endTime: Instant,
    val startZoneOffsetSeconds: Int?,
    val endZoneOffsetSeconds: Int?,
    val dataOriginPackageName: String,
) {
    init {
        require(sourceRecordId.isNotBlank())
        require(dataOriginPackageName.isNotBlank())
        require(endTime.isAfter(startTime))
    }
}

data class HealthConnectSleepPage(
    val sessions: List<HealthConnectSleepSession>,
    val nextPageToken: String?,
)

fun interface HealthConnectSleepPageSource {
    suspend fun readPage(
        startTime: Instant,
        endTime: Instant,
        pageToken: String?,
    ): HealthConnectSleepPage
}

/**
 * Reads every page in a bounded window. It does not write to Room: imported
 * provenance must be persisted explicitly before merging with manual sleep logs.
 */
class HealthConnectSleepReader(
    private val source: HealthConnectSleepPageSource,
) {
    suspend fun readRecent(
        now: Instant = Instant.now(),
        days: Long = DEFAULT_LOOKBACK_DAYS,
    ): List<HealthConnectSleepSession> {
        require(days in 1L..MAX_LOOKBACK_DAYS) { "Sleep import window must be between 1 and 90 days" }
        val end = now
        val start = now.minusSeconds(days * SECONDS_PER_DAY)
        val seenTokens = mutableSetOf<String>()
        val sessionsById = linkedMapOf<String, HealthConnectSleepSession>()
        var pageToken: String? = null
        var pageCount = 0

        do {
            check(++pageCount <= MAX_PAGES) { "Health Connect returned too many pages" }
            val page = source.readPage(start, end, pageToken)
            page.sessions.forEach { session ->
                sessionsById.putIfAbsent(session.sourceRecordId, session)
            }
            val nextToken = page.nextPageToken?.takeIf { it.isNotBlank() }
            if (nextToken != null) {
                check(seenTokens.add(nextToken)) { "Health Connect repeated a page token" }
            }
            pageToken = nextToken
        } while (pageToken != null)

        return sessionsById.values.sortedWith(
            compareBy<HealthConnectSleepSession> { it.startTime }.thenBy { it.sourceRecordId },
        )
    }

    companion object {
        const val DEFAULT_LOOKBACK_DAYS = 30L
        const val MAX_LOOKBACK_DAYS = 90L
        private const val SECONDS_PER_DAY = 86_400L
        private const val MAX_PAGES = 10_000
    }
}

/** Android Health Connect adapter. Permission is checked for every read. */
class AndroidHealthConnectSleepPageSource(context: Context) : HealthConnectSleepPageSource {
    private val appContext = context.applicationContext

    private fun requireAvailable() {
        check(HealthConnectClient.getSdkStatus(appContext, HEALTH_CONNECT_PROVIDER_PACKAGE) == HealthConnectClient.SDK_AVAILABLE) {
            "Health Connect is not available on this device"
        }
    }

    suspend fun hasReadSleepPermission(): Boolean {
        requireAvailable()
        val granted = HealthConnectClient.getOrCreate(appContext).permissionController.getGrantedPermissions()
        return READ_SLEEP_PERMISSIONS.all(granted::contains)
    }

    override suspend fun readPage(
        startTime: Instant,
        endTime: Instant,
        pageToken: String?,
    ): HealthConnectSleepPage {
        requireAvailable()
        val client = HealthConnectClient.getOrCreate(appContext)
        val granted = client.permissionController.getGrantedPermissions()
        check(READ_SLEEP_PERMISSIONS.all(granted::contains)) {
            "Sleep permission has not been granted"
        }
        val response = client.readRecords(
            ReadRecordsRequest(
                recordType = SleepSessionRecord::class,
                timeRangeFilter = TimeRangeFilter.between(startTime, endTime),
                pageToken = pageToken,
            ),
        )
        return HealthConnectSleepPage(
            sessions = response.records.map { record ->
                HealthConnectSleepSession(
                    sourceRecordId = record.metadata.id,
                    startTime = record.startTime,
                    endTime = record.endTime,
                    startZoneOffsetSeconds = record.startZoneOffset?.totalSeconds,
                    endZoneOffsetSeconds = record.endZoneOffset?.totalSeconds,
                    dataOriginPackageName = record.metadata.dataOrigin.packageName,
                )
            },
            nextPageToken = response.pageToken,
        )
    }

    companion object {
        const val HEALTH_CONNECT_PROVIDER_PACKAGE = "com.google.android.apps.healthdata"
        val READ_SLEEP_PERMISSIONS: Set<String> =
            setOf(HealthPermission.getReadPermission(SleepSessionRecord::class))
    }
}
