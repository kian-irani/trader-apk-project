package ir.trader.journal;

/** Queue backpressure policy: never evict a pending journal event to make room. */
final class MtQueuePolicy {
    static final int MAX_PENDING = 500;

    enum AppendResult {
        ADDED,
        DUPLICATE,
        QUEUE_FULL,
        STORAGE_FAILURE
    }

    private MtQueuePolicy() { }

    static boolean isFull(int pendingCount) {
        return pendingCount >= MAX_PENDING;
    }

    static AppendResult fromCommit(boolean committed) {
        return committed ? AppendResult.ADDED : AppendResult.STORAGE_FAILURE;
    }
}
