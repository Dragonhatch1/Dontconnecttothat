package com.xyrth.dontconnecttothat.mixins;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockPane;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.xyrth.dontconnecttothat.PaneConnections;

@Mixin(BlockPane.class)
public abstract class MixinBlockPane extends Block {

    protected MixinBlockPane(Material material) {
        super(material);
    }

    /**
     * For mods' own renderers, which call this directly. x, y, z are the neighbour's coordinates. Forge added this
     * method, so it has no obfuscated name.
     */
    @Inject(method = "canPaneConnectTo", at = @At("HEAD"), cancellable = true, remap = false)
    private void dctt$checkDisabled(IBlockAccess world, int x, int y, int z, ForgeDirection dir,
        CallbackInfoReturnable<Boolean> cir) {
        int px = x - dir.offsetX;
        int pz = z - dir.offsetZ;
        if (world.getBlock(px, y, pz) == this && PaneConnections.isSuppressed(world, px, y, pz, dir)) {
            cir.setReturnValue(false);
        }
    }

    @Redirect(
        method = { "setBlockBoundsBasedOnState", "addCollisionBoxesToList" },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/BlockPane;canPaneConnectTo(Lnet/minecraft/world/IBlockAccess;IIILnet/minecraftforge/common/util/ForgeDirection;)Z",
            remap = false))
    private boolean dctt$arms(BlockPane pane, IBlockAccess world, int nx, int y, int nz, ForgeDirection dir) {
        return PaneConnections.paneConnects(pane, world, nx, y, nz, dir);
    }

    @Inject(method = "setBlockBoundsBasedOnState", at = @At("HEAD"), cancellable = true)
    private void dctt$lonePostBounds(IBlockAccess world, int x, int y, int z, CallbackInfo ci) {
        if (PaneConnections.isLonePost((BlockPane) (Object) this, world, x, y, z)) {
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
        if (PaneConnections.isLonePost((BlockPane) (Object) this, world, x, y, z)) {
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
}
