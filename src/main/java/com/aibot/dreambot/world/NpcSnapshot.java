package com.aibot.dreambot.world;

/**
 * Summary of an NPC entity detected in the scene.
 * TODO Populate fields following DreamBot's NPC interface contract.
 */
public class NpcSnapshot {

    // Display name of the NPC.
    // TODO Assign using the NPC's `getName()` output.
    private String name;

    // DreamBot internal identifier for this NPC.
    // TODO Capture the NPC ID from the API.
    private int id;

    // World coordinates for the NPC's position.
    // TODO Extract from DreamBot's NPC location data.
    private int x;
    private int y;
    private int plane;

    // Flag indicating whether the NPC is currently targeting the local player.
    // TODO Determine combat engagement state from DreamBot.
    private boolean targetingLocalPlayer;
}
