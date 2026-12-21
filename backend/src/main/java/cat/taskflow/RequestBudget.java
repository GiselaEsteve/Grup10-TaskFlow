package cat.taskflow;

import java.util.concurrent.TimeUnit;
import java.util.function.LongSupplier;

/** Finestra fixa, compartida per procés i amb memòria constant. */
final class RequestBudget {
    private final int limit;
    private final long windowNanos;
    private final LongSupplier clock;
    private long started;
    private int used;
    private boolean initialized;

    RequestBudget(int limit, int seconds) {
        this(limit, seconds, System::nanoTime);
    }

    RequestBudget(int limit, int seconds, LongSupplier clock) {
        if (limit < 1 || seconds < 1) throw new IllegalArgumentException("Invalid budget");
        this.limit = limit;
        this.windowNanos = TimeUnit.SECONDS.toNanos(seconds);
        this.clock = clock;
    }

    /** 0 = acceptat; altrament segons fins a poder tornar a provar. */
    synchronized long acquire() {
        long now = clock.getAsLong();
        if (!initialized || now - started >= windowNanos) {
            started = now;
            used = 0;
            initialized = true;
        }
        if (used < limit) {
            used++;
            return 0;
        }
        long remaining = windowNanos - (now - started);
        return (remaining + 999_999_999L) / 1_000_000_000L;
    }
}
