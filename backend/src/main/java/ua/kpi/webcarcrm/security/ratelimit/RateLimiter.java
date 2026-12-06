package ua.kpi.webcarcrm.security.ratelimit;

import java.time.Clock;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

/**
 * In-memory fixed-window counter: at most {@code limit} attempts per key within {@code window}.
 *
 * <p>Enough for a single backend instance. With several instances behind a balancer the
 * counters would have to move to a shared store (e.g. Redis).</p>
 */
@Component
public class RateLimiter {

    /** Above this many keys, expired windows are swept on the next call. */
    private static final int SWEEP_THRESHOLD = 10_000;

    private record Window(long startMillis, long windowMillis, int count) {
        boolean expired(long now) {
            return now - startMillis >= windowMillis;
        }
    }

    private final Map<String, Window> windows = new ConcurrentHashMap<>();
    private final Clock clock;

    public RateLimiter(Clock clock) {
        this.clock = clock;
    }

    /**
     * Counts an attempt for the key.
     *
     * @return {@code true} if the attempt is within the limit, {@code false} if it must be refused
     */
    public boolean tryAcquire(String key, int limit, Duration window) {
        long now = clock.millis();
        if (windows.size() > SWEEP_THRESHOLD) {
            windows.values().removeIf(w -> w.expired(now));
        }
        Window current = windows.compute(key, (k, w) -> w == null || w.expired(now)
                ? new Window(now, window.toMillis(), 1)
                : new Window(w.startMillis(), w.windowMillis(), w.count() + 1));
        return current.count() <= limit;
    }
}
