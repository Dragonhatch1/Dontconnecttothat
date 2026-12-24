package com.xyrth.dontconnecttothat;

import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

/** A pane that doesn't extend BlockPane. A mixin adds this to its class, which already has the method. */
public interface ToggleablePane {

    boolean canPaneConnectTo(IBlockAccess world, int x, int y, int z, ForgeDirection dir);
}
