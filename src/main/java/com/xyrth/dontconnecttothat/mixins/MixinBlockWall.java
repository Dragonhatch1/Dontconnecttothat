package com.xyrth.dontconnecttothat.mixins;

import net.minecraft.block.BlockWall;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.xyrth.dontconnecttothat.PaneConnections;

@Mixin(BlockWall.class)
public abstract class MixinBlockWall {

    /** Collision goes through this too: walls call it and then raise the box. */
    @Redirect(
        method = "setBlockBoundsBasedOnState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/BlockWall;canConnectWallTo(Lnet/minecraft/world/IBlockAccess;III)Z"))
    private boolean dctt$boundsArms(BlockWall wall, IBlockAccess access, int nx, int ny, int nz, IBlockAccess world,
        int x, int y, int z) {
        return !PaneConnections.isCutOff(access, nx, ny, nz, x, z) && wall.canConnectWallTo(access, nx, ny, nz);
    }
}
