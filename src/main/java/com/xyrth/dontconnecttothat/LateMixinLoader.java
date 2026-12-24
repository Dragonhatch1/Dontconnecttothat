package com.xyrth.dontconnecttothat;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.gtnewhorizon.gtnhmixins.ILateMixinLoader;
import com.gtnewhorizon.gtnhmixins.LateMixin;

import cpw.mods.fml.relauncher.FMLLaunchHandler;

/** Mixins into other mods, which can only be applied once those mods are on the classpath. */
@LateMixin
public class LateMixinLoader implements ILateMixinLoader {

    @Override
    public String getMixinConfig() {
        return "mixins.dontconnecttothat.late.json";
    }

    @Override
    public List<String> getMixins(Set<String> loadedMods) {
        List<String> mixins = new ArrayList<>();
        boolean client = FMLLaunchHandler.side()
            .isClient();
        if (client && loadedMods.contains("chisel")) mixins.add("MixinChiselPaneRenderer");
        if (loadedMods.contains("TConstruct")) {
            mixins.add("MixinTinkersPane");
            if (client) mixins.add("MixinTinkersPaneRenderer");
        }
        if (loadedMods.contains("ExtraUtilities")) {
            mixins.add("MixinExtraUtilsBox");
            mixins.add("MixinExtraUtilsCurtain");
            if (loadedMods.contains("ForgeMultipart")) mixins.add("MixinExtraUtilsParts");
        }
        if (loadedMods.contains("ExtraTrees")) {
            mixins.add("MixinBinnieHedge");
            if (client) {
                mixins.add("MixinBinnieFenceRenderer");
                mixins.add("MixinBinnieHedgeRenderer");
            }
        }
        return mixins;
    }
}
