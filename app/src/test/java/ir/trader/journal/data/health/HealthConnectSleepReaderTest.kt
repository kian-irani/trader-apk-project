package ir.trader.journal.data.health

import java.time.Instant
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class HealthConnectSleepReaderTest {
    @Test
    fun readsEveryPageIncludingMoreThanOneHundredSessions() = runBlocking {
        val sessions = (0 until 125).map { index ->
            session("record-$index", Instant.parse("2026-12-01T00:00:00Z").plusSeconds(index * 60L))
        }
        val source = FakePageSource(
            listOf(
                HealthConnectSleepPage(sessions.take(100), "page-2"),
                HealthConnectSleepPage(sessions.drop(100), ""),
            ),
        )

        val result = HealthConnectSleepReader(source).readRecent(
            now = Instant.parse("2026-12-08T00:00:00Z"),
        )

        assertEquals(125, result.size)
        assertEquals(listOf(null, "page-2"), source.requestedTokens)
        assertEquals("record-0", result.first().sourceRecordId)
        assertEquals("record-124", result.last().sourceRecordId)
    }

    @Test
    fun duplicateSourceIdsAcrossPagesAreKeptOnlyOnce() = runBlocking {
        val first = session("same-id", Instant.parse("2026-12-01T22:00:00Z"))
        val duplicate = session("same-id", Instant.parse("2026-12-01T23:00:00Z"))
        val source = FakePageSource(
            listOf(
                HealthConnectSleepPage(listOf(first), "next"),
                HealthConnectSleepPage(listOf(duplicate), null),
            ),
        )

        val result = HealthConnectSleepReader(source).readRecent(
            now = Instant.parse("2026-12-08T00:00:00Z"),
        )

        assertEquals(1, result.size)
        assertEquals(first.startTime, result.single().startTime)
    }

    @Test
    fun repeatedPageTokenFailsInsteadOfLoopingForever() {
        runBlocking {
            val source = FakePageSource(
                listOf(
                    HealthConnectSleepPage(emptyList(), "repeat"),
                    HealthConnectSleepPage(emptyList(), "repeat"),
                ),
            )

            assertThrows(IllegalStateException::class.java) {
                runBlocking {
                    HealthConnectSleepReader(source).readRecent(
                        now = Instant.parse("2026-12-08T00:00:00Z"),
                    )
                }
            }
        }
    }

    @Test
    fun preservesMissingOffsetsAndProviderProvenanceWithoutGuessing() = runBlocking {
        val record = HealthConnectSleepSession(
            sourceRecordId = "provider-session",
            startTime = Instant.parse("2026-12-01T22:30:00Z"),
            endTime = Instant.parse("2026-12-02T06:30:00Z"),
            startZoneOffsetSeconds = null,
            endZoneOffsetSeconds = null,
            dataOriginPackageName = "com.example.sleep",
        )
        val result = HealthConnectSleepReader(
            FakePageSource(listOf(HealthConnectSleepPage(listOf(record), null))),
        ).readRecent(now = Instant.parse("2026-12-08T00:00:00Z"))

        assertEquals(null, result.single().startZoneOffsetSeconds)
        assertEquals(null, result.single().endZoneOffsetSeconds)
        assertEquals("com.example.sleep", result.single().dataOriginPackageName)
    }

    @Test
    fun rejectsInvalidLookbackWindow() {
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking {
                HealthConnectSleepReader(FakePageSource(emptyList())).readRecent(days = 0)
            }
        }
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking {
                HealthConnectSleepReader(FakePageSource(emptyList())).readRecent(days = 91)
            }
        }
    }

    private fun session(id: String, start: Instant) = HealthConnectSleepSession(
        sourceRecordId = id,
        startTime = start,
        endTime = start.plusSeconds(8 * 60 * 60L),
        startZoneOffsetSeconds = 3_600,
        endZoneOffsetSeconds = 3_600,
        dataOriginPackageName = "test.health.provider",
    )

    private class FakePageSource(
        private val pages: List<HealthConnectSleepPage>,
    ) : HealthConnectSleepPageSource {
        val requestedTokens = mutableListOf<String?>()
        private var index = 0

        override suspend fun readPage(
            startTime: Instant,
            endTime: Instant,
            pageToken: String?,
        ): HealthConnectSleepPage {
            requestedTokens += pageToken
            return pages.getOrElse(index++) { HealthConnectSleepPage(emptyList(), null) }
        }
    }
}
