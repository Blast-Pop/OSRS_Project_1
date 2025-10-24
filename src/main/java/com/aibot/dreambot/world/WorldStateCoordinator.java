package com.aibot.dreambot.world;

import java.util.Objects;

/**
 * Coordinates world observation, player tracking, and inventory awareness.
 */
public class WorldStateCoordinator {

    private GameWorldObserver worldObserver = new GameWorldObserver();
    private PlayerPositionTracker positionTracker = new PlayerPositionTracker();
    private InventoryTracker inventoryTracker = new InventoryTracker();
    private EquipmentTracker equipmentTracker = new EquipmentTracker();

    /**
     * Refresh all perceivable aspects of the world and player state.
     */
    public void refreshAll() {
        if (worldObserver != null) {
            worldObserver.scanGameObjects();
            worldObserver.scanPlayers();
            worldObserver.scanNpcs();
        }
        if (positionTracker != null) {
            positionTracker.refreshPosition();
        }
        if (inventoryTracker != null) {
            inventoryTracker.refreshInventory();
        }
        if (equipmentTracker != null) {
            equipmentTracker.refreshEquipment();
        }
    }

    public GameWorldObserver getWorldObserver() {
        return worldObserver;
    }

    public void setWorldObserver(GameWorldObserver worldObserver) {
        this.worldObserver = Objects.requireNonNull(worldObserver, "worldObserver");
    }

    public PlayerPositionTracker getPositionTracker() {
        return positionTracker;
    }

    public void setPositionTracker(PlayerPositionTracker positionTracker) {
        this.positionTracker = Objects.requireNonNull(positionTracker, "positionTracker");
    }

    public InventoryTracker getInventoryTracker() {
        return inventoryTracker;
    }

    public void setInventoryTracker(InventoryTracker inventoryTracker) {
        this.inventoryTracker = Objects.requireNonNull(inventoryTracker, "inventoryTracker");
    }

    public EquipmentTracker getEquipmentTracker() {
        return equipmentTracker;
    }

    public void setEquipmentTracker(EquipmentTracker equipmentTracker) {
        this.equipmentTracker = Objects.requireNonNull(equipmentTracker, "equipmentTracker");
    }

    /**
     * Reset all sub-components between sessions.
     */
    public void reset() {
        if (worldObserver != null) {
            worldObserver.reset();
        }
        if (positionTracker != null) {
            positionTracker.reset();
        }
        if (inventoryTracker != null) {
            inventoryTracker.reset();
        }
        if (equipmentTracker != null) {
            equipmentTracker.reset();
        }
    }
}
