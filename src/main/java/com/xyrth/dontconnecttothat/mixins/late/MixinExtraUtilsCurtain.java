package com.xyrth.dontconnecttothat.mixins.late;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.xyrth.dontconnecttothat.PaneConnections;
import com.xyrth.dontconnecttothat.ShrinkableBox;
import com.xyrth.dontconnecttothat.ToggleableCurtain;

/** Extra Utilities' curtain. Its shape, for collision and rendering, is built in one method. */
@Mixin(targets = "com.rwtema.extrautils.block.BlockCurtain", remap = false)
public abstract class MixinExtraUtilsCurtain implements ToggleableCurtain {

    @Redirect(
        method = "getClothModel",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/IBlockAccess;getBlock(III)Lnet/minecraft/block/Block;",
            remap = true))
    private Block dctt$neighbour(IBlockAccess access, int nx, int ny, int nz, IBlockAccess world, int x, int y, int z,
        float halfWidth) {
        for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            if (dir.offsetY == 0 && x + dir.offsetX == nx && z + dir.offsetZ == nz) {
                if (PaneConnections.isSuppressed(world, x, y, z, dir)) return Blocks.air;
            }
        }
        return access.getBlock(nx, ny, nz);
    }

    /** With no arms the curtain is a cross of two boxes. Turned off sides make it a post instead. */
    @Inject(method = "getClothModel", at = @At("RETURN"))
    private void dctt$lonePost(IBlockAccess world, int x, int y, int z, float halfWidth,
        CallbackInfoReturnable<List<?>> cir) {
        boolean suppressed = false;
        for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            if (dir.offsetY != 0) continue;
            if (PaneConnections.isSuppressed(world, x, y, z, dir)) {
                suppressed = true;
                continue;
            }
            Block neighbor = world.getBlock(x + dir.offsetX, y, z + dir.offsetZ);
            if (neighbor == (Object) this || neighbor.isOpaqueCube()) return;
        }
        if (!suppressed) return;
        List<?> boxes = cir.getReturnValue();
        boxes.remove(1);
        ((ShrinkableBox) boxes.get(0)).dctt$toPost();
    }
}
