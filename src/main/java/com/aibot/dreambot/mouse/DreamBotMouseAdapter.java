package com.aibot.dreambot.mouse;

import com.aibot.dreambot.mouse.model.MouseMovementModel;
import com.aibot.dreambot.mouse.model.MouseMovementStep;
import com.aibot.dreambot.util.BotLogger;
import com.aibot.dreambot.world.GameObjectSnapshot;
import com.aibot.dreambot.world.NpcSnapshot;
import com.aibot.dreambot.world.PlayerSnapshot;
import org.dreambot.api.Client;
import org.dreambot.api.input.Mouse;
import org.dreambot.api.methods.interactive.GameObjects;
import org.dreambot.api.methods.interactive.NPCs;
import org.dreambot.api.methods.interactive.Players;
import org.dreambot.api.wrappers.interactive.Entity;
import org.dreambot.api.wrappers.interactive.GameObject;
import org.dreambot.api.wrappers.interactive.NPC;
import org.dreambot.api.wrappers.interactive.Player;

import java.awt.Dimension;
import java.awt.Point;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * Bridges learned mouse movement models with DreamBot's mouse input APIs.
 */
public class DreamBotMouseAdapter {

    private static final BotLogger LOG = BotLogger.get(DreamBotMouseAdapter.class);
    private static final double JITTER_PX = 2.5;
    private static final long MIN_MOUSE_PAUSE = 35L;
    private static final long MAX_MOUSE_PAUSE = 120L;

    private MouseTrajectoryPlanner trajectoryPlanner;
    private MouseMovementModel movementModel;

    public void attachPlanner(MouseTrajectoryPlanner planner) {
        this.trajectoryPlanner = planner;
        if (planner != null) {
            this.movementModel = planner.getMovementModel();
        }
    }

    public void refreshViewportMetadata() {
        if (trajectoryPlanner == null) {
            return;
        }
        int width = Client.getViewportWidth();
        int height = Client.getViewportHeight();
        if (width <= 0 || height <= 0) {
            return;
        }
        trajectoryPlanner.configureViewport(new Dimension(width, height));
    }

    public boolean clickGameObject(GameObjectSnapshot snapshot, String preferredAction) {
        Objects.requireNonNull(snapshot, "snapshot");
        GameObject gameObject = resolveGameObject(snapshot);
        if (gameObject == null) {
            LOG.debug("Unable to resolve game object snapshot " + snapshot);
            return false;
        }
        return performEntityInteraction(gameObject, preferredAction);
    }

    public boolean clickNpc(NpcSnapshot snapshot, String preferredAction) {
        Objects.requireNonNull(snapshot, "snapshot");
        NPC npc = resolveNpc(snapshot);
        if (npc == null) {
            LOG.debug("Unable to resolve NPC snapshot " + snapshot);
            return false;
        }
        return performEntityInteraction(npc, preferredAction);
    }

    public boolean clickPlayer(PlayerSnapshot snapshot, String preferredAction) {
        Objects.requireNonNull(snapshot, "snapshot");
        Player player = resolvePlayer(snapshot);
        if (player == null) {
            LOG.debug("Unable to resolve player snapshot " + snapshot);
            return false;
        }
        return performEntityInteraction(player, preferredAction);
    }

    public boolean moveToScreenPoint(Point targetPoint) {
        if (targetPoint == null) {
            return false;
        }
        Point jittered = applyJitter(targetPoint);

        if (movementModel != null && movementModel.isReady()) {
            Point start = Mouse.getPosition();
            List<MouseMovementStep> path = movementModel.generatePath(start, jittered);
            for (MouseMovementStep step : path) {
                controlledSleep(step.getDelayMs());
                Mouse.move(step.getPoint());
            }
            return true;
        }

        return Mouse.move(jittered);
    }

    public boolean moveToAndClick(Point point) {
        if (!moveToScreenPoint(point)) {
            return false;
        }
        sleepRandom(MIN_MOUSE_PAUSE, MAX_MOUSE_PAUSE);
        return Mouse.click(true);
    }

    public void resetState() {
        // Nothing to reset beyond preserving planner associations.
    }

    private boolean performEntityInteraction(Entity entity, String preferredAction) {
        Point clickable = entity.getClickablePoint();
        if (clickable != null) {
            moveToScreenPoint(clickable);
        }
        sleepRandom(MIN_MOUSE_PAUSE, MAX_MOUSE_PAUSE);

        boolean interacted;
        if (preferredAction == null || preferredAction.isEmpty()) {
            interacted = entity.interact();
        } else {
            interacted = entity.interact(preferredAction);
            if (!interacted) {
                interacted = entity.interact();
            }
        }

        if (interacted) {
            LOG.debug("Interacted with " + entity + " using action " + preferredAction);
        }
        return interacted;
    }

    private GameObject resolveGameObject(GameObjectSnapshot snapshot) {
        List<GameObject> matches = GameObjects.all(obj ->
                obj != null
                        && obj.exists()
                        && obj.getID() == snapshot.getId()
                        && obj.getTile() != null
                        && obj.getTile().getX() == snapshot.getX()
                        && obj.getTile().getY() == snapshot.getY()
                        && obj.getTile().getZ() == snapshot.getPlane());

        if (matches == null || matches.isEmpty()) {
            matches = GameObjects.all(obj -> obj != null && obj.getIndex() == snapshot.getIndex());
        }

        return selectClosest(matches, snapshot.getDistance());
    }

    private NPC resolveNpc(NpcSnapshot snapshot) {
        List<NPC> matches = NPCs.all(npc ->
                npc != null
                        && npc.exists()
                        && npc.getID() == snapshot.getId()
                        && npc.getTile() != null
                        && npc.getTile().getX() == snapshot.getX()
                        && npc.getTile().getY() == snapshot.getY()
                        && npc.getTile().getZ() == snapshot.getPlane());

        if (matches == null || matches.isEmpty()) {
            matches = NPCs.all(npc -> npc != null && npc.getIndex() == snapshot.getIndex());
        }

        return selectClosest(matches, snapshot.getDistance());
    }

    private Player resolvePlayer(PlayerSnapshot snapshot) {
        List<Player> matches = Players.all(player ->
                player != null
                        && player.exists()
                        && player.getName() != null
                        && player.getName().equalsIgnoreCase(snapshot.getName())
                        && player.getTile() != null
                        && player.getTile().getZ() == snapshot.getPlane());

        if (matches == null || matches.isEmpty()) {
            matches = Players.all(player -> player != null && player.getIndex() == snapshot.getIndex());
        }

        return selectClosest(matches, snapshot.getDistance());
    }

    private <T extends Entity> T selectClosest(List<T> entities, double expectedDistance) {
        if (entities == null || entities.isEmpty()) {
            return null;
        }
        List<T> sorted = entities.stream()
                .filter(Objects::nonNull)
                .sorted((a, b) -> Double.compare(a.distance(), b.distance()))
                .collect(Collectors.toList());

        if (expectedDistance == Double.MAX_VALUE) {
            return sorted.get(0);
        }

        return sorted.stream()
                .filter(entity -> Math.abs(entity.distance() - expectedDistance) <= 3.0)
                .findFirst()
                .orElse(sorted.get(0));
    }

    private Point applyJitter(Point point) {
        double offsetX = ThreadLocalRandom.current().nextDouble(-JITTER_PX, JITTER_PX);
        double offsetY = ThreadLocalRandom.current().nextDouble(-JITTER_PX, JITTER_PX);
        return new Point(
                (int) Math.round(point.x + offsetX),
                (int) Math.round(point.y + offsetY));
    }

    private void sleepRandom(long min, long max) {
        long boundedMin = Math.max(0L, min);
        long boundedMax = Math.max(boundedMin + 1, max);
        long duration = ThreadLocalRandom.current().nextLong(boundedMin, boundedMax);
        controlledSleep(duration);
    }

    private void controlledSleep(long duration) {
        if (duration <= 0) {
            return;
        }
        try {
            Thread.sleep(duration);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}

