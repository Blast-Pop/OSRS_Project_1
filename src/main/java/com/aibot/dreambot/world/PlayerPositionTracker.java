package com.aibot.dreambot.world;

/**
 * Tracks the local player's world position (x, y, plane) over time.
 * TODO Hook into DreamBot's client APIs to refresh location data.
 */
public class PlayerPositionTracker {

    // Most recent coordinate snapshot for the local player.
    // TODO Update this when {@link #refreshPosition()} runs.
    private PlayerLocation currentLocation;

    /**
     * Poll DreamBot for the local player's position and update the snapshot.
     * TODO Call the appropriate DreamBot API and store the results.
     */
    public void refreshPosition() {
        // TODO Implement position polling and snapshot updates.
    }

    /**
     * Retrieve the last known position of the local player.
     * TODO Decide whether to return a copy or a live reference.
     */
    public PlayerLocation getCurrentLocation() {
        // TODO Return the stored location snapshot.
        return currentLocation;
    }

    /**
     * Reset the tracker to its initial state.
     * TODO Clear cached data when the script stops or resets.
     */
    public void reset() {
        // TODO Clear currentLocation and any auxiliary data.
    }
}
