package com.aibot.dreambot.world;

/**
 * Summary of a player entity detected in the local scene.
 * TODO Populate fields using DreamBot player interfaces.
 */
public class PlayerSnapshot {

    // Display name of the player.
    // TODO Assign using the player's `getName()` output.
    private String name;

    // World coordinates for the player's position.
    // TODO Extract from DreamBot's player location API.
    private int x;
    private int y;
    private int plane;

    // Whether the player is currently in combat or performing an animation.
    // TODO Determine suitable status flags from DreamBot data.
    private boolean inCombat;
}
