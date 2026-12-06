package ua.kpi.webcarcrm.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

import org.junit.jupiter.api.Test;

import ua.kpi.webcarcrm.security.ratelimit.RateLimiter;

class RateLimiterTest {

    /** Clock whose time the test moves by hand. */
    private static final class MovableClock extends Clock {
        private Instant now = Instant.parse("2026-12-01T10:00:00Z");

        void advance(Duration d) {
            now = now.plus(d);
        }

        @Override
        public ZoneId getZone() {
            return ZoneId.of("UTC");
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }

    @Test
    void refusesAttemptsAboveTheLimitWithinTheWindowAndCountsKeysSeparately() {
        RateLimiter limiter = new RateLimiter(new MovableClock());
        for (int i = 0; i < 3; i++) {
            assertThat(limiter.tryAcquire("login-ip:1.2.3.4", 3, Duration.ofMinutes(1))).isTrue();
        }
        assertThat(limiter.tryAcquire("login-ip:1.2.3.4", 3, Duration.ofMinutes(1))).isFalse();
        assertThat(limiter.tryAcquire("login-ip:5.6.7.8", 3, Duration.ofMinutes(1))).isTrue();
    }

    @Test
    void allowsAttemptsAgainAfterTheWindowEnds() {
        MovableClock clock = new MovableClock();
        RateLimiter limiter = new RateLimiter(clock);
        limiter.tryAcquire("k", 1, Duration.ofMinutes(1));
        assertThat(limiter.tryAcquire("k", 1, Duration.ofMinutes(1))).isFalse();

        clock.advance(Duration.ofMinutes(1));
        assertThat(limiter.tryAcquire("k", 1, Duration.ofMinutes(1))).isTrue();
    }
}
