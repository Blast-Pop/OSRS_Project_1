
package com.aibot.dreambot.mouse;

import java.time.Instant;
import java.util.Objects;

/**
 * Container for a single raw mouse event decoded from the recorder log.
 */
public final class RawMouseEvent {

    public enum EventType {
        MOVE,
        PRESS,
        RELEASE,
        DELIMITER,
        UNKNOWN
    }

    private final Instant timestamp;
    private final int x;
    private final int y;
    private final EventType eventType;
    private final String rawPayload;

    public RawMouseEvent(Instant timestamp, int x, int y, EventType eventType, String rawPayload) {
        this.timestamp = Objects.requireNonNull(timestamp, "timestamp");
        this.x = x;
        this.y = y;
        this.eventType = Objects.requireNonNull(eventType, "eventType");
        this.rawPayload = rawPayload;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public EventType getEventType() {
        return eventType;
    }

    public String getRawPayload() {
        return rawPayload;
    }
}
