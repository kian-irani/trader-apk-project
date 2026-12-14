package ir.trader.journal.ui.navigation

import androidx.navigation.compose.composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import ir.trader.journal.ui.personal.PersonalScreen
import ir.trader.journal.ui.trading.TradingScreen
import kotlinx.coroutines.launch
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import ir.trader.journal.data.TraderAppContainer

internal fun NavGraphBuilder.registerPersonalTradingRoutes(
    navController: NavHostController,
    container: TraderAppContainer,
    state: AppNavigationState,
) {
    run {
    val settings = state.settings
    val events = state.events
    val transactions = state.transactions

                composable(AppDestination.PERSONAL.route) {
                    PersonalScreen(
                        events = events.orEmpty(),
                        transactions = transactions.orEmpty(),
                        timezoneId = settings.timezoneId,
                        localeTag = settings.localeTag,
                        isLoading = events == null || transactions == null,
                        onSaveEvent = { event -> container.calendarEventRepository.save(event) },
                        onDeleteEvent = { id -> container.calendarEventRepository.delete(id) },
                        onSaveTransaction = { transaction -> container.financeRepository.save(transaction) },
                        onDeleteTransaction = { id -> container.financeRepository.delete(id) },
                    )
                }
    }

    run {
    val settings = state.settings
    val scope = state.scope
    val trades = state.trades
    val savedTradeFilters = state.savedTradeFilters
    val riskEvaluations = state.riskEvaluations
    val tradeSetups = state.tradeSetups
    val mt5Pending = state.mt5Pending
    val mt5Recent = state.mt5Recent
    val mt5CaptureWarning = state.mt5CaptureWarning

                composable(AppDestination.TRADING.route) {
                    val accountProfiles by container.tradingProfilesRepository
                        .observeAccounts(includeArchived = true)
                        .collectAsState(initial = emptyList())
                    val instrumentProfiles by container.tradingProfilesRepository
                        .observeInstruments(includeArchived = true)
                        .collectAsState(initial = emptyList())
                    TradingScreen(
                        trades = trades.orEmpty(),
                        riskEvaluations = riskEvaluations,
                        setups = tradeSetups,
                        accountProfiles = accountProfiles,
                        instrumentProfiles = instrumentProfiles,
                        onSaveAccountProfile = { profile ->
                            scope.launch { container.tradingProfilesRepository.saveAccount(profile) }
                        },
                        onArchiveAccountProfile = { profileId ->
                            scope.launch { container.tradingProfilesRepository.archiveAccount(profileId) }
                        },
                        onSaveInstrumentProfile = { profile ->
                            scope.launch { container.tradingProfilesRepository.saveInstrument(profile) }
                        },
                        onArchiveInstrumentProfile = { profileId ->
                            scope.launch { container.tradingProfilesRepository.archiveInstrument(profileId) }
                        },
                        localeTag = settings.localeTag,
                        timezoneId = settings.timezoneId,
                        savedFilters = savedTradeFilters,
                        onSaveFilter = { filter -> container.savedTradeFiltersRepository.save(filter) },
                        onDeleteFilter = { filterId -> container.savedTradeFiltersRepository.delete(filterId) },
                        onSaveSetup = { setup -> scope.launch { container.tradeSetupRepository.saveSetup(setup) } },
                        onArchiveSetup = { setupId -> scope.launch { container.tradeSetupRepository.archiveSetup(setupId) } },
                        pendingNotifications = mt5Pending,
                        recentReviewedNotifications = mt5Recent.filter { it.reviewed },
                        mt5CaptureWarning = mt5CaptureWarning,
                        primarySymbol = settings.primarySymbol,
                        isLoading = trades == null,
                        onSaveTrade = { trade -> scope.launch { container.tradeRepository.saveTrade(trade) } },
                        onSaveReview = { trade -> container.tradeRepository.saveTrade(trade) },
                        observeTradeAttachments = container.tradeAttachmentRepository::observeForTrade,
                        resolveTradeAttachmentFile = container.tradeAttachmentRepository::fileFor,
                        onAddTradeAttachments = { tradeId, uris ->
                            container.tradeAttachmentRepository.addFromUris(tradeId, uris)
                        },
                        onDeleteTradeAttachment = { attachmentId ->
                            container.tradeAttachmentRepository.delete(attachmentId)
                        },
                        onDeleteTrade = { id -> scope.launch { container.tradeRepository.deleteTrade(id) } },
                        onReviewNotification = { id -> scope.launch {
                            if (container.mt5NotificationInboxRepository.markReviewed(id)) {
                                container.mt5CaptureStatusRepository.clearWarning()
                            }
                        } },
                        onDiscardNotification = { id -> scope.launch {
                            if (container.mt5NotificationInboxRepository.discard(id)) {
                                container.mt5CaptureStatusRepository.clearWarning()
                            }
                        } },
                        onEditNotification = { id, event -> scope.launch { container.mt5NotificationInboxRepository.editPending(id, event) } },
                        onImportAsOpenTrade = { id -> scope.launch {
                            if (container.mt5NotificationImportRepository.importAsNewOpenTrade(id) != null) {
                                container.mt5CaptureStatusRepository.clearWarning()
                            }
                        } },
                        onImportAsCloseTrade = { id, tradeId -> scope.launch {
                            if (container.mt5NotificationImportRepository.applyAsCloseToExistingTrade(id, tradeId)) {
                                container.mt5CaptureStatusRepository.clearWarning()
                            }
                        } },
                        onUndoAutoApply = { id -> scope.launch {
                            container.mt5NotificationImportRepository.undoAutoApply(id)
                        } },
                        onClearReviewedHistory = { scope.launch { container.mt5NotificationInboxRepository.clearReviewedHistory() } },
                        onDismissMt5CaptureWarning = { scope.launch { container.mt5CaptureStatusRepository.clearWarning() } },
                        showSessionClock = true,
                        brokerUtcOffsetHours = settings.brokerUtcOffsetHours,
                    )
                }
    }
}
