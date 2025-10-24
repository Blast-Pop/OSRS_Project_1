package com.aibot.dreambot.world;

import java.util.Objects;

/**
 * Represents a single inventory slot entry for the local player.
 */
public final class InventoryItemSnapshot {

    private final int slotIndex;
    private final String name;
    private final int id;
    private final int quantity;
    private final boolean stackable;
    private final boolean noted;

    public InventoryItemSnapshot(int slotIndex, String name, int id, int quantity, boolean stackable, boolean noted) {
        this.slotIndex = slotIndex;
        this.name = name;
        this.id = id;
        this.quantity = quantity;
        this.stackable = stackable;
        this.noted = noted;
    }

    public int getSlotIndex() {
        return slotIndex;
    }

    public String getName() {
        return name;
    }

    public int getId() {
        return id;
    }

    public int getQuantity() {
        return quantity;
    }

    public boolean isStackable() {
        return stackable;
    }

    public boolean isNoted() {
        return noted;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof InventoryItemSnapshot)) {
            return false;
        }
        InventoryItemSnapshot that = (InventoryItemSnapshot) o;
        return slotIndex == that.slotIndex && id == that.id && quantity == that.quantity
                && stackable == that.stackable && noted == that.noted && Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(slotIndex, name, id, quantity, stackable, noted);
    }

    @Override
    public String toString() {
        return "InventoryItemSnapshot{" +
                "slotIndex=" + slotIndex +
                ", name='" + name + '\'' +
                ", id=" + id +
                ", quantity=" + quantity +
                ", stackable=" + stackable +
                ", noted=" + noted +
                '}';
    }
}
