package com.tyrianplugins.tyramines.blocks;

/** An exact position, or a size on three axes. */
public record Vector3(double x, double y, double z) {

    public static Vector3 at(double x, double y, double z) {
        return new Vector3(x, y, z);
    }

    public Vector3 add(double dx, double dy, double dz) {
        return new Vector3(x + dx, y + dy, z + dz);
    }
}
