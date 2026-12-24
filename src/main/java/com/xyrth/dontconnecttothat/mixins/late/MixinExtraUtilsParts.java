package com.xyrth.dontconnecttothat.mixins.late;

import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.xyrth.dontconnecttothat.PaneConnections;
import com.xyrth.dontconnecttothat.ToggleablePart;

import codechicken.multipart.TMultiPart;

/** Extra Utilities' fence and wall microblocks. Collision and rendering follow what this check returns. */
@Mixin(
    targets = { "com.rwtema.extrautils.multipart.microblock.PartFence",
        "com.rwtema.extrautils.multipart.microblock.PartWall" },
    remap = false)
public abstract class MixinExtraUtilsParts implements ToggleablePart {

    @Inject(method = "shouldConnect", at = @At("HEAD"), cancellable = true)
    private void dctt$checkDisabled(int x, int y, int z, int dir, CallbackInfoReturnable<Boolean> cir) {
        ForgeDirection side = ForgeDirection.getOrientation(dir);
        if (side.offsetY != 0) return;
        World world = ((TMultiPart) (Object) this).world();
        if (PaneConnections.isSuppressed(world, x - side.offsetX, y, z - side.offsetZ, side)) {
            cir.setReturnValue(false);
        }
    }
}
