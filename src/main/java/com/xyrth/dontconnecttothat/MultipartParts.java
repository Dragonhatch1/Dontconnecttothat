package com.xyrth.dontconnecttothat;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;

import codechicken.multipart.TileMultipart;
import cpw.mods.fml.common.Loader;

/** Looks into Forge Multipart blocks, where one block holds several parts. */
final class MultipartParts {

    private MultipartParts() {}

    static ToggleablePart find(IBlockAccess world, int x, int y, int z) {
        if (!Loader.isModLoaded("ForgeMultipart")) return null;
        TileEntity tile = world.getTileEntity(x, y, z);
        return tile == null ? null : Multipart.find(tile);
    }

    /** Its own class, so nothing from Forge Multipart is loaded without it. */
    private static final class Multipart {

        static ToggleablePart find(TileEntity tile) {
            if (tile instanceof TileMultipart) {
                for (Object part : ((TileMultipart) tile).jPartList()) {
                    if (part instanceof ToggleablePart) return (ToggleablePart) part;
                }
            }
            return null;
        }
    }
}
