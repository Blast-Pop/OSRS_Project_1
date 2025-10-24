package com.aibot.dreambot.world;

/**
 * Immutable-like container describing a single game object detected in the scene.
 * TODO Populate fields when querying DreamBot's game object API.
 */
public class GameObjectSnapshot {

    // Display name as exposed by the DreamBot API.
    // TODO Assign using the object's `getName()` response.
    private String name;

    // Internal identifier for the game object.
    // TODO Capture the entity ID returned by DreamBot.
    private int id;

    // World coordinates (x, y, z) of the object.
    // TODO Store the object's world position when sampling.
    private int x;
    private int y;
    private int plane;

    // Indicates whether the object is currently interactable.
    // TODO Derive from DreamBot's metadata when available.
    private boolean interactable;
}
