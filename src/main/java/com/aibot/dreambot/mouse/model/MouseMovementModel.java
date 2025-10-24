package com.aibot.dreambot.mouse.model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Learns micro movement statistics from recorded logs and can generate
 * human-like cursor paths towards a target.
 */
public class MouseMovementModel {

    private final List<Double> stepLengths = new ArrayList<>();
    private final List<Long> stepDurations = new ArrayList<>();

    private double meanStep = 12.0;
    private double stdStep = 2.0;
    private long meanDuration = 28L;
    private long stdDuration = 8L;
    private boolean frozen;

    private int viewportWidth = 765;
    private int viewportHeight = 503;

    public void setViewport(int width, int height) {
        this.viewportWidth = Math.max(1, width);
        this.viewportHeight = Math.max(1, height);
    }

    public void recordSample(double distance, long duration) {
        if (distance <= 0 || duration < 0 || frozen) {
            return;
        }
        stepLengths.add(distance);
        stepDurations.add(duration);
    }

    public void finalizeModel() {
        if (stepLengths.isEmpty()) {
            frozen = true;
            return;
        }
        meanStep = stepLengths.stream().mapToDouble(Double::doubleValue).average().orElse(meanStep);
        stdStep = Math.sqrt(stepLengths.stream()
                .mapToDouble(len -> Math.pow(len - meanStep, 2))
                .average()
                .orElse(stdStep * stdStep));

        meanDuration = (long) stepDurations.stream().mapToLong(Long::longValue).average().orElse(meanDuration);
        double durationVariance = stepDurations.stream()
                .mapToDouble(len -> Math.pow(len - meanDuration, 2))
                .average()
                .orElse(stdDuration * stdDuration);
        stdDuration = (long) Math.sqrt(durationVariance);
        frozen = true;
    }

    public List<MouseMovementStep> generatePath(Point start, Point target) {
        if (start == null || target == null) {
            return Collections.emptyList();
        }

        double totalDistance = start.distance(target);
        if (totalDistance < 1.0) {
            return Collections.singletonList(new MouseMovementStep(clamp(target), sampleDuration()));
        }

        int steps = Math.max(4, (int) Math.ceil(totalDistance / Math.max(1.0, meanStep)));
        List<MouseMovementStep> path = new ArrayList<>(steps);

        double dx = target.x - start.x;
        double dy = target.y - start.y;
        double angle = Math.atan2(dy, dx);

        double perpendicularAngle = angle + Math.PI / 2.0;
        double maxCurve = Math.min(10.0, totalDistance * 0.12);

        for (int i = 1; i <= steps; i++) {
            double fraction = (double) i / steps;

            double curveStrength = Math.max(-maxCurve, Math.min(maxCurve, sampleCurveStrength()));
            double curveOffset = curveStrength * Math.sin(fraction * Math.PI);

            double x = start.x + dx * fraction + Math.cos(perpendicularAngle) * curveOffset;
            double y = start.y + dy * fraction + Math.sin(perpendicularAngle) * curveOffset;

            x += sampleMinorJitter();
            y += sampleMinorJitter();

            path.add(new MouseMovementStep(
                    clamp(new Point((int) Math.round(x), (int) Math.round(y))),
                    sampleDuration()));
        }

        path.add(new MouseMovementStep(clamp(new Point(target)), sampleDuration() / 2));
        return path;
    }

    public boolean isReady() {
        return frozen && !stepLengths.isEmpty();
    }

    public void reset() {
        stepLengths.clear();
        stepDurations.clear();
        frozen = false;
    }

    private Point clamp(Point point) {
        int clampedX = Math.max(0, Math.min(point.x, viewportWidth - 1));
        int clampedY = Math.max(0, Math.min(point.y, viewportHeight - 1));
        return new Point(clampedX, clampedY);
    }

    private long sampleDuration() {
        long duration = (long) (ThreadLocalRandom.current().nextGaussian() * stdDuration + meanDuration);
        if (duration < 10L) {
            duration = ThreadLocalRandom.current().nextLong(10, 30);
        }
        return duration;
    }

    private double sampleCurveStrength() {
        double base = ThreadLocalRandom.current().nextGaussian() * (stdStep / 3.0) + meanStep / 3.0;
        return Math.max(-8.0, Math.min(8.0, base));
    }

    private double sampleMinorJitter() {
        return ThreadLocalRandom.current().nextDouble(-1.5, 1.5);
    }
}
