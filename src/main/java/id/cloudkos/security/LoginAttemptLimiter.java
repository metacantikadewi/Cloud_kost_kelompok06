package id.cloudkos.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Membatasi percobaan masuk berulang tanpa menyimpan data ke basis data. */
public final class LoginAttemptLimiter {
    private final int maximumFailures;
    private final Duration lockDuration;
    private final Clock clock;
    private final Map<String, FailureState> failures = new HashMap<>();

    public LoginAttemptLimiter(int maximumFailures, Duration lockDuration) {
        this(maximumFailures, lockDuration, Clock.systemUTC());
    }

    LoginAttemptLimiter(int maximumFailures, Duration lockDuration, Clock clock) {
        if (maximumFailures < 1 || lockDuration.isNegative() || lockDuration.isZero()) {
            throw new IllegalArgumentException("Batas percobaan masuk tidak valid.");
        }
        this.maximumFailures = maximumFailures;
        this.lockDuration = lockDuration;
        this.clock = clock;
    }

    public synchronized boolean isLocked(String username) {
        FailureState state = failures.get(normalize(username));
        if (state == null || state.lockedUntil() == null) {
            return false;
        }
        if (!clock.instant().isBefore(state.lockedUntil())) {
            failures.remove(normalize(username));
            return false;
        }
        return true;
    }

    public synchronized void recordFailure(String username) {
        String key = normalize(username);
        FailureState current = failures.get(key);
        int count = current == null ? 1 : current.count() + 1;
        Instant lockedUntil = count >= maximumFailures
                ? clock.instant().plus(lockDuration)
                : null;
        failures.put(key, new FailureState(count, lockedUntil));
    }

    public synchronized void recordSuccess(String username) {
        failures.remove(normalize(username));
    }

    private static String normalize(String username) {
        return username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
    }

    private record FailureState(int count, Instant lockedUntil) {
    }
}
