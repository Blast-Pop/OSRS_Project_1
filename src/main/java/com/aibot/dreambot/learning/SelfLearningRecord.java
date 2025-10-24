package com.aibot.dreambot.learning;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Immutable record of a single interaction outcome used for self-learning.
 */
public final class SelfLearningRecord {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_INSTANT;

    private final Instant timestamp;
    private final String category;
    private final String target;
    private final String action;
    private final boolean success;
    private final double score;
    private final String metadata;

    public SelfLearningRecord(Instant timestamp,
                              String category,
                              String target,
                              String action,
                              boolean success,
                              double score,
                              String metadata) {
        this.timestamp = Objects.requireNonNull(timestamp, "timestamp");
        this.category = sanitize(category);
        this.target = sanitize(target);
        this.action = sanitize(action);
        this.success = success;
        this.score = score;
        this.metadata = metadata == null ? "" : metadata.trim();
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public String getCategory() {
        return category;
    }

    public String getTarget() {
        return target;
    }

    public String getAction() {
        return action;
    }

    public boolean isSuccess() {
        return success;
    }

    public double getScore() {
        return score;
    }

    public String getMetadata() {
        return metadata;
    }

    public String toCsvLine() {
        return String.join(",",
                escape(FORMATTER.format(timestamp)),
                escape(category),
                escape(target),
                escape(action),
                Boolean.toString(success),
                Double.toString(score),
                escape(metadata));
    }

    public static SelfLearningRecord fromCsvLine(String line) {
        if (line == null || line.isEmpty()) {
            return null;
        }
        String[] parts = split(line);
        if (parts.length < 7) {
            return null;
        }
        Instant timestamp = Instant.parse(parts[0]);
        String category = unescape(parts[1]);
        String target = unescape(parts[2]);
        String action = unescape(parts[3]);
        boolean success = Boolean.parseBoolean(parts[4]);
        double score = parseDouble(parts[5]);
        String metadata = unescape(parts[6]);
        return new SelfLearningRecord(timestamp, category, target, action, success, score, metadata);
    }

    private static double parseDouble(String token) {
        try {
            return Double.parseDouble(token);
        } catch (NumberFormatException ex) {
            return 0.0;
        }
    }

    private static String sanitize(String value) {
        return value == null ? "" : value.trim();
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace(",", "\\,");
    }

    private static String unescape(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder builder = new StringBuilder(value.length());
        boolean escaping = false;
        for (char c : value.toCharArray()) {
            if (escaping) {
                builder.append(c);
                escaping = false;
            } else if (c == '\\') {
                escaping = true;
            } else {
                builder.append(c);
            }
        }
        return builder.toString();
    }

    private static String[] split(String line) {
        StringBuilder current = new StringBuilder();
        java.util.List<String> tokens = new java.util.ArrayList<>(7);
        boolean escaping = false;
        for (char c : line.toCharArray()) {
            if (escaping) {
                current.append(c);
                escaping = false;
                continue;
            }
            if (c == '\\') {
                escaping = true;
            } else if (c == ',') {
                tokens.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        tokens.add(current.toString());
        return tokens.toArray(new String[0]);
    }
}

