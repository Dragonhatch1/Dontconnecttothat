package com.xyrth.dontconnecttothat.mixins;

import net.minecraft.block.BlockFence;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.xyrth.dontconnecttothat.PaneConnections;

@Mixin(BlockFence.class)
public abstract class MixinBlockFence {

    @Redirect(
        method = "addCollisionBoxesToList",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/BlockFence;canConnectFenceTo(Lnet/minecraft/world/IBlockAccess;III)Z"))
    private boolean dctt$collisionArms(BlockFence fence, IBlockAccess access, int nx, int ny, int nz, World world,
        int x, int y, int z) {
        return !PaneConnections.isCutOff(access, nx, ny, nz, x, z) && fence.canConnectFenceTo(access, nx, ny, nz);
    }

    @Redirect(
        method = "setBlockBoundsBasedOnState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/BlockFence;canConnectFenceTo(Lnet/minecraft/world/IBlockAccess;III)Z"))
    private boolean dctt$boundsArms(BlockFence fence, IBlockAccess access, int nx, int ny, int nz, IBlockAccess world,
        int x, int y, int z) {
        return !PaneConnections.isCutOff(access, nx, ny, nz, x, z) && fence.canConnectFenceTo(access, nx, ny, nz);
    }
}
