package cat.taskflow;

import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RequestBudgetTest {
    @Test void rejectsAfterLimitAndResets() {
        var clock = new AtomicLong();
        var budget = new RequestBudget(2, 10, clock::get);
        assertEquals(0, budget.acquire());
        assertEquals(0, budget.acquire());
        assertEquals(10, budget.acquire());
        clock.set(10_000_000_000L);
        assertEquals(0, budget.acquire());
    }

    @Test void roundsRetryAndDoesNotExceedQuota() {
        var clock = new AtomicLong(100);
        var budget = new RequestBudget(1, 2, clock::get);
        assertEquals(0, budget.acquire());
        clock.addAndGet(1_500_000_000L);
        assertEquals(1, budget.acquire());
        assertEquals(1, budget.acquire());
        clock.addAndGet(500_000_000L);
        assertEquals(0, budget.acquire());
    }

    @Test void concurrentRequestsRespectLimit() {
        var budget = new RequestBudget(20, 30, () -> 0L);
        long accepted = IntStream.range(0, 100).parallel().filter(i -> budget.acquire() == 0).count();
        assertEquals(20, accepted);
    }

    @Test void rejectsInvalidSettings() {
        assertThrows(IllegalArgumentException.class, () -> new RequestBudget(0, 1));
        assertThrows(IllegalArgumentException.class, () -> new RequestBudget(1, 0));
    }
}
