package com.aibot.dreambot.world;

import org.dreambot.api.methods.container.impl.equipment.Equipment;
import org.dreambot.api.methods.container.impl.equipment.EquipmentSlot;
import org.dreambot.api.wrappers.items.Item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Tracks the local player's equipped items across all equipment slots.
 */
public class EquipmentTracker {

    private final List<EquipmentSlotSnapshot> cachedSlots = new ArrayList<>();

    /**
     * Refresh the equipment snapshot from DreamBot.
     */
    public void refreshEquipment() {
        cachedSlots.clear();

        for (EquipmentSlot slot : EquipmentSlot.values()) {
            Item item = Equipment.getItemInSlot(slot);
            boolean empty = item == null || !item.isValid();
            String itemName = empty ? "" : sanitize(item.getName());
            int itemId = empty ? -1 : item.getID();
            int quantity = empty ? 0 : Math.max(1, item.getAmount());

            cachedSlots.add(new EquipmentSlotSnapshot(
                    slot.name(),
                    itemName,
                    itemId,
                    quantity,
                    empty));
        }
    }

    /**
     * Retrieve the cached equipment slots.
     */
    public List<EquipmentSlotSnapshot> getCachedSlots() {
        return Collections.unmodifiableList(cachedSlots);
    }

    /**
     * Attempt to locate a specific slot by name.
     */
    public Optional<EquipmentSlotSnapshot> findSlotByName(String slotName) {
        if (slotName == null || slotName.isEmpty()) {
            return Optional.empty();
        }
        String normalized = slotName.toLowerCase(Locale.ENGLISH);
        return cachedSlots.stream()
                .filter(slot -> slot.getSlotName().toLowerCase(Locale.ENGLISH).equals(normalized))
                .findFirst();
    }

    /**
     * Determine whether a specific item ID is currently equipped.
     */
    public boolean isItemEquipped(int itemId) {
        return cachedSlots.stream().anyMatch(slot -> slot.getItemId() == itemId && !slot.isEmpty());
    }

    /**
     * Reset the equipment tracker between runs.
     */
    public void reset() {
        cachedSlots.clear();
    }

    private String sanitize(String raw) {
        return raw == null ? "" : raw.trim();
    }
}

