package ir.trader.journal.data.repository

import ir.trader.journal.data.local.CalendarEventDao
import ir.trader.journal.data.local.CalendarEventEntity
import ir.trader.journal.data.local.FinanceTransactionDao
import ir.trader.journal.data.local.FinanceTransactionEntity
import ir.trader.journal.domain.model.CalendarEvent
import ir.trader.journal.domain.model.FinanceKind
import ir.trader.journal.domain.model.FinanceTransaction
import ir.trader.journal.domain.repository.CalendarEventRepository
import ir.trader.journal.domain.repository.FinanceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomCalendarEventRepository(private val dao: CalendarEventDao) : CalendarEventRepository {
    override fun observeBetween(startEpochMillis: Long, endEpochMillis: Long): Flow<List<CalendarEvent>> {
        require(startEpochMillis < endEpochMillis)
        return dao.observeBetween(startEpochMillis, endEpochMillis).map { rows ->
            rows.map { CalendarEvent(it.id, it.title, it.description, it.startsAtEpochMillis, it.endsAtEpochMillis,
                it.location, it.reminderMinutesBefore, it.createdAtEpochMillis, it.updatedAtEpochMillis) }
        }
    }

    override suspend fun save(event: CalendarEvent) {
        dao.upsert(CalendarEventEntity(event.id, event.title, event.description, event.startsAtEpochMillis,
            event.endsAtEpochMillis, event.location, event.reminderMinutesBefore, event.createdAtEpochMillis,
            event.updatedAtEpochMillis))
    }

    override suspend fun delete(eventId: String) {
        require(eventId.isNotBlank())
        dao.delete(eventId)
    }
}

class RoomFinanceRepository(private val dao: FinanceTransactionDao) : FinanceRepository {
    override fun observeBetween(startEpochMillis: Long, endEpochMillis: Long): Flow<List<FinanceTransaction>> {
        require(startEpochMillis < endEpochMillis)
        return dao.observeBetween(startEpochMillis, endEpochMillis).map { rows ->
            rows.map { FinanceTransaction(it.id, FinanceKind.valueOf(it.kind), it.amountMinor, it.currencyCode,
                it.category, it.occurredAtEpochMillis, it.note, it.createdAtEpochMillis, it.updatedAtEpochMillis) }
        }
    }

    override suspend fun save(transaction: FinanceTransaction) {
        dao.upsert(FinanceTransactionEntity(transaction.id, transaction.kind.name, transaction.amountMinor,
            transaction.currencyCode, transaction.category, transaction.occurredAtEpochMillis, transaction.note,
            transaction.createdAtEpochMillis, transaction.updatedAtEpochMillis))
    }

    override suspend fun delete(transactionId: String) {
        require(transactionId.isNotBlank())
        dao.delete(transactionId)
    }
}
