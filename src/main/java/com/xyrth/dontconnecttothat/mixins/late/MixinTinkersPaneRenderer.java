package com.xyrth.dontconnecttothat.mixins.late;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.xyrth.dontconnecttothat.PaneConnections;
import com.xyrth.dontconnecttothat.PanePost;

/** The arms already follow the toggles through the block. This adds the post and the texture borders. */
@Mixin(targets = "tconstruct.smeltery.model.PaneConnectedRender", remap = false)
public abstract class MixinTinkersPaneRenderer {

    /** The renderer draws a full cross when nothing connects, which would show the sides that were turned off. */
    @Inject(method = "renderWorldBlock", at = @At("HEAD"), cancellable = true)
    private void dctt$lonePost(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer,
        CallbackInfoReturnable<Boolean> cir) {
        if (PaneConnections.isLonePost(block, world, x, y, z)) {
            PanePost.render(
                world,
                block,
                x,
                y,
                z,
                renderer.hasOverrideBlockTexture() ? renderer.overrideBlockTexture : block.getIcon(world, x, y, z, 0));
            cir.setReturnValue(true);
        }
    }

    /** The neighbours that decide where the glass texture has no border. */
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
