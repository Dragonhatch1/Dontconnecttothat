package com.xyrth.dontconnecttothat.mixins.late;

import net.minecraft.block.Block;
import net.minecraft.block.BlockPane;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.xyrth.dontconnecttothat.PaneConnections;
import com.xyrth.dontconnecttothat.PanePost;

/** Chisel's panes have their own renderer, which decides the arms from the neighbouring blocks alone. */
@Mixin(targets = "team.chisel.client.render.RendererCTMPane", remap = false)
public abstract class MixinChiselPaneRenderer {

    @Inject(method = "renderWorldBlock", at = @At("HEAD"), cancellable = true)
    private void dctt$lonePost(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer,
        CallbackInfoReturnable<Boolean> cir) {
        BlockPane pane = (BlockPane) block;
        if (PaneConnections.isLonePostByBlock(pane, world, x, y, z)) {
            PanePost.render(
                world,
                pane,
                x,
                y,
                z,
                renderer.hasOverrideBlockTexture() ? renderer.overrideBlockTexture
                    : pane.getIcon(0, world.getBlockMetadata(x, y, z)));
            cir.setReturnValue(true);
        }
    }

    /** Every neighbour the renderer looks at: the four sides, above, below and their diagonals. */
    @Redirect(
        method = "renderWorldBlock",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/IBlockAccess;getBlock(III)Lnet/minecraft/block/Block;",
            remap = true))
    private Block dctt$neighbour(IBlockAccess access, int nx, int ny, int nz, IBlockAccess world, int x, int y, int z,
        Block block, int modelId, RenderBlocks renderer) {
        return PaneConnections.blockSeenByPane(access, nx, ny, nz, x, y, z);
    }
}
