package com.aibot.dreambot.world;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Immutable container describing a single game object detected in the scene.
 */
public final class GameObjectSnapshot {

    private final String name;
    private final int id;
    private final int x;
    private final int y;
    private final int plane;
    private final boolean reachable;
    private final double distance;
    private final long index;
    private final List<String> actions;

    public GameObjectSnapshot(String name,
                              int id,
                              int x,
                              int y,
                              int plane,
                              boolean reachable,
                              double distance,
                              long index,
                              List<String> actions) {
        this.name = name;
        this.id = id;
        this.x = x;
        this.y = y;
        this.plane = plane;
        this.reachable = reachable;
        this.distance = distance;
        this.index = index;
        this.actions = actions == null ? Collections.emptyList() : Collections.unmodifiableList(actions);
    }

    public String getName() {
        return name;
    }

    public int getId() {
        return id;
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

    public boolean isReachable() {
        return reachable;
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
        if (!(o instanceof GameObjectSnapshot)) {
            return false;
        }
        GameObjectSnapshot that = (GameObjectSnapshot) o;
        return id == that.id && x == that.x && y == that.y && plane == that.plane
                && reachable == that.reachable && Double.compare(distance, that.distance) == 0
                && index == that.index && Objects.equals(name, that.name) && Objects.equals(actions, that.actions);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, id, x, y, plane, reachable, distance, index, actions);
    }

    @Override
    public String toString() {
        return "GameObjectSnapshot{" +
                "name='" + name + '\'' +
                ", id=" + id +
                ", x=" + x +
                ", y=" + y +
                ", plane=" + plane +
                ", reachable=" + reachable +
                ", distance=" + distance +
                ", index=" + index +
                ", actions=" + actions +
                '}';
    }
}
