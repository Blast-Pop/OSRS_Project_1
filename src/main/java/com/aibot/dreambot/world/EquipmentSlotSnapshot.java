package com.aibot.dreambot.world;

/**
 * Represents a single equipment slot for the local player.
 * TODO Populate fields when querying DreamBot's Equipment API.
 */
public class EquipmentSlotSnapshot {

    // Name of the equipment slot (e.g., HEAD, CHEST, WEAPON).
    // TODO Align with DreamBot's enumeration of equipment slots.
    private String slotName;

    // Display name of the item occupying the slot, if any.
    // TODO Assign using the equipped item's metadata.
    private String itemName;

    // Internal DreamBot ID for the equipped item.
    // TODO Capture from the item's `getID()` output.
    private int itemId;

    // Stack quantity for the equipped item when applicable (e.g., bolts).
    // TODO Extract from the item data when available.
    private int quantity;
}
