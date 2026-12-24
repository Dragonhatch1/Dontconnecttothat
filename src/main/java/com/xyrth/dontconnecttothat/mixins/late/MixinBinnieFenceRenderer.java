package com.xyrth.dontconnecttothat.mixins.late;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.xyrth.dontconnecttothat.PaneConnections;

import binnie.extratrees.block.decor.BlockFence;

/**
 * Extra Trees' fences extend BlockFence, so their shape is already handled, but they're drawn by their own renderer.
 */
@Mixin(targets = "binnie.extratrees.block.decor.FenceRenderer", remap = false)
public abstract class MixinBinnieFenceRenderer {

    @Redirect(
        method = "renderWorldBlock",
        at = @At(
            value = "INVOKE",
            target = "Lbinnie/extratrees/block/decor/BlockFence;canConnectFenceTo(Lnet/minecraft/world/IBlockAccess;III)Z",
            remap = true))
    private boolean dctt$arms(BlockFence fence, IBlockAccess access, int nx, int ny, int nz, IBlockAccess world, int x,
        int y, int z, Block block, int modelId, RenderBlocks renderer) {
        return !PaneConnections.isCutOff(access, nx, ny, nz, x, z) && fence.canConnectFenceTo(access, nx, ny, nz);
    }
}
