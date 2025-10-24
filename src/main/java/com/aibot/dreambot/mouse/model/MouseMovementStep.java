package com.aibot.dreambot.mouse.model;

import java.awt.Point;

/**
 * Represents a single micro movement from the human-like mouse model.
 */
public final class MouseMovementStep {

    private final Point point;
    private final long delayMs;

    public MouseMovementStep(Point point, long delayMs) {
        this.point = point;
        this.delayMs = delayMs;
    }

    public Point getPoint() {
        return point;
    }

    public long getDelayMs() {
        return delayMs;
    }
}

