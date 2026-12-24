package com.xyrth.dontconnecttothat.mixins.late;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.xyrth.dontconnecttothat.PaneConnections;

import binnie.extratrees.block.decor.BlockHedge;

@Mixin(targets = "binnie.extratrees.block.decor.HedgeRenderer", remap = false)
public abstract class MixinBinnieHedgeRenderer {

    @Redirect(
        method = "renderWorldBlock",
        at = @At(
            value = "INVOKE",
            target = "Lbinnie/extratrees/block/decor/BlockHedge;canConnectFenceTo(Lnet/minecraft/world/IBlockAccess;III)Z"))
    private boolean dctt$arms(BlockHedge hedge, IBlockAccess access, int nx, int ny, int nz, IBlockAccess world, int x,
        int y, int z, Block block, int modelId, RenderBlocks renderer) {
        return !PaneConnections.isCutOff(access, nx, ny, nz, x, z) && hedge.canConnectFenceTo(access, nx, ny, nz);
    }
}
