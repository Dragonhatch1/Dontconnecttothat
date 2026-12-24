package com.xyrth.dontconnecttothat;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

@Mod(
    modid = DontConnectToThat.MODID,
    version = Tags.VERSION,
    name = "DontConnectToThat",
    acceptedMinecraftVersions = "[1.7.10]")
public class DontConnectToThat {

    public static final String MODID = "dontconnecttothat";

    @SidedProxy(
        clientSide = "com.xyrth.dontconnecttothat.ClientProxy",
        serverSide = "com.xyrth.dontconnecttothat.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);
    }
}
