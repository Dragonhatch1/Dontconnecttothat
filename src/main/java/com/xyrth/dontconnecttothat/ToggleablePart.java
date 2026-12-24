package com.xyrth.dontconnecttothat;

/** A multipart fence or wall. A mixin adds this to its class, which already has the methods. */
public interface ToggleablePart {

    /** x, y, z are the neighbour's coordinates, dir is the ForgeDirection ordinal towards it. */
    boolean shouldConnect(int x, int y, int z, int dir);

    void reloadShape();
}
