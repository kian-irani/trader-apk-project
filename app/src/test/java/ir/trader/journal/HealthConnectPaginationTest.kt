package ir.trader.journal

import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import kotlinx.coroutines.TimeoutCancellationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class HealthConnectPaginationTest {
    @Test
    fun readsAllPagesBeyondTheFirstHundredRecords() = runBlocking {
        val requestedTokens = mutableListOf<String?>()
        val records = HealthConnectPagination.readAllPages<Int> { token ->
            requestedTokens += token
            when (token) {
                null -> HealthConnectPagination.Page((1..100).toList(), "page-2")
                "page-2" -> HealthConnectPagination.Page((101..200).toList(), "page-3")
                "page-3" -> HealthConnectPagination.Page((201..250).toList(), null)
                else -> error("Unexpected token")
            }
        }

        assertEquals(250, records.size)
        assertEquals(listOf(null, "page-2", "page-3"), requestedTokens)
        assertEquals(1, records.first())
        assertEquals(250, records.last())
    }

    @Test
    fun treatsAnEmptyPageTokenAsEndOfPagination() = runBlocking {
        var calls = 0
        val records = HealthConnectPagination.readAllPages<Int> {
            calls++
            HealthConnectPagination.Page(listOf(1, 2), "")
        }
        assertEquals(listOf(1, 2), records)
        assertEquals(1, calls)
    }

    @Test
    fun rejectsRepeatedPageTokensInsteadOfLooping() = runBlocking {
        try {
            HealthConnectPagination.readAllPages<Int> {
                HealthConnectPagination.Page(listOf(1), "repeat")
            }
            fail("Expected repeated-token failure")
        } catch (error: IllegalStateException) {
            assertTrue(error.message!!.contains("repeated"))
        }
    }

    @Test
    fun failsWhenThePageLimitWouldTruncateResults() = runBlocking {
        try {
            HealthConnectPagination.readAllPages<Int>(maxPages = 2) { token ->
                HealthConnectPagination.Page(listOf(1), if (token == null) "p2" else "p3")
            }
            fail("Expected page-limit failure")
        } catch (error: IllegalStateException) {
            assertTrue(error.message!!.contains("page limit"))
        }
    }

    @Test
    fun failsWhenTheRecordLimitWouldTruncateResults() = runBlocking {
        try {
            HealthConnectPagination.readAllPages<Int>(maxRecords = 2) {
                HealthConnectPagination.Page(listOf(1, 2, 3), null)
            }
            fail("Expected record-limit failure")
        } catch (error: IllegalStateException) {
            assertTrue(error.message!!.contains("record limit"))
        }
    }

    @Test
    fun propagatesAMidPaginationFailureWithoutReturningPartialRecords() = runBlocking {
        try {
            HealthConnectPagination.readAllPages<Int> { token ->
                if (token == null) HealthConnectPagination.Page(listOf(1), "p2")
                else throw IllegalStateException("provider failure")
            }
            fail("Expected provider failure")
        } catch (error: IllegalStateException) {
            assertEquals("provider failure", error.message)
        }
    }

    @Test
    fun propagatesPermissionRevocationDuringPaginationWithoutPartialImport() = runBlocking {
        try {
            HealthConnectPagination.readAllPages<Int> { token ->
                if (token == null) HealthConnectPagination.Page(listOf(1), "second")
                else throw SecurityException("sleep permission revoked")
            }
            fail("Expected permission revocation failure")
        } catch (error: SecurityException) {
            assertEquals("sleep permission revoked", error.message)
        }
    }

    @Test
    fun supportsCancellationDuringPagination() = runBlocking {
        val job = launch {
            HealthConnectPagination.readAllPages<Int> { token ->
                if (token == null) HealthConnectPagination.Page(listOf(1), "p2")
                else awaitCancellation()
            }
        }
        yield()
        job.cancelAndJoin()
        assertTrue(job.isCancelled)
    }

    @Test
    fun timesOutInsteadOfWaitingIndefinitelyForAProviderPage() = runBlocking {
        try {
            HealthConnectPagination.readAllPages<Int>(timeoutMillis = 20) {
                delay(200)
                HealthConnectPagination.Page(listOf(1), null)
            }
            fail("Expected timeout")
        } catch (_: TimeoutCancellationException) {
            assertTrue(true)
        }
    }
}
