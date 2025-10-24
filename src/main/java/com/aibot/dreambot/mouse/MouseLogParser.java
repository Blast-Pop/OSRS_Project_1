
package com.aibot.dreambot.mouse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Handles translation of the recorder log into structured {@code RawMouseEvent} entries.
 */
public class MouseLogParser {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);

    private final List<RawMouseEvent> cachedEvents = new ArrayList<>();

    public void parseLog(Path logFilePath) throws IOException {
        resetState();
        if (logFilePath == null) {
            return;
        }
        try (java.util.stream.Stream<String> lines = Files.lines(logFilePath)) {
            lines.forEach(this::parseLine);
        } catch (IOException ex) {
            resetState();
            throw ex;
        }
    }

    public void parseLine(String rawLine) {
        if (rawLine == null || rawLine.length() < 22) {
            return;
        }

        String timestampPart = rawLine.substring(0, 19);
        String payload = rawLine.substring(Math.min(rawLine.length(), 27)).trim();

        Instant timestamp = parseTimestamp(timestampPart);
        if (timestamp == null || payload.isEmpty()) {
            return;
        }

        if ("===".equals(payload)) {
            cachedEvents.add(new RawMouseEvent(timestamp, 0, 0, RawMouseEvent.EventType.DELIMITER, rawLine));
            return;
        }

        String[] tokens = payload.split("\\s+");
        if (tokens.length >= 2 && isInteger(tokens[0]) && isInteger(tokens[1])) {
            int x = Integer.parseInt(tokens[0]);
            int y = Integer.parseInt(tokens[1]);
            cachedEvents.add(new RawMouseEvent(timestamp, x, y, RawMouseEvent.EventType.MOVE, rawLine));
        }
    }

    public List<RawMouseEvent> getParsedEvents() {
        return Collections.unmodifiableList(cachedEvents);
    }

    public void resetState() {
        cachedEvents.clear();
    }

    private Instant parseTimestamp(String timestamp) {
        try {
            LocalDateTime localDateTime = LocalDateTime.parse(timestamp, FORMATTER);
            return localDateTime.atZone(ZoneId.systemDefault()).toInstant();
        } catch (Exception ignored) {
            return null;
        }
    }

    private boolean isInteger(String token) {
        try {
            Integer.parseInt(token);
            return true;
        } catch (NumberFormatException ex) {
            return false;
        }
    }
}
