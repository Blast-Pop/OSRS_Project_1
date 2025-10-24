package com.aibot.dreambot.world;

import java.util.Objects;

/**
 * Represents a single equipment slot for the local player.
 */
public final class EquipmentSlotSnapshot {

    private final String slotName;
    private final String itemName;
    private final int itemId;
    private final int quantity;
    private final boolean empty;

    public EquipmentSlotSnapshot(String slotName, String itemName, int itemId, int quantity, boolean empty) {
        this.slotName = slotName;
        this.itemName = itemName;
        this.itemId = itemId;
        this.quantity = quantity;
        this.empty = empty;
    }

    public String getSlotName() {
        return slotName;
    }

    public String getItemName() {
        return itemName;
    }

    public int getItemId() {
        return itemId;
    }

    public int getQuantity() {
        return quantity;
    }

    public boolean isEmpty() {
        return empty;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof EquipmentSlotSnapshot)) {
            return false;
        }
        EquipmentSlotSnapshot that = (EquipmentSlotSnapshot) o;
        return itemId == that.itemId && quantity == that.quantity && empty == that.empty
                && Objects.equals(slotName, that.slotName)
                && Objects.equals(itemName, that.itemName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(slotName, itemName, itemId, quantity, empty);
    }

    @Override
    public String toString() {
        return "EquipmentSlotSnapshot{" +
                "slotName='" + slotName + '\'' +
                ", itemName='" + itemName + '\'' +
                ", itemId=" + itemId +
                ", quantity=" + quantity +
                ", empty=" + empty +
                '}';
    }
}
