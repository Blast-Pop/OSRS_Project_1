package com.aibot.dreambot.mouse;

import java.util.List;

/**
 * Represents a planned mouse trajectory ready for DreamBot execution.
 * TODO Define how points, timing offsets, and event metadata are stored.
 */
public class MouseTrajectory {

    // Ordered waypoints describing the path the mouse should follow.
    // TODO Decide between absolute screen points, relative offsets, or both.
    private List<MouseWaypoint> waypoints;

    // Optional identifier to trace back to the originating intention or target.
    // TODO Populate with contextual labels (e.g., widget action, object id).
    private String sourceTag;

    // Duration budget for the entire trajectory in milliseconds.
    // TODO Derive from aggregated waypoint timings.
    private long totalDurationMs;
}
