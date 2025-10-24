
package com.aibot.dreambot.mouse;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;

/**
 * High-level orchestrator that ties parsing, planning, and DreamBot execution together.
 */
public class MousePlaybackCoordinator {

    private MouseLogParser parser;
    private MouseTrajectoryPlanner planner;
    private DreamBotMouseAdapter mouseAdapter;

    public void setParser(MouseLogParser parser) {
        this.parser = Objects.requireNonNull(parser, "parser");
    }

    public void setPlanner(MouseTrajectoryPlanner planner) {
        this.planner = Objects.requireNonNull(planner, "planner");
        if (mouseAdapter != null) {
            mouseAdapter.attachPlanner(planner);
        }
    }

    public void setMouseAdapter(DreamBotMouseAdapter mouseAdapter) {
        this.mouseAdapter = Objects.requireNonNull(mouseAdapter, "mouseAdapter");
        if (planner != null) {
            this.mouseAdapter.attachPlanner(planner);
        }
    }

    public void learnFromLog(Path logFilePath) throws IOException {
        ensureConfigured();
        parser.parseLog(logFilePath);
        planner.learnFromEvents(parser.getParsedEvents());
    }

    public void synchronizeViewport() {
        if (mouseAdapter != null) {
            mouseAdapter.refreshViewportMetadata();
        }
    }

    public void reset() {
        if (parser != null) {
            parser.resetState();
        }
        if (planner != null) {
            planner.resetModel();
        }
        if (mouseAdapter != null) {
            mouseAdapter.resetState();
        }
    }

    private void ensureConfigured() {
        if (parser == null || planner == null || mouseAdapter == null) {
            throw new IllegalStateException("MousePlaybackCoordinator not fully configured.");
        }
    }
}
