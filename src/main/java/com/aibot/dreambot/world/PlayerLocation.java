package com.aibot.dreambot.world;

import java.util.Objects;

/**
 * Immutable value object encapsulating an (x, y, plane) position in the game world.
 */
public final class PlayerLocation {

    private final int x;
    private final int y;
    private final int plane;

    public PlayerLocation(int x, int y, int plane) {
        this.x = x;
        this.y = y;
        this.plane = plane;
    }

    public static PlayerLocation of(int x, int y, int plane) {
        return new PlayerLocation(x, y, plane);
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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PlayerLocation)) {
            return false;
        }
        PlayerLocation that = (PlayerLocation) o;
        return x == that.x && y == that.y && plane == that.plane;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y, plane);
    }

    @Override
    public String toString() {
        return "PlayerLocation{" +
                "x=" + x +
                ", y=" + y +
                ", plane=" + plane +
                '}';
    }
}
