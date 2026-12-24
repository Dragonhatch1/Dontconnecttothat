package com.xyrth.dontconnecttothat.mixins.late;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.xyrth.dontconnecttothat.ShrinkableBox;

@Mixin(targets = "com.rwtema.extrautils.block.Box", remap = false)
public abstract class MixinExtraUtilsBox implements ShrinkableBox {

    @Shadow
    public float minX;

    @Shadow
    public float minZ;

    @Shadow
    public float maxX;

    @Shadow
    public float maxZ;

    @Override
    public void dctt$toPost() {
        minX = minZ;
        maxX = maxZ;
    }
}
