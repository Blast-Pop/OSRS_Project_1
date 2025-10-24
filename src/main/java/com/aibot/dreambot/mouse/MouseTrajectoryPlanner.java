package com.aibot.dreambot.mouse;

import com.aibot.dreambot.mouse.model.MouseMovementModel;

import java.awt.Dimension;
import java.util.List;

/**
 * Learns mouse movement statistics from recorded human traces.
 */
public class MouseTrajectoryPlanner {

    private final MouseMovementModel movementModel = new MouseMovementModel();
    private Dimension viewportSize = new Dimension(0, 0);

    public void configureViewport(Dimension viewportSize) {
        if (viewportSize != null) {
            this.viewportSize = new Dimension(viewportSize);
        }
    }

    public void learnFromEvents(List<RawMouseEvent> rawEvents) {
        if (rawEvents == null || rawEvents.isEmpty()) {
            return;
        }

        movementModel.reset();

        RawMouseEvent previous = null;
        for (RawMouseEvent event : rawEvents) {
            if (event.getEventType() == RawMouseEvent.EventType.DELIMITER) {
                previous = null;
                continue;
            }
            if (previous != null) {
                long delta = java.time.Duration.between(previous.getTimestamp(), event.getTimestamp()).toMillis();
                double distance = pointDistance(previous, event);
                movementModel.recordSample(distance, delta);
            }
            previous = event;
        }
        movementModel.finalizeModel();
    }

    public MouseMovementModel getMovementModel() {
        return movementModel;
    }

    public void resetModel() {
        movementModel.reset();
    }

    public Dimension getViewportSize() {
        return new Dimension(viewportSize);
    }

    private double pointDistance(RawMouseEvent a, RawMouseEvent b) {
        double dx = clampX(b.getX()) - clampX(a.getX());
        double dy = clampY(b.getY()) - clampY(a.getY());
        return Math.hypot(dx, dy);
    }

    private int clampX(int x) {
        return Math.max(0, Math.min(x, Math.max(0, viewportSize.width - 1)));
    }

    private int clampY(int y) {
        return Math.max(0, Math.min(y, Math.max(0, viewportSize.height - 1)));
    }
}
