package com.xyrth.dontconnecttothat.mixins.late;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.xyrth.dontconnecttothat.PaneConnections;
import com.xyrth.dontconnecttothat.ToggleableHedge;

import binnie.extratrees.block.decor.BlockHedge;

/**
 * Extra Trees' hedge. Its connection check gets no side and only the neighbour's coordinates, so it's redirected where
 * the hedge's own position is known.
 */
@Mixin(targets = "binnie.extratrees.block.decor.BlockHedge")
public abstract class MixinBinnieHedge extends Block implements ToggleableHedge {

    protected MixinBinnieHedge(Material material) {
        super(material);
    }

    @Redirect(
        method = "addCollisionBoxesToList",
        at = @At(
            value = "INVOKE",
            target = "Lbinnie/extratrees/block/decor/BlockHedge;canConnectFenceTo(Lnet/minecraft/world/IBlockAccess;III)Z",
            remap = false))
    private boolean dctt$collisionArms(BlockHedge hedge, IBlockAccess access, int nx, int ny, int nz, World world,
        int x, int y, int z) {
        return !PaneConnections.isCutOff(access, nx, ny, nz, x, z) && hedge.canConnectFenceTo(access, nx, ny, nz);
    }

    @Redirect(
        method = "setBlockBoundsBasedOnState",
        at = @At(
            value = "INVOKE",
            target = "Lbinnie/extratrees/block/decor/BlockHedge;canConnectFenceTo(Lnet/minecraft/world/IBlockAccess;III)Z",
            remap = false))
    private boolean dctt$boundsArms(BlockHedge hedge, IBlockAccess access, int nx, int ny, int nz, IBlockAccess world,
        int x, int y, int z) {
        return !PaneConnections.isCutOff(access, nx, ny, nz, x, z) && hedge.canConnectFenceTo(access, nx, ny, nz);
    }
}
