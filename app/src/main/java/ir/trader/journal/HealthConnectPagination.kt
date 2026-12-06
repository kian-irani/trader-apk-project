package ir.trader.journal

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

/**
 * Reads every page atomically: callers receive records only after pagination completes.
 * A repeated token, page/record cap, or timeout fails the operation instead of returning
 * a silently truncated result.
 */
internal object HealthConnectPagination {
    data class Page<T>(val records: List<T>, val nextPageToken: String?)

    const val PAGE_SIZE = 100
    const val MAX_PAGES = 20
    const val MAX_RECORDS = PAGE_SIZE * MAX_PAGES
    const val TIMEOUT_MILLIS = 60_000L

    suspend fun <T> readAllPages(
        pageSize: Int = PAGE_SIZE,
        maxPages: Int = MAX_PAGES,
        maxRecords: Int = MAX_RECORDS,
        timeoutMillis: Long = TIMEOUT_MILLIS,
        readPage: suspend (String?) -> Page<T>
    ): List<T> {
        require(pageSize > 0 && maxPages > 0 && maxRecords > 0 && timeoutMillis > 0)
        return withTimeout(timeoutMillis) {
            val result = ArrayList<T>()
            val seenTokens = HashSet<String>()
            var token: String? = null
            var pagesRead = 0

            while (true) {
                currentCoroutineContext().ensureActive()
                if (pagesRead >= maxPages) {
                    throw IllegalStateException("Health Connect page limit exceeded")
                }

                val page = readPage(token)
                pagesRead++
                if (page.records.size > maxRecords - result.size) {
                    throw IllegalStateException("Health Connect record limit exceeded")
                }
                result.addAll(page.records)

                val nextToken = page.nextPageToken?.takeIf { it.isNotEmpty() }
                    ?: return@withTimeout result
                if (!seenTokens.add(nextToken)) {
                    throw IllegalStateException("Health Connect returned a repeated page token")
                }
                token = nextToken
            }
            @Suppress("UNREACHABLE_CODE")
            result
        }
    }
}
