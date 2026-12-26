package com.hionz.supersessions.Types;

import net.minecraft.server.level.ServerLevel;

public class Position {
    private double x, y, z;
    private float yaw, pitch;
    private String level;

    public Position(String level, double x, double y, double z, float yaw, float pitch) {
        this.level = level;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public double getX(){
        return x;
    }

    public double getY() {
        return y;
    }

    public double getZ() {
        return z;
    }

    public float getYaw() {
        return yaw;
    }

    public float getPitch() {
        return pitch;
    }

    public String getLevel() {
        return level;
    }

    public String ToString() {
        return "Dim: " + level + " x: " + x + " y: " + y + " z: " + z + " yaw: " + yaw + " pitch: " + pitch;
    }
}
