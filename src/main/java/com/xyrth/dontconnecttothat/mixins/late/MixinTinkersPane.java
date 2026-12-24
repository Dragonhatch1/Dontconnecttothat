package com.xyrth.dontconnecttothat.mixins.late;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.xyrth.dontconnecttothat.PaneConnections;
import com.xyrth.dontconnecttothat.ToggleablePane;

/** Tinkers' Construct's clear and stained panes connect like panes but don't extend BlockPane. */
@Mixin(targets = "tconstruct.smeltery.blocks.GlassPaneConnected")
public abstract class MixinTinkersPane extends Block implements ToggleablePane {

    protected MixinTinkersPane(Material material) {
        super(material);
    }

    /** Collision, bounds and the renderer all ask this. x, y, z are the neighbour's coordinates. */
    @Inject(method = "canPaneConnectTo", at = @At("HEAD"), cancellable = true, remap = false)
    private void dctt$checkDisabled(IBlockAccess world, int x, int y, int z, ForgeDirection dir,
        CallbackInfoReturnable<Boolean> cir) {
        int px = x - dir.offsetX;
        int pz = z - dir.offsetZ;
        if (world.getBlock(px, y, pz) == this && PaneConnections.isSuppressed(world, px, y, pz, dir)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "setBlockBoundsBasedOnState", at = @At("HEAD"), cancellable = true)
    private void dctt$lonePostBounds(IBlockAccess world, int x, int y, int z, CallbackInfo ci) {
        if (PaneConnections.isLonePost(this, world, x, y, z)) {
            setBlockBounds(
                PaneConnections.POST_MIN,
                0.0F,
                PaneConnections.POST_MIN,
                PaneConnections.POST_MAX,
                1.0F,
                PaneConnections.POST_MAX);
            ci.cancel();
        }
    }

    @SuppressWarnings("unchecked")
    @Inject(method = "addCollisionBoxesToList", at = @At("HEAD"), cancellable = true)
    private void dctt$lonePostCollision(World world, int x, int y, int z, AxisAlignedBB mask, List<?> list,
        Entity collider, CallbackInfo ci) {
        if (PaneConnections.isLonePost(this, world, x, y, z)) {
            AxisAlignedBB post = AxisAlignedBB.getBoundingBox(
                x + PaneConnections.POST_MIN,
                y,
                z + PaneConnections.POST_MIN,
                x + PaneConnections.POST_MAX,
                y + 1,
                z + PaneConnections.POST_MAX);
            if (mask.intersectsWith(post)) ((List<AxisAlignedBB>) list).add(post);
            ci.cancel();
        }
    }

    /**
     * Which top or bottom pieces show against the block above or below. A post there only covers the centre, so every
     * arm of this pane is left showing. The bits are the class's SEGMENT constants.
     */
    @Inject(method = "getVisibleVerticalSegments", at = @At("RETURN"), cancellable = true, remap = false)
    private void dctt$capsAgainstPost(IBlockAccess world, int x, int y, int z, int dy, boolean north, boolean south,
        boolean west, boolean east, CallbackInfoReturnable<Integer> cir) {
        if (world.getBlock(x, y + dy, z) == this && PaneConnections.isLonePost(this, world, x, y + dy, z)) {
            int arms = (north ? 2 : 0) | (south ? 4 : 0) | (west ? 8 : 0) | (east ? 16 : 0);
            cir.setReturnValue(cir.getReturnValueI() & 32 | arms);
        }
    }
}
