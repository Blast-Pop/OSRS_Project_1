package com.aibot.dreambot;

import com.aibot.dreambot.learning.SelfLearningRepository;
import com.aibot.dreambot.mouse.DreamBotMouseAdapter;
import com.aibot.dreambot.mouse.MouseLogParser;
import com.aibot.dreambot.mouse.MousePlaybackCoordinator;
import com.aibot.dreambot.mouse.MouseTrajectoryPlanner;
import com.aibot.dreambot.realtime.DialogueHandler;
import com.aibot.dreambot.realtime.HumanLikeDecisionEngine;
import com.aibot.dreambot.realtime.InteractionEligibilityEvaluator;
import com.aibot.dreambot.realtime.RealtimeInteractionController;
import com.aibot.dreambot.realtime.RealtimeWorldUpdater;
import com.aibot.dreambot.util.BotLogger;
import com.aibot.dreambot.world.WorldStateCoordinator;
import org.dreambot.api.script.AbstractScript;
import org.dreambot.api.script.Category;
import org.dreambot.api.script.ScriptManifest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.ThreadLocalRandom;

@ScriptManifest(
        name = "Realtime Interaction Controller",
        description = "Realtime world updater wired to DreamBot components.",
        author = "AI_BOT",
        version = 0.1,
        category = Category.MISC
)
public class DreamBotRealtimeScript extends AbstractScript {

    private static final BotLogger LOG = BotLogger.get(DreamBotRealtimeScript.class);
    private static final long MIN_PERCEPTION_INTERVAL_MS = 900L;
    private static final long MAX_PERCEPTION_INTERVAL_MS = 2100L;
    private static final int MIN_LOOP_DELAY_MS = 900;
    private static final int MAX_LOOP_DELAY_MS = 2100;

    private final WorldStateCoordinator worldStateCoordinator = new WorldStateCoordinator();
    private final RealtimeWorldUpdater realtimeWorldUpdater = new RealtimeWorldUpdater();
    private final InteractionEligibilityEvaluator eligibilityEvaluator = new InteractionEligibilityEvaluator();
    private final HumanLikeDecisionEngine decisionEngine = new HumanLikeDecisionEngine();
    private final DreamBotMouseAdapter mouseAdapter = new DreamBotMouseAdapter();
    private final RealtimeInteractionController interactionController = new RealtimeInteractionController();
    private final DialogueHandler dialogueHandler = new DialogueHandler();

    private final MouseTrajectoryPlanner trajectoryPlanner = new MouseTrajectoryPlanner();
    private final MouseLogParser mouseLogParser = new MouseLogParser();
    private final MousePlaybackCoordinator mousePlaybackCoordinator = new MousePlaybackCoordinator();
    private final SelfLearningRepository selfLearningRepository =
            new SelfLearningRepository(resolveSelfLearningDirectory());

    @Override
    public void onStart() {
        LOG.info("Starting DreamBotRealtimeScript");
        realtimeWorldUpdater.setRefreshIntervalRange(MIN_PERCEPTION_INTERVAL_MS, MAX_PERCEPTION_INTERVAL_MS);

        decisionEngine.setTrajectoryPlanner(trajectoryPlanner);
        decisionEngine.setInventoryTracker(worldStateCoordinator.getInventoryTracker());
        decisionEngine.setPositionTracker(worldStateCoordinator.getPositionTracker());
        decisionEngine.setEquipmentTracker(worldStateCoordinator.getEquipmentTracker());

        mousePlaybackCoordinator.setParser(mouseLogParser);
        mousePlaybackCoordinator.setPlanner(trajectoryPlanner);
        mousePlaybackCoordinator.setMouseAdapter(mouseAdapter);

        interactionController.configure(
                worldStateCoordinator,
                realtimeWorldUpdater,
                eligibilityEvaluator,
                decisionEngine,
                mouseAdapter,
                dialogueHandler,
                selfLearningRepository
        );
        mousePlaybackCoordinator.synchronizeViewport();

        Path logPath = Paths.get("mouse_log.log");
        try {
            if (Files.exists(logPath)) {
                mousePlaybackCoordinator.learnFromLog(logPath);
            } else {
                LOG.debug("No mouse_log.log found at " + logPath.toAbsolutePath());
            }
        } catch (IOException e) {
            LOG.error("Unable to preload mouse trajectories from log file.", e);
        }
    }

    @Override
    public int onLoop() {
        interactionController.runOnce();
        return ThreadLocalRandom.current().nextInt(MIN_LOOP_DELAY_MS, MAX_LOOP_DELAY_MS + 1);
    }

    @Override
    public void onExit() {
        LOG.info("Stopping DreamBotRealtimeScript");
        interactionController.reset();
        mousePlaybackCoordinator.reset();
    }

    private Path resolveSelfLearningDirectory() {
        String userHome = System.getProperty("user.home", ".");
        return Paths.get(userHome, "DreamBot", "Scripts", "Self_Learning");
    }
}
