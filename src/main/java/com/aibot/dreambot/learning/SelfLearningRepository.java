package com.aibot.dreambot.learning;

import com.aibot.dreambot.util.BotLogger;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.Objects;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Persists self-learning records to disk for later analysis and model training.
 */
public class SelfLearningRepository {

    private static final BotLogger LOG = BotLogger.get(SelfLearningRepository.class);

    private final Path baseDirectory;
    private final Lock lock = new ReentrantLock();
    private volatile boolean enabled = true;

    public SelfLearningRepository(Path baseDirectory) {
        Objects.requireNonNull(baseDirectory, "baseDirectory");
        this.baseDirectory = baseDirectory;
        this.enabled = ensureDirectoryExists();
        if (!enabled) {
            LOG.warn("Self-learning disabled because the directory could not be created.");
        }
    }

    public void logInteraction(String category,
                               String targetName,
                               String action,
                               boolean success,
                               double score,
                               String metadata) {
        if (!enabled) {
            return;
        }
        SelfLearningRecord record = new SelfLearningRecord(
                java.time.Instant.now(),
                category,
                targetName,
                action,
                success,
                score,
                metadata
        );
        appendRecord(record);
    }

    private void appendRecord(SelfLearningRecord record) {
        if (!enabled) {
            return;
        }
        lock.lock();
        try {
            Path file = fileFor(record.getCategory());
            try (Writer writer = Files.newBufferedWriter(
                    file,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND)) {
                writer.write(record.toCsvLine());
                writer.write(System.lineSeparator());
            }
        } catch (IOException ex) {
            LOG.error("Failed to write self-learning record " + record, ex);
            enabled = false;
        } finally {
            lock.unlock();
        }
    }

    private Path fileFor(String category) throws IOException {
        String safeCategory = (category == null || category.isEmpty()) ? "general" : sanitize(category);
        String fileName = safeCategory + "-" + LocalDate.now() + ".csv";
        Path file = baseDirectory.resolve(fileName);
        if (Files.notExists(file)) {
            try (Writer writer = Files.newBufferedWriter(
                    file,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND)) {
                writer.write(headerLine());
                writer.write(System.lineSeparator());
            }
        }
        return file;
    }

    private String headerLine() {
        return "timestamp,category,target,action,success,score,metadata";
    }

    private String sanitize(String raw) {
        return raw.replaceAll("[^a-zA-Z0-9_\\-]", "_").toLowerCase();
    }

    private boolean ensureDirectoryExists() {
        try {
            Files.createDirectories(baseDirectory);
            return true;
        } catch (IOException ex) {
            LOG.error("Unable to create self-learning directory " + baseDirectory, ex);
            return false;
        }
    }
}
