package com.aibot.dreambot.mouse;

import java.time.Instant;

/**
 * Container for a single raw mouse event decoded from the recorder log.
 * TODO Populate each field when parsing `mouse_log.log` lines.
 */
public class RawMouseEvent {

    // Timestamp captured in the log line.
    // TODO Assign using the parsed timestamp tokens.
    private Instant timestamp;

    // X coordinate reported by the logger.
    // TODO Map this value to the intended DreamBot viewport space.
    private int x;

    // Y coordinate reported by the logger.
    // TODO Map this value to the intended DreamBot viewport space.
    private int y;

    // Marker describing the type of event (e.g., MOVE, PRESS, RELEASE, DELIMITER).
    // TODO Finalize event taxonomy based on observed log symbols.
    private String eventType;

    // Raw line content to aid in debugging or replays.
    // TODO Keep the original payload for traceability.
    private String rawPayload;
}
