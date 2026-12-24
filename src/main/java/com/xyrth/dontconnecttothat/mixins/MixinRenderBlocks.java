package com.xyrth.dontconnecttothat.mixins;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockStainedGlassPane;
import net.minecraft.block.BlockWall;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.xyrth.dontconnecttothat.PaneConnections;
import com.xyrth.dontconnecttothat.PanePost;

// Above the default priority so the fence redirect also applies to Angelica's overwrite of renderBlockFence.
@Mixin(value = RenderBlocks.class, priority = 1100)
public abstract class MixinRenderBlocks {

    @Shadow
    public IBlockAccess blockAccess;

    @Shadow
    public IIcon overrideBlockTexture;

    @Shadow
    public abstract boolean hasOverrideBlockTexture();

    /** Iron bars and other panes using this renderer. */
    @Inject(method = "renderBlockPane", at = @At("HEAD"), cancellable = true)
    private void dctt$renderBars(BlockPane block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (PaneConnections.isLonePost(block, blockAccess, x, y, z)) {
            dctt$drawPost(block, x, y, z);
            cir.setReturnValue(true);
        }
    }

    /** Clear and stained glass panes. */
    @Inject(method = "renderBlockStainedGlassPane", at = @At("HEAD"), cancellable = true)
    private void dctt$renderGlass(Block block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (block instanceof BlockPane && PaneConnections.isLonePost((BlockPane) block, blockAccess, x, y, z)) {
            dctt$drawPost((BlockPane) block, x, y, z);
            cir.setReturnValue(true);
        }
    }

    @Redirect(
        method = { "renderBlockPane", "renderBlockStainedGlassPane" },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/BlockPane;canPaneConnectTo(Lnet/minecraft/world/IBlockAccess;IIILnet/minecraftforge/common/util/ForgeDirection;)Z",
            remap = false))
    private boolean dctt$paneArms(BlockPane pane, IBlockAccess world, int nx, int ny, int nz, ForgeDirection dir) {
        return PaneConnections.paneConnects(pane, world, nx, ny, nz, dir);
    }

    @Redirect(
        method = "renderBlockFence",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/BlockFence;canConnectFenceTo(Lnet/minecraft/world/IBlockAccess;III)Z"))
    private boolean dctt$fenceArms(BlockFence fence, IBlockAccess world, int nx, int ny, int nz, BlockFence block,
        int x, int y, int z) {
        return !PaneConnections.isCutOff(world, nx, ny, nz, x, z) && fence.canConnectFenceTo(world, nx, ny, nz);
    }

    @Redirect(
        method = "renderBlockWall",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/BlockWall;canConnectWallTo(Lnet/minecraft/world/IBlockAccess;III)Z"))
    private boolean dctt$wallArms(BlockWall wall, IBlockAccess world, int nx, int ny, int nz, BlockWall block, int x,
        int y, int z) {
        return !PaneConnections.isCutOff(world, nx, ny, nz, x, z) && wall.canConnectWallTo(world, nx, ny, nz);
    }

    private void dctt$drawPost(BlockPane block, int x, int y, int z) {
        // The edge texture: the main glass texture is mostly transparent in the middle.
        IIcon icon;
        if (hasOverrideBlockTexture()) {
            icon = overrideBlockTexture;
        } else if (block instanceof BlockStainedGlassPane) {
            icon = ((BlockStainedGlassPane) block).func_150104_b(blockAccess.getBlockMetadata(x, y, z));
        } else {
            icon = block.func_150097_e();
        }
        PanePost.render(blockAccess, block, x, y, z, icon);
    }
}
