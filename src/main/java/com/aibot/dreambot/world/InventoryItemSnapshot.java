package com.aibot.dreambot.world;

/**
 * Represents a single inventory slot entry for the local player.
 * TODO Populate using DreamBot's Inventory API responses.
 */
public class InventoryItemSnapshot {

    // Slot index within the inventory container.
    // TODO Assign the slot number returned by the API.
    private int slotIndex;

    // Display name of the item.
    // TODO Assign from the item's metadata.
    private String name;

    // Internal DreamBot item ID.
    // TODO Capture from the item's `getID()` method.
    private int id;

    // Stack amount if the item is stackable.
    // TODO Extract from the item's quantity property.
    private int quantity;
}
