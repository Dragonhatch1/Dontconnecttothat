package com.xyrth.dontconnecttothat;

import net.minecraft.world.IBlockAccess;

/** A hedge that connects like a fence but doesn't extend BlockFence. A mixin adds this to its class. */
public interface ToggleableHedge {

    /** x, y, z are the neighbour's coordinates. */
    boolean canConnectFenceTo(IBlockAccess world, int x, int y, int z);
}
