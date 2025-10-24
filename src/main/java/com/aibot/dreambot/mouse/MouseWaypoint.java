package com.aibot.dreambot.mouse;

/**
 * Encapsulates a single point in a planned mouse trajectory.
 * TODO Store coordinates, timing offsets, and button states as needed.
 */
public class MouseWaypoint {

    // X coordinate for the waypoint relative to the DreamBot viewport.
    // TODO Assign based on transformed raw event data.
    private int x;

    // Y coordinate for the waypoint relative to the DreamBot viewport.
    // TODO Assign based on transformed raw event data.
    private int y;

    // Milliseconds elapsed since the previous waypoint.
    // TODO Compute using sampling intervals extracted from the log.
    private long deltaMs;

    // Describes whether this waypoint triggers a click, release, or movement-only step.
    // TODO Capture the relevant button action if applicable.
    private String interactionType;
}
