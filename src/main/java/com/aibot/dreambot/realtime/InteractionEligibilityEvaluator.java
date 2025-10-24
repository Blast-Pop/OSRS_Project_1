package com.aibot.dreambot.realtime;

import com.aibot.dreambot.world.GameObjectSnapshot;
import com.aibot.dreambot.world.NpcSnapshot;
import com.aibot.dreambot.world.PlayerLocation;
import com.aibot.dreambot.world.PlayerSnapshot;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Determines which entities are currently interactable based on visibility and state.
 */
public class InteractionEligibilityEvaluator {

    private static final double DEFAULT_INTERACTION_RADIUS = 18.0;

    private PlayerLocation referenceLocation = null;
    private double maxDistance = DEFAULT_INTERACTION_RADIUS;

    public void setReferenceLocation(PlayerLocation referenceLocation) {
        this.referenceLocation = referenceLocation;
    }

    public void setMaxDistance(int maxDistance) {
        if (maxDistance <= 0) {
            throw new IllegalArgumentException("maxDistance must be positive");
        }
        this.maxDistance = maxDistance;
    }

    public List<GameObjectSnapshot> filterInteractableObjects(List<GameObjectSnapshot> visibleObjects) {
        if (visibleObjects == null || visibleObjects.isEmpty()) {
            return Collections.emptyList();
        }
        return visibleObjects.stream()
                .filter(Objects::nonNull)
                .filter(GameObjectSnapshot::isReachable)
                .filter(obj -> withinDistance(obj.getDistance(), obj.getPlane()))
                .collect(Collectors.toList());
    }

    public List<NpcSnapshot> filterInteractableNpcs(List<NpcSnapshot> visibleNpcs) {
        if (visibleNpcs == null || visibleNpcs.isEmpty()) {
            return Collections.emptyList();
        }
        return visibleNpcs.stream()
                .filter(Objects::nonNull)
                .filter(npc -> withinDistance(npc.getDistance(), npc.getPlane()))
                .filter(npc -> !npc.isInCombat() || npc.isTargetingLocalPlayer())
                .collect(Collectors.toList());
    }

    public List<PlayerSnapshot> filterInteractablePlayers(List<PlayerSnapshot> visiblePlayers) {
        if (visiblePlayers == null || visiblePlayers.isEmpty()) {
            return Collections.emptyList();
        }
        return visiblePlayers.stream()
                .filter(Objects::nonNull)
                .filter(player -> withinDistance(player.getDistance(), player.getPlane()))
                .filter(player -> !player.isInCombat())
                .collect(Collectors.toList());
    }

    private boolean withinDistance(double candidateDistance, int candidatePlane) {
        if (referenceLocation == null) {
            return candidateDistance <= maxDistance;
        }
        return referenceLocation.getPlane() == candidatePlane && candidateDistance <= maxDistance;
    }
}
