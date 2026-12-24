package com.xyrth.dontconnecttothat.mixins;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.management.ItemInWorldManager;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.xyrth.dontconnecttothat.PaneConnections;

/** Does the toggle. Hooked here, not on the blocks, so subclasses with their own click handling are covered. */
@Mixin(ItemInWorldManager.class)
public abstract class MixinItemInWorldManager {

    @Redirect(
        method = "activateBlockOrUseItem",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/Block;onBlockActivated(Lnet/minecraft/world/World;IIILnet/minecraft/entity/player/EntityPlayer;IFFF)Z"))
    private boolean dctt$toggle(Block block, World world, int x, int y, int z, EntityPlayer player, int side,
        float hitX, float hitY, float hitZ) {
        return PaneConnections.handleClick(block, world, x, y, z, player, side, hitX, hitZ)
            || block.onBlockActivated(world, x, y, z, player, side, hitX, hitY, hitZ);
    }
}
