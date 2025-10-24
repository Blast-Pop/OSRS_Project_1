package com.aibot.dreambot.realtime;

import com.aibot.dreambot.mouse.MouseTrajectoryPlanner;
import com.aibot.dreambot.world.GameObjectSnapshot;
import com.aibot.dreambot.world.InventoryTracker;
import com.aibot.dreambot.world.NpcSnapshot;
import com.aibot.dreambot.world.PlayerLocation;
import com.aibot.dreambot.world.PlayerPositionTracker;
import com.aibot.dreambot.world.PlayerSnapshot;
import com.aibot.dreambot.world.EquipmentTracker;
import com.aibot.dreambot.util.BotLogger;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Central brain that evaluates current world state and selects the next human-like action.
 */
public class HumanLikeDecisionEngine {

    private static final BotLogger LOG = BotLogger.get(HumanLikeDecisionEngine.class);

    private static final long TARGET_STICKINESS_MS = 1800L;
    private static final double DISTANCE_PENALTY_WEIGHT = 4.5;

    private static final String[] OBJECT_ACTION_PRIORITY = {
            "Open", "Search", "Climb", "Chop", "Chop down", "Cut", "Mine", "Talk-to", "Use", "Take", "Pick", "Pickup", "Collect"
    };
    private static final String[] NPC_ACTION_PRIORITY = {
            "Talk-to", "Trade", "Pickpocket", "Attack", "Use", "Steal-from"
    };
    private static final String[] PLAYER_ACTION_PRIORITY = {
            "Trade with", "Follow", "Duel with", "Req Assist", "Talk-to"
    };

    private final Random random = new Random();

    private MouseTrajectoryPlanner trajectoryPlanner;
    private PlayerPositionTracker positionTracker;
    private InventoryTracker inventoryTracker;
    private EquipmentTracker equipmentTracker;
    private Supplier<Boolean> inventoryReadyCheck = () -> true;

    private long lastObjectIndex = -1;
    private long lastNpcIndex = -1;
    private long lastPlayerIndex = -1;
    private long lastObjectDecision = 0L;
    private long lastNpcDecision = 0L;
    private long lastPlayerDecision = 0L;
    private double lastObjectScore = Double.NaN;
    private double lastNpcScore = Double.NaN;
    private double lastPlayerScore = Double.NaN;

    public void setTrajectoryPlanner(MouseTrajectoryPlanner trajectoryPlanner) {
        this.trajectoryPlanner = Objects.requireNonNull(trajectoryPlanner, "trajectoryPlanner");
    }

    public void setPositionTracker(PlayerPositionTracker positionTracker) {
        this.positionTracker = Objects.requireNonNull(positionTracker, "positionTracker");
    }

    public void setInventoryTracker(InventoryTracker inventoryTracker) {
        this.inventoryTracker = Objects.requireNonNull(inventoryTracker, "inventoryTracker");
    }

    public void setEquipmentTracker(EquipmentTracker equipmentTracker) {
        this.equipmentTracker = Objects.requireNonNull(equipmentTracker, "equipmentTracker");
    }

    public void setInventoryReadyCheck(Supplier<Boolean> inventoryReadyCheck) {
        this.inventoryReadyCheck = Objects.requireNonNull(inventoryReadyCheck, "inventoryReadyCheck");
    }

    public GameObjectSnapshot chooseObjectTarget(List<GameObjectSnapshot> objects) {
        lastObjectScore = Double.NaN;
        if (objects == null || objects.isEmpty()) {
            return null;
        }
        if (!inventoryReadyCheck.get()) {
            LOG.trace("Inventory not ready, skipping object interaction.");
            return null;
        }
        GameObjectSnapshot sticky = reuseIfFresh(objects, lastObjectIndex, lastObjectDecision, GameObjectSnapshot::getIndex);
        if (sticky != null) {
            lastObjectScore = scoreGameObject(sticky);
            lastObjectDecision = System.currentTimeMillis();
            return sticky;
        }
        double bestScore = Double.NEGATIVE_INFINITY;
        GameObjectSnapshot best = null;
        for (GameObjectSnapshot candidate : objects) {
            if (candidate == null) {
                continue;
            }
            double score = scoreGameObject(candidate);
            if (score > bestScore) {
                bestScore = score;
                best = candidate;
            }
        }
        if (best != null) {
            lastObjectIndex = best.getIndex();
            lastObjectDecision = System.currentTimeMillis();
            lastObjectScore = bestScore;
        }
        return best;
    }

    public NpcSnapshot chooseNpcTarget(List<NpcSnapshot> npcs) {
        lastNpcScore = Double.NaN;
        if (npcs == null || npcs.isEmpty()) {
            return null;
        }
        NpcSnapshot sticky = reuseIfFresh(npcs, lastNpcIndex, lastNpcDecision, NpcSnapshot::getIndex);
        if (sticky != null) {
            lastNpcScore = scoreNpc(sticky);
            lastNpcDecision = System.currentTimeMillis();
            return sticky;
        }
        double bestScore = Double.NEGATIVE_INFINITY;
        NpcSnapshot best = null;
        for (NpcSnapshot candidate : npcs) {
            if (candidate == null) {
                continue;
            }
            double score = scoreNpc(candidate);
            if (score > bestScore) {
                bestScore = score;
                best = candidate;
            }
        }
        if (best != null) {
            lastNpcIndex = best.getIndex();
            lastNpcDecision = System.currentTimeMillis();
            lastNpcScore = bestScore;
        }
        return best;
    }

    public PlayerSnapshot choosePlayerTarget(List<PlayerSnapshot> players) {
        lastPlayerScore = Double.NaN;
        if (players == null || players.isEmpty()) {
            return null;
        }
        PlayerSnapshot sticky = reuseIfFresh(players, lastPlayerIndex, lastPlayerDecision, PlayerSnapshot::getIndex);
        if (sticky != null) {
            lastPlayerScore = scorePlayer(sticky);
            lastPlayerDecision = System.currentTimeMillis();
            return sticky;
        }
        double bestScore = Double.NEGATIVE_INFINITY;
        PlayerSnapshot best = null;
        for (PlayerSnapshot candidate : players) {
            if (candidate == null) {
                continue;
            }
            double score = scorePlayer(candidate);
            if (score > bestScore) {
                bestScore = score;
                best = candidate;
            }
        }
        if (best != null) {
            lastPlayerIndex = best.getIndex();
            lastPlayerDecision = System.currentTimeMillis();
            lastPlayerScore = bestScore;
        }
        return best;
    }

    public String selectActionForGameObject(GameObjectSnapshot snapshot) {
        if (snapshot == null) {
            return "";
        }
        return selectPreferredAction(snapshot.getActions(), OBJECT_ACTION_PRIORITY);
    }

    public String selectActionForNpc(NpcSnapshot snapshot) {
        if (snapshot == null) {
            return "";
        }
        if (snapshot.isTargetingLocalPlayer() && snapshot.hasAction("Attack")) {
            return "Attack";
        }
        if (!snapshot.isInCombat() && snapshot.hasAction("Talk-to")) {
            return "Talk-to";
        }
        return selectPreferredAction(snapshot.getActions(), NPC_ACTION_PRIORITY);
    }

    public String selectActionForPlayer(PlayerSnapshot snapshot) {
        if (snapshot == null) {
            return "";
        }
        return selectPreferredAction(snapshot.getActions(), PLAYER_ACTION_PRIORITY);
    }

    public void updateModels() {
        // Placeholder for future adaptive models.
    }

    private double scoreGameObject(GameObjectSnapshot snapshot) {
        double score = 0.0;
        score -= snapshot.getDistance() * DISTANCE_PENALTY_WEIGHT;
        if (snapshot.isReachable()) {
            score += 12.0;
        }
        if (snapshot.hasAction("Search")) {
            score -= 6.0;
        }
        if (snapshot.hasAction("Open")) {
            score += 4.0;
        }
        if (snapshot.hasAction("Chop down") || snapshot.hasAction("Mine")) {
            score += 8.0;
        }
        if (snapshot.hasAction("Use")) {
            score += 5.0;
        }
        if (snapshot.getActions().isEmpty()) {
            score -= 5.0;
        }
        return score + random.nextDouble();
    }

    private double scoreNpc(NpcSnapshot snapshot) {
        double score = 0.0;
        score -= snapshot.getDistance() * DISTANCE_PENALTY_WEIGHT;
        if (!snapshot.isInCombat()) {
            score += 18.0;
        } else {
            score -= 10.0;
        }
        if (snapshot.isTargetingLocalPlayer()) {
            score += 12.0;
        }
        if (snapshot.getHealthPercent() < 30 && snapshot.hasAction("Attack")) {
            score += 5.0;
        }
        if (snapshot.hasAction("Talk-to")) {
            score += 8.0;
        }
        if (snapshot.hasAction("Trade")) {
            score += 10.0;
        }
        score += random.nextDouble();
        return score;
    }

    private double scorePlayer(PlayerSnapshot snapshot) {
        double score = 0.0;
        score -= snapshot.getDistance() * (DISTANCE_PENALTY_WEIGHT + 1.0);
        if (!snapshot.isMoving()) {
            score += 6.0;
        }
        if (!snapshot.isInCombat()) {
            score += 4.0;
        }
        if (snapshot.hasAction("Trade with")) {
            score += 12.0;
        }
        if (snapshot.isSkulled()) {
            score -= 8.0;
        }
        score += random.nextDouble();
        return score;
    }

    private <T> T reuseIfFresh(List<T> candidates,
                               long lastIndex,
                               long lastDecision,
                               Function<T, Long> indexExtractor) {
        if (lastIndex < 0) {
            return null;
        }
        long now = System.currentTimeMillis();
        if (now - lastDecision > TARGET_STICKINESS_MS) {
            return null;
        }
        Optional<T> match = candidates.stream()
                .filter(Objects::nonNull)
                .filter(candidate -> indexExtractor.apply(candidate) == lastIndex)
                .findFirst();
        return match.orElse(null);
    }

    private String selectPreferredAction(List<String> available, String[] priorityList) {
        if (available == null || available.isEmpty()) {
            return "";
        }
        for (String preferred : priorityList) {
            for (String action : available) {
                if (action.equalsIgnoreCase(preferred)) {
                    return action;
                }
            }
        }
        return available.get(0);
    }

    public double getLastObjectScore() {
        return lastObjectScore;
    }

    public double getLastNpcScore() {
        return lastNpcScore;
    }

    public double getLastPlayerScore() {
        return lastPlayerScore;
    }
}
