package com.github.debris.debrisclient.util;

import com.google.common.collect.ImmutableList;

/**
 * Using mc coordinate axes.
 */
public enum GeographicDirection {
    EAST,
    SOUTH_EAST,
    SOUTH,
    SOUTH_WEST,
    WEST,
    NORTH_WEST,
    NORTH,
    NORTH_EAST,
    ;

    public static final ImmutableList<GeographicDirection> VALUES = ImmutableList.copyOf(values());

    public static GeographicDirection from(int x, int z) {
        double radAngle = Math.atan2(z, x);
        int type = Math.floorMod(((int) Math.round(radAngle * 4 / Math.PI)), 8);
        return VALUES.get(type);
    }

    // TODO language keys
    public String chinese() {
        switch (this) {
            case EAST:
                return "东";
            case SOUTH_EAST:
                return "东南";
            case SOUTH:
                return "南";
            case SOUTH_WEST:
                return "西南";
            case WEST:
                return "西";
            case NORTH_WEST:
                return "西北";
            case NORTH:
                return "北";
            case NORTH_EAST:
                return "东北";
        }
        throw new AssertionError();
    }

}
