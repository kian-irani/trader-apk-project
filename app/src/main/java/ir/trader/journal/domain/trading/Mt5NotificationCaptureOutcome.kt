package ir.trader.journal.domain.trading

/** Outcome of a notification capture attempt after source, consent and payload validation. */
enum class Mt5NotificationCaptureOutcome {
    CAPTURED,
    DUPLICATE,
    QUEUE_FULL,
    REJECTED,
}

/** Persisted, user-visible warning for the most recent MT5 capture problem. */
enum class Mt5CaptureWarning {
    QUEUE_FULL,
    STORAGE_ERROR,
}
