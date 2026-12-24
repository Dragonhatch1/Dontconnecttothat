package com.xyrth.dontconnecttothat.mixins;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemLead;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.xyrth.dontconnecttothat.PaneConnections;

@Mixin(BlockFence.class)
public abstract class MixinBlockFence extends Block {

    protected MixinBlockFence(Material material) {
        super(material);
    }

    @Redirect(
        method = "addCollisionBoxesToList",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/BlockFence;canConnectFenceTo(Lnet/minecraft/world/IBlockAccess;III)Z"))
    private boolean dctt$collisionArms(BlockFence fence, IBlockAccess access, int nx, int ny, int nz, World world,
        int x, int y, int z) {
        return PaneConnections.fenceConnects(fence, access, nx, ny, nz, x, z);
    }

    @Redirect(
        method = "setBlockBoundsBasedOnState",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/BlockFence;canConnectFenceTo(Lnet/minecraft/world/IBlockAccess;III)Z"))
    private boolean dctt$boundsArms(BlockFence fence, IBlockAccess access, int nx, int ny, int nz, IBlockAccess world,
        int x, int y, int z) {
        return PaneConnections.fenceConnects(fence, access, nx, ny, nz, x, z);
    }

    /** Tying up leashed mobs uses the same click, so it goes first. */
    @Inject(method = "onBlockActivated", at = @At("HEAD"), cancellable = true)
    private void dctt$toggle(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY,
        float hitZ, CallbackInfoReturnable<Boolean> cir) {
        if (!PaneConnections.isSupported(this) || !player.isSneaking()
            || player.getHeldItem() != null
            || !player.capabilities.allowEdit) {
            return;
        }
        if (!world.isRemote && !ItemLead.func_150909_a(player, world, x, y, z)) {
            PaneConnections.toggle(world, x, y, z, side, hitX, hitZ);
        }
        cir.setReturnValue(true);
    }
}
