package com.aibot.dreambot.world;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Summary of a player entity detected in the local scene.
 */
public final class PlayerSnapshot {

    private final String name;
    private final int combatLevel;
    private final int x;
    private final int y;
    private final int plane;
    private final boolean inCombat;
    private final boolean moving;
    private final boolean skulled;
    private final double distance;
    private final long index;
    private final List<String> actions;

    public PlayerSnapshot(String name,
                          int combatLevel,
                          int x,
                          int y,
                          int plane,
                          boolean inCombat,
                          boolean moving,
                          boolean skulled,
                          double distance,
                          long index,
                          List<String> actions) {
        this.name = name;
        this.combatLevel = combatLevel;
        this.x = x;
        this.y = y;
        this.plane = plane;
        this.inCombat = inCombat;
        this.moving = moving;
        this.skulled = skulled;
        this.distance = distance;
        this.index = index;
        this.actions = actions == null ? Collections.emptyList() : Collections.unmodifiableList(actions);
    }

    public String getName() {
        return name;
    }

    public int getCombatLevel() {
        return combatLevel;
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

    public boolean isInCombat() {
        return inCombat;
    }

    public boolean isMoving() {
        return moving;
    }

    public boolean isSkulled() {
        return skulled;
    }

    public double getDistance() {
        return distance;
    }

    public long getIndex() {
        return index;
    }

    public List<String> getActions() {
        return actions;
    }

    public boolean hasAction(String action) {
        if (action == null || action.isEmpty()) {
            return false;
        }
        return actions.stream().anyMatch(a -> a.equalsIgnoreCase(action));
    }

    public PlayerLocation toLocation() {
        return PlayerLocation.of(x, y, plane);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PlayerSnapshot)) {
            return false;
        }
        PlayerSnapshot that = (PlayerSnapshot) o;
        return combatLevel == that.combatLevel
                && x == that.x
                && y == that.y
                && plane == that.plane
                && inCombat == that.inCombat
                && moving == that.moving
                && skulled == that.skulled
                && Double.compare(distance, that.distance) == 0
                && index == that.index
                && Objects.equals(name, that.name)
                && Objects.equals(actions, that.actions);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, combatLevel, x, y, plane, inCombat, moving, skulled, distance, index, actions);
    }

    @Override
    public String toString() {
        return "PlayerSnapshot{" +
                "name='" + name + '\'' +
                ", combatLevel=" + combatLevel +
                ", x=" + x +
                ", y=" + y +
                ", plane=" + plane +
                ", inCombat=" + inCombat +
                ", moving=" + moving +
                ", skulled=" + skulled +
                ", distance=" + distance +
                ", index=" + index +
                ", actions=" + actions +
                '}';
    }
}

