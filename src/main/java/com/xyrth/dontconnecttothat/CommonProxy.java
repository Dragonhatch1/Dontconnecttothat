package com.xyrth.dontconnecttothat;

import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class CommonProxy {

    public void preInit(FMLPreInitializationEvent event) {
        MaskStorage.init();
        MinecraftForge.EVENT_BUS.register(new MaskStorage.Events());
    }

    /** A dedicated server has no client world. */
    int getClientMask(IBlockAccess access, int x, int y, int z) {
        return 0;
    }
}
