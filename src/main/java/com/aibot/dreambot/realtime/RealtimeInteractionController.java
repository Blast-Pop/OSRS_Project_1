
package com.aibot.dreambot.realtime;

import com.aibot.dreambot.learning.SelfLearningRepository;
import com.aibot.dreambot.mouse.DreamBotMouseAdapter;
import com.aibot.dreambot.util.BotLogger;
import com.aibot.dreambot.world.GameObjectSnapshot;
import com.aibot.dreambot.world.GameWorldObserver;
import com.aibot.dreambot.world.NpcSnapshot;
import com.aibot.dreambot.world.PlayerLocation;
import com.aibot.dreambot.world.PlayerSnapshot;
import com.aibot.dreambot.world.WorldStateCoordinator;

import java.util.List;
import java.util.Objects;
import java.util.StringJoiner;

/**
 * Orchestrates continuous perception, target evaluation, and action playback.
 */
public class RealtimeInteractionController {

    private static final BotLogger LOG = BotLogger.get(RealtimeInteractionController.class);

    private RealtimeWorldUpdater worldUpdater;
    private InteractionEligibilityEvaluator eligibilityEvaluator;
    private HumanLikeDecisionEngine decisionEngine;
    private DreamBotMouseAdapter mouseAdapter;
    private DialogueHandler dialogueHandler;
    private WorldStateCoordinator worldStateCoordinator;
    private SelfLearningRepository selfLearningRepository;

    public void runOnce() {
        if (!isReady()) {
            LOG.warn("RealtimeInteractionController not fully configured, skipping tick.");
            return;
        }

        if (dialogueHandler != null && dialogueHandler.handleDialogue()) {
            return;
        }

        worldUpdater.tick();

        GameWorldObserver observer = worldStateCoordinator.getWorldObserver();
        PlayerLocation playerLocation = worldStateCoordinator.getPositionTracker().getCurrentLocation();
        if (playerLocation != null) {
            eligibilityEvaluator.setReferenceLocation(playerLocation);
        }

        List<GameObjectSnapshot> objects = eligibilityEvaluator.filterInteractableObjects(observer.getVisibleGameObjects());
        List<NpcSnapshot> npcs = eligibilityEvaluator.filterInteractableNpcs(observer.getVisibleNpcs());
        List<PlayerSnapshot> players = eligibilityEvaluator.filterInteractablePlayers(observer.getVisiblePlayers());

        decisionEngine.updateModels();

        GameObjectSnapshot objectTarget = decisionEngine.chooseObjectTarget(objects);
        if (objectTarget != null) {
            String action = decisionEngine.selectActionForGameObject(objectTarget);
            boolean success = mouseAdapter.clickGameObject(objectTarget, action);
            logSelfLearning("object", objectTarget.getName(), action, success, decisionEngine.getLastObjectScore(),
                    formatMetadata(objectTarget.getDistance(), objectTarget.getActions()));
            if (success) {
                LOG.debug("Interacted with object '" + objectTarget.getName() + "' via '" + action + "'");
                return;
            }
        }

        NpcSnapshot npcTarget = decisionEngine.chooseNpcTarget(npcs);
        if (npcTarget != null) {
            String action = decisionEngine.selectActionForNpc(npcTarget);
            boolean success = mouseAdapter.clickNpc(npcTarget, action);
            logSelfLearning("npc", npcTarget.getName(), action, success, decisionEngine.getLastNpcScore(),
                    "distance=" + String.format("%.2f", npcTarget.getDistance()) +
                            ";health=" + npcTarget.getHealthPercent() +
                            ";targetingLocal=" + npcTarget.isTargetingLocalPlayer());
            if (success) {
                LOG.debug("Interacted with NPC '" + npcTarget.getName() + "' via '" + action + "'");
                return;
            }
        }

        PlayerSnapshot playerTarget = decisionEngine.choosePlayerTarget(players);
        if (playerTarget != null) {
            String action = decisionEngine.selectActionForPlayer(playerTarget);
            boolean success = mouseAdapter.clickPlayer(playerTarget, action);
            logSelfLearning("player", playerTarget.getName(), action, success, decisionEngine.getLastPlayerScore(),
                    "distance=" + String.format("%.2f", playerTarget.getDistance()) +
                            ";combatLevel=" + playerTarget.getCombatLevel() +
                            ";skulled=" + playerTarget.isSkulled());
            if (success) {
                LOG.debug("Interacted with player '" + playerTarget.getName() + "' via '" + action + "'");
            }
        }
    }

    public void configure(WorldStateCoordinator coordinator,
                          RealtimeWorldUpdater updater,
                          InteractionEligibilityEvaluator evaluator,
                          HumanLikeDecisionEngine engine,
                          DreamBotMouseAdapter adapter,
                          DialogueHandler dialogueHandler,
                          SelfLearningRepository repository) {
        this.worldStateCoordinator = Objects.requireNonNull(coordinator, "coordinator");
        this.worldUpdater = Objects.requireNonNull(updater, "updater");
        this.eligibilityEvaluator = Objects.requireNonNull(evaluator, "evaluator");
        this.decisionEngine = Objects.requireNonNull(engine, "engine");
        this.mouseAdapter = Objects.requireNonNull(adapter, "adapter");
        this.dialogueHandler = dialogueHandler;
        this.selfLearningRepository = repository;

        worldUpdater.setWorldStateCoordinator(coordinator);
        decisionEngine.setPositionTracker(coordinator.getPositionTracker());
        decisionEngine.setInventoryTracker(coordinator.getInventoryTracker());
        decisionEngine.setEquipmentTracker(coordinator.getEquipmentTracker());
    }

    public void reset() {
        if (worldUpdater != null) {
            worldUpdater.reset();
        }
        if (worldStateCoordinator != null) {
            worldStateCoordinator.reset();
        }
        if (mouseAdapter != null) {
            mouseAdapter.resetState();
        }
    }

    private boolean isReady() {
        return worldUpdater != null
                && eligibilityEvaluator != null
                && decisionEngine != null
                && mouseAdapter != null
                && worldStateCoordinator != null;
    }

    private void logSelfLearning(String category,
                                 String target,
                                 String action,
                                 boolean success,
                                 double score,
                                 String metadata) {
        if (selfLearningRepository == null) {
            return;
        }
        selfLearningRepository.logInteraction(category, target, action, success, score, metadata);
    }

    private String formatMetadata(double distance, List<String> actions) {
        StringJoiner joiner = new StringJoiner(";");
        joiner.add("distance=" + String.format("%.2f", distance));
        if (actions != null && !actions.isEmpty()) {
            joiner.add("actions=" + String.join("|", actions));
        }
        return joiner.toString();
    }
}
