package com.xyrth.dontconnecttothat;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

public class CommonProxy {

    public void preInit(FMLPreInitializationEvent event) {
        PaneConnections.registerBlocks();
    }
}
