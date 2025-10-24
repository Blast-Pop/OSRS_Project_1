package com.aibot.dreambot.util;

import org.dreambot.api.utilities.Logger;

/**
 * Lightweight adapter around DreamBot's static logger that provides
 * familiar per-class logging semantics.
 */
public final class BotLogger {

    private final String tag;

    private BotLogger(String tag) {
        this.tag = tag;
    }

    public static BotLogger get(Class<?> type) {
        return new BotLogger(type.getSimpleName());
    }

    public void info(String message) {
        Logger.info(prefix(message));
    }

    public void warn(String message) {
        Logger.warn(prefix(message));
    }

    public void error(String message) {
        Logger.error(prefix(message));
    }

    public void error(String message, Throwable throwable) {
        Logger.error(prefix(message), throwable);
    }

    public void debug(String message) {
        Logger.debug(() -> prefix(message));
    }

    public void trace(String message) {
        Logger.debug(() -> prefix("[TRACE] " + message));
    }

    private String prefix(String message) {
        return "[" + tag + "] " + message;
    }
}

