package com.xyrth.dontconnecttothat;

/** Added to every chunk by MixinChunk. Only the server's chunks are filled. */
public interface MaskedChunk {

    /** Position key to mask, see {@link MaskStorage#key}. */
    java.util.Map<Integer, Integer> dctt$getMasks();
}
