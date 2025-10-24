package com.aibot.dreambot.world;

import org.dreambot.api.methods.interactive.Players;
import org.dreambot.api.wrappers.interactive.Player;
import org.dreambot.api.methods.map.Tile;

/**
 * Tracks the local player's world position (x, y, plane) over time.
 */
public class PlayerPositionTracker {

    private PlayerLocation currentLocation;
    private long lastUpdateMillis;

    /**
     * Poll DreamBot for the local player's position and update the snapshot.
     */
    public void refreshPosition() {
        Player local = Players.getLocal();
        if (local == null) {
            return;
        }

        Tile tile = local.getTile();
        if (tile == null) {
            return;
        }

        currentLocation = PlayerLocation.of(tile.getX(), tile.getY(), tile.getZ());
        lastUpdateMillis = System.currentTimeMillis();
    }

    /**
     * Retrieve the last known position of the local player.
     */
    public PlayerLocation getCurrentLocation() {
        return currentLocation;
    }

    public long getLastUpdateMillis() {
        return lastUpdateMillis;
    }

    /**
     * Reset the tracker to its initial state.
     */
    public void reset() {
        currentLocation = null;
        lastUpdateMillis = 0L;
    }
}

