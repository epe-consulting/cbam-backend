package com.cbam.backend.common.ratelimit;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple in-memory per-key rate limiter.
 * Suitable for a single app instance; use Redis for multi-instance production.
 */
@Component
public class IpRateLimiter {

    private final ConcurrentHashMap<String, Instant> lastAllowedAt = new ConcurrentHashMap<>();

    /**
     * @return true if the request is allowed; false if it should be rejected
     */
    public boolean tryAcquire(String key, long windowSeconds) {
        Instant now = Instant.now();
        cleanup(now, windowSeconds * 2);

        while (true) {
            Instant previous = lastAllowedAt.get(key);
            if (previous != null && previous.plusSeconds(windowSeconds).isAfter(now)) {
                return false;
            }
            if (previous == null) {
                if (lastAllowedAt.putIfAbsent(key, now) == null) {
                    return true;
                }
            } else if (lastAllowedAt.replace(key, previous, now)) {
                return true;
            }
        }
    }

    public long retryAfterSeconds(String key, long windowSeconds) {
        Instant previous = lastAllowedAt.get(key);
        if (previous == null) {
            return 0;
        }
        long elapsed = Instant.now().getEpochSecond() - previous.getEpochSecond();
        long remaining = windowSeconds - elapsed;
        return Math.max(remaining, 1);
    }

    private void cleanup(Instant now, long maxAgeSeconds) {
        if (lastAllowedAt.size() < 500) {
            return;
        }
        Instant cutoff = now.minusSeconds(maxAgeSeconds);
        Iterator<Map.Entry<String, Instant>> it = lastAllowedAt.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Instant> entry = it.next();
            if (entry.getValue().isBefore(cutoff)) {
                it.remove();
            }
        }
    }
}
