package com.aibot.dreambot.realtime;

import com.aibot.dreambot.world.GameObjectSnapshot;
import com.aibot.dreambot.world.NpcSnapshot;
import com.aibot.dreambot.world.PlayerSnapshot;

import java.util.List;

/**
 * Determines which entities are currently interactable based on visibility and state.
 * TODO Implement DreamBot specific heuristics and human-like constraints.
 */
public class InteractionEligibilityEvaluator {

    /**
     * Filter visible game objects down to interactable candidates.
     * TODO Check distances, screen bounds, and object states before flagging.
     */
    public List<GameObjectSnapshot> filterInteractableObjects(List<GameObjectSnapshot> visibleObjects) {
        // TODO Apply selection heuristics (proximity, pathing, hide/unhide).
        return visibleObjects;
    }

    /**
     * Filter visible NPCs to determine which can be interacted with right now.
     * TODO Incorporate combat states, crowding, and behavioral cooldowns.
     */
    public List<NpcSnapshot> filterInteractableNpcs(List<NpcSnapshot> visibleNpcs) {
        // TODO Apply heuristics that mimic human target selection.
        return visibleNpcs;
    }

    /**
     * Filter visible players for potential interactions (trade, follow, etc.).
     * TODO Decide which interactions are safe/human-like before returning results.
     */
    public List<PlayerSnapshot> filterInteractablePlayers(List<PlayerSnapshot> visiblePlayers) {
        // TODO Apply heuristics for player-based interactions.
        return visiblePlayers;
    }
}
