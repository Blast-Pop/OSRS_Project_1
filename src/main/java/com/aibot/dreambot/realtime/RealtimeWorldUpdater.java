package com.aibot.dreambot.realtime;

import com.aibot.dreambot.world.WorldStateCoordinator;

import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Keeps world perception data fresh by polling DreamBot at a configurable cadence.
 */
public class RealtimeWorldUpdater {

    private static final long DEFAULT_REFRESH_INTERVAL_MS = 400L;

    private WorldStateCoordinator worldStateCoordinator;
    private long minRefreshIntervalMs = DEFAULT_REFRESH_INTERVAL_MS;
    private long maxRefreshIntervalMs = DEFAULT_REFRESH_INTERVAL_MS + 250L;
    private long currentIntervalMs = DEFAULT_REFRESH_INTERVAL_MS;
    private long lastRefreshTimestamp = 0L;

    /**
     * Configure the world state coordinator dependency.
     */
    public void setWorldStateCoordinator(WorldStateCoordinator coordinator) {
        this.worldStateCoordinator = Objects.requireNonNull(coordinator, "coordinator");
    }

    /**
     * Adjust the refresh cadence for world perception updates using a fixed interval.
     */
    public void setRefreshInterval(long intervalMs) {
        if (intervalMs <= 0) {
            throw new IllegalArgumentException("intervalMs must be positive");
        }
        setRefreshIntervalRange(intervalMs, intervalMs);
    }

    /**
     * Adjust the refresh cadence by providing a human-like random interval range.
     */
    public void setRefreshIntervalRange(long minIntervalMs, long maxIntervalMs) {
        if (minIntervalMs <= 0 || maxIntervalMs <= 0) {
            throw new IllegalArgumentException("intervals must be positive");
        }
        if (minIntervalMs > maxIntervalMs) {
            throw new IllegalArgumentException("minIntervalMs cannot exceed maxIntervalMs");
        }
        this.minRefreshIntervalMs = minIntervalMs;
        this.maxRefreshIntervalMs = maxIntervalMs;
        this.currentIntervalMs = randomInterval();
    }

    /**
     * Execute a single refresh cycle if the interval has elapsed.
     */
    public void tick() {
        if (worldStateCoordinator == null) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastRefreshTimestamp >= currentIntervalMs) {
            worldStateCoordinator.refreshAll();
            lastRefreshTimestamp = now;
            currentIntervalMs = randomInterval();
        }
    }

    /**
     * Reset update timing and clear any accumulated drift.
     */
    public void reset() {
        lastRefreshTimestamp = 0L;
        currentIntervalMs = randomInterval();
    }

    private long randomInterval() {
        if (minRefreshIntervalMs == maxRefreshIntervalMs) {
            return minRefreshIntervalMs;
        }
        return ThreadLocalRandom.current()
                .nextLong(minRefreshIntervalMs, maxRefreshIntervalMs + 1);
    }
}
