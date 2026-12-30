package com.tyrianplugins.tyramines.blocks;

/** A size on the two flat axes. */
public record Vector2(double x, double z) {

    public static Vector2 at(double x, double z) {
        return new Vector2(x, z);
    }

    public Vector2 add(double dx, double dz) {
        return new Vector2(x + dx, z + dz);
    }
}
