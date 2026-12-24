package com.xyrth.dontconnecttothat.mixins;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.xyrth.dontconnecttothat.MaskStorage;
import com.xyrth.dontconnecttothat.MaskedChunk;

@Mixin(Chunk.class)
public abstract class MixinChunk implements MaskedChunk {

    @Shadow
    public World worldObj;

    @Shadow
    public abstract Block getBlock(int x, int y, int z);

    @Unique
    private final Map<Integer, Integer> dctt$masks = new ConcurrentHashMap<>();

    @Override
    public Map<Integer, Integer> dctt$getMasks() {
        return dctt$masks;
    }

    /** setBlock. A change of metadata alone keeps the mask. */
    @Inject(method = "func_150807_a", at = @At("HEAD"))
    private void dctt$forgetMask(int x, int y, int z, Block block, int meta, CallbackInfoReturnable<Boolean> cir) {
        if (!dctt$masks.isEmpty() && !worldObj.isRemote && getBlock(x, y, z) != block) {
            MaskStorage.onBlockReplaced((Chunk) (Object) this, x, y, z);
        }
    }
}
