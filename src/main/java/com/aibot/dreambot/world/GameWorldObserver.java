package com.aibot.dreambot.world;

import com.aibot.dreambot.util.BotLogger;
import org.dreambot.api.methods.interactive.GameObjects;
import org.dreambot.api.methods.interactive.NPCs;
import org.dreambot.api.methods.interactive.Players;
import org.dreambot.api.methods.map.Tile;
import org.dreambot.api.wrappers.interactive.GameObject;
import org.dreambot.api.wrappers.interactive.NPC;
import org.dreambot.api.wrappers.interactive.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Responsible for polling DreamBot APIs to perceive nearby objects, players, and NPCs.
 */
public class GameWorldObserver {

    private static final BotLogger LOG = BotLogger.get(GameWorldObserver.class);

    private final List<GameObjectSnapshot> visibleGameObjects = new ArrayList<>();
    private final List<PlayerSnapshot> visiblePlayers = new ArrayList<>();
    private final List<NpcSnapshot> visibleNpcs = new ArrayList<>();

    private int maxEntitiesPerType = 32;
    private int maxDistanceTiles = 18;

    /**
     * Collect all game objects in the local viewport and update the cache.
     */
    public void scanGameObjects() {
        visibleGameObjects.clear();
        Player local = Players.getLocal();
        Tile origin = local != null ? local.getTile() : null;

        if (origin == null) {
            LOG.debug("Skipping game object scan: no local player.");
            return;
        }

        List<GameObject> objects = GameObjects.all();
        if (objects == null || objects.isEmpty()) {
            return;
        }

        visibleGameObjects.addAll(objects.stream()
                .filter(Objects::nonNull)
                .filter(GameObject::exists)
                .filter(GameObject::isOnScreen)
                .filter(obj -> obj.getName() != null && !obj.getName().isEmpty())
                .filter(obj -> withinDistance(origin, obj.getTile()))
                .sorted(Comparator.comparingDouble(obj -> distance(origin, obj.getTile())))
                .limit(maxEntitiesPerType)
                .map(obj -> new GameObjectSnapshot(
                        sanitizeName(obj.getName()),
                        obj.getID(),
                        obj.getTile().getX(),
                        obj.getTile().getY(),
                        obj.getTile().getZ(),
                        obj.canReach(),
                        distance(origin, obj.getTile()),
                        obj.getIndex(),
                        sanitizeActions(obj.getActions())))
                .collect(Collectors.toList()));
    }

    /**
     * Collect all other players currently visible.
     */
    public void scanPlayers() {
        visiblePlayers.clear();
        Player local = Players.getLocal();
        Tile origin = local != null ? local.getTile() : null;

        if (origin == null) {
            LOG.debug("Skipping player scan: no local player.");
            return;
        }

        List<Player> players = Players.all();
        if (players == null || players.isEmpty()) {
            return;
        }

        visiblePlayers.addAll(players.stream()
                .filter(Objects::nonNull)
                .filter(player -> !player.equals(local))
                .filter(Player::exists)
                .filter(player -> !player.isHidden())
                .filter(player -> withinDistance(origin, player.getTile()))
                .sorted(Comparator.comparingDouble(player -> distance(origin, player.getTile())))
                .limit(maxEntitiesPerType)
                .map(player -> new PlayerSnapshot(
                        sanitizeName(player.getName()),
                        player.getLevel(),
                        player.getTile().getX(),
                        player.getTile().getY(),
                        player.getTile().getZ(),
                        player.isInCombat(),
                        player.isMoving(),
                        player.isSkulled(),
                        distance(origin, player.getTile()),
                        player.getIndex(),
                        sanitizeActions(player.getActions())))
                .collect(Collectors.toList()));
    }

    /**
     * Collect nearby NPC entities.
     */
    public void scanNpcs() {
        visibleNpcs.clear();
        Player local = Players.getLocal();
        Tile origin = local != null ? local.getTile() : null;

        if (origin == null) {
            LOG.debug("Skipping NPC scan: no local player.");
            return;
        }

        List<NPC> npcs = NPCs.all();
        if (npcs == null || npcs.isEmpty()) {
            return;
        }

        visibleNpcs.addAll(npcs.stream()
                .filter(Objects::nonNull)
                .filter(NPC::exists)
                .filter(npc -> npc.getName() != null && !npc.getName().isEmpty())
                .filter(npc -> withinDistance(origin, npc.getTile()))
                .sorted(Comparator.comparingDouble(npc -> distance(origin, npc.getTile())))
                .limit(maxEntitiesPerType)
                .map(npc -> new NpcSnapshot(
                        sanitizeName(npc.getName()),
                        npc.getID(),
                        npc.getLevel(),
                        npc.getTile().getX(),
                        npc.getTile().getY(),
                        npc.getTile().getZ(),
                        isTargetingLocal(npc, local),
                        npc.isInCombat(),
                        distance(origin, npc.getTile()),
                        npc.getHealthPercent(),
                        npc.getIndex(),
                        sanitizeActions(npc.getActions())))
                .collect(Collectors.toList()));
    }

    /**
     * Retrieve the last observed game objects.
     */
    public List<GameObjectSnapshot> getVisibleGameObjects() {
        return Collections.unmodifiableList(visibleGameObjects);
    }

    /**
     * Retrieve the last observed player snapshots.
     */
    public List<PlayerSnapshot> getVisiblePlayers() {
        return Collections.unmodifiableList(visiblePlayers);
    }

    /**
     * Retrieve the last observed NPC snapshots.
     */
    public List<NpcSnapshot> getVisibleNpcs() {
        return Collections.unmodifiableList(visibleNpcs);
    }

    public void setMaxEntitiesPerType(int maxEntitiesPerType) {
        if (maxEntitiesPerType <= 0) {
            throw new IllegalArgumentException("maxEntitiesPerType must be positive");
        }
        this.maxEntitiesPerType = maxEntitiesPerType;
    }

    public void setMaxDistanceTiles(int maxDistanceTiles) {
        if (maxDistanceTiles <= 0) {
            throw new IllegalArgumentException("maxDistanceTiles must be positive");
        }
        this.maxDistanceTiles = maxDistanceTiles;
    }

    /**
     * Reset cached observation data between runs.
     */
    public void reset() {
        visibleGameObjects.clear();
        visiblePlayers.clear();
        visibleNpcs.clear();
    }

    private boolean withinDistance(Tile origin, Tile other) {
        if (origin == null || other == null) {
            return false;
        }
        if (origin.getZ() != other.getZ()) {
            return false;
        }
        return distance(origin, other) <= maxDistanceTiles;
    }

    private double distance(Tile origin, Tile other) {
        if (origin == null || other == null) {
            return Double.MAX_VALUE;
        }
        return origin.distance(other);
    }

    private boolean isTargetingLocal(NPC npc, Player local) {
        if (npc == null || local == null) {
            return false;
        }
        return local.equals(npc.getInteractingCharacter()) || npc.isInteracting(local);
    }

    private List<String> sanitizeActions(String[] actions) {
        if (actions == null || actions.length == 0) {
            return Collections.emptyList();
        }
        return Arrays.stream(actions)
                .filter(Objects::nonNull)
                .map(action -> action.trim())
                .filter(action -> !action.isEmpty())
                .collect(Collectors.toList());
    }

    private String sanitizeName(String raw) {
        return raw == null ? "" : raw.trim();
    }
}
