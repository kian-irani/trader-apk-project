package ir.trader.journal;

import org.junit.Test;
import static org.junit.Assert.*;

public class MtQueuePolicyTest {
    @Test public void queueAcceptsItemsBelowCapacity() {
        assertFalse(MtQueuePolicy.isFull(0));
        assertFalse(MtQueuePolicy.isFull(MtQueuePolicy.MAX_PENDING - 1));
    }

    @Test public void queueAppliesBackpressureAtCapacity() {
        assertTrue(MtQueuePolicy.isFull(MtQueuePolicy.MAX_PENDING));
        assertTrue(MtQueuePolicy.isFull(MtQueuePolicy.MAX_PENDING + 1));
    }

    @Test public void successfulCommitAcceptsEvent() {
        assertEquals(MtQueuePolicy.AppendResult.ADDED, MtQueuePolicy.fromCommit(true));
    }

    @Test public void failedCommitReturnsVisibleStorageFailureState() {
        assertEquals(MtQueuePolicy.AppendResult.STORAGE_FAILURE, MtQueuePolicy.fromCommit(false));
    }

    @Test public void queueCapacityIsExplicitAndBounded() {
        assertEquals(500, MtQueuePolicy.MAX_PENDING);
    }
}
