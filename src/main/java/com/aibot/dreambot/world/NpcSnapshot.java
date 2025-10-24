package com.aibot.dreambot.world;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Summary of an NPC entity detected in the scene.
 */
public final class NpcSnapshot {

    private final String name;
    private final int id;
    private final int level;
    private final int x;
    private final int y;
    private final int plane;
    private final boolean targetingLocalPlayer;
    private final boolean inCombat;
    private final double distance;
    private final int healthPercent;
    private final long index;
    private final List<String> actions;

    public NpcSnapshot(String name,
                       int id,
                       int level,
                       int x,
                       int y,
                       int plane,
                       boolean targetingLocalPlayer,
                       boolean inCombat,
                       double distance,
                       int healthPercent,
                       long index,
                       List<String> actions) {
        this.name = name;
        this.id = id;
        this.level = level;
        this.x = x;
        this.y = y;
        this.plane = plane;
        this.targetingLocalPlayer = targetingLocalPlayer;
        this.inCombat = inCombat;
        this.distance = distance;
        this.healthPercent = healthPercent;
        this.index = index;
        this.actions = actions == null ? Collections.emptyList() : Collections.unmodifiableList(actions);
    }

    public String getName() {
        return name;
    }

    public int getId() {
        return id;
    }

    public int getLevel() {
        return level;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getPlane() {
        return plane;
    }

    public boolean isTargetingLocalPlayer() {
        return targetingLocalPlayer;
    }

    public boolean isInCombat() {
        return inCombat;
    }

    public double getDistance() {
        return distance;
    }

    public int getHealthPercent() {
        return healthPercent;
    }

    public long getIndex() {
        return index;
    }

    public List<String> getActions() {
        return actions;
    }

    public PlayerLocation toLocation() {
        return PlayerLocation.of(x, y, plane);
    }

    public boolean hasAction(String action) {
        return actions.stream().anyMatch(a -> a.equalsIgnoreCase(action));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof NpcSnapshot)) {
            return false;
        }
        NpcSnapshot that = (NpcSnapshot) o;
        return id == that.id
                && level == that.level
                && x == that.x
                && y == that.y
                && plane == that.plane
                && targetingLocalPlayer == that.targetingLocalPlayer
                && inCombat == that.inCombat
                && Double.compare(distance, that.distance) == 0
                && healthPercent == that.healthPercent
                && index == that.index
                && Objects.equals(name, that.name)
                && Objects.equals(actions, that.actions);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, id, level, x, y, plane, targetingLocalPlayer, inCombat, distance, healthPercent, index, actions);
    }

    @Override
    public String toString() {
        return "NpcSnapshot{" +
                "name='" + name + '\'' +
                ", id=" + id +
                ", level=" + level +
                ", x=" + x +
                ", y=" + y +
                ", plane=" + plane +
                ", targetingLocalPlayer=" + targetingLocalPlayer +
                ", inCombat=" + inCombat +
                ", distance=" + distance +
                ", healthPercent=" + healthPercent +
                ", index=" + index +
                ", actions=" + actions +
                '}';
    }
}
