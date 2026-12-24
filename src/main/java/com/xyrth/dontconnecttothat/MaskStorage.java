package com.xyrth.dontconnecttothat;

import java.util.Map;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.event.world.ChunkDataEvent;
import net.minecraftforge.event.world.ChunkWatchEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

/**
 * Where the disabled sides are kept: beside the chunk, not in block metadata, so any block can have them. The server
 * stores them on its chunks, saves them in the chunk NBT and sends them to the players watching the chunk.
 */
public final class MaskStorage {

    private static final String NBT_KEY = "dontconnecttothat:masks";

    private static SimpleNetworkWrapper network;

    static void init() {
        network = NetworkRegistry.INSTANCE.newSimpleChannel(DontConnectToThat.MODID);
        network.registerMessage(MaskMessage.Handler.class, MaskMessage.class, 0, Side.CLIENT);
    }

    /** Position within a chunk, 16 bits. */
    public static int key(int x, int y, int z) {
        return y << 8 | (z & 15) << 4 | (x & 15);
    }

    /** A key and its mask in one int, for NBT and packets. */
    static int pack(int key, int mask) {
        return mask << 16 | key;
    }

    static int get(IBlockAccess access, int x, int y, int z) {
        if (y < 0 || y > 255) return 0;
        if (access instanceof World && !((World) access).isRemote) {
            // Other mods' fake worlds may have no chunk provider, and never have masks.
            if (!(access instanceof WorldServer)) return 0;
            World world = (World) access;
            if (!world.blockExists(x, y, z)) return 0;
            Integer mask = masks(world.getChunkFromBlockCoords(x, z)).get(key(x, y, z));
            return mask == null ? 0 : mask;
        }
        // The client world, or a renderer's copy of it.
        return DontConnectToThat.proxy.getClientMask(access, x, y, z);
    }

    /** Server side only. */
    static void set(World world, int x, int y, int z, int mask) {
        Chunk chunk = world.getChunkFromBlockCoords(x, z);
        int key = key(x, y, z);
        if (mask == 0) masks(chunk).remove(key);
        else masks(chunk).put(key, mask);
        chunk.setChunkModified();
        sendChange(chunk, key, mask);
    }

    /** Server side only. Called before a position gets a different block, which must not inherit the mask. */
    public static void onBlockReplaced(Chunk chunk, int localX, int y, int localZ) {
        int key = key(localX, y, localZ);
        if (masks(chunk).remove(key) != null) sendChange(chunk, key, 0);
    }

    private static Map<Integer, Integer> masks(Chunk chunk) {
        return ((MaskedChunk) chunk).dctt$getMasks();
    }

    private static void sendChange(Chunk chunk, int key, int mask) {
        if (!(chunk.worldObj instanceof WorldServer)) return;
        WorldServer world = (WorldServer) chunk.worldObj;
        MaskMessage message = new MaskMessage(
            world.provider.dimensionId,
            chunk.xPosition,
            chunk.zPosition,
            false,
            new int[] { pack(key, mask) });
        for (Object player : world.playerEntities) {
            if (player instanceof EntityPlayerMP && world.getPlayerManager()
                .isPlayerWatchingChunk((EntityPlayerMP) player, chunk.xPosition, chunk.zPosition)) {
                network.sendTo(message, (EntityPlayerMP) player);
            }
        }
    }

    public static final class Events {

        @SubscribeEvent
        public void onSave(ChunkDataEvent.Save event) {
            int[] data = packAll(event.getChunk());
            if (data.length > 0) event.getData()
                .setIntArray(NBT_KEY, data);
        }

        @SubscribeEvent
        public void onLoad(ChunkDataEvent.Load event) {
            for (int packed : event.getData()
                .getIntArray(NBT_KEY)) {
                masks(event.getChunk()).put(packed & 0xFFFF, packed >>> 16);
            }
        }

        @SubscribeEvent
        public void onWatch(ChunkWatchEvent.Watch event) {
            EntityPlayer player = event.player;
            Chunk chunk = player.worldObj.getChunkFromChunkCoords(event.chunk.chunkXPos, event.chunk.chunkZPos);
            int[] data = packAll(chunk);
            if (data.length == 0) return;
            network.sendTo(
                new MaskMessage(player.worldObj.provider.dimensionId, chunk.xPosition, chunk.zPosition, true, data),
                event.player);
        }

        private static int[] packAll(Chunk chunk) {
            Map<Integer, Integer> masks = masks(chunk);
            int[] data = new int[masks.size()];
            int i = 0;
            for (Map.Entry<Integer, Integer> entry : masks.entrySet()) {
                data[i++] = pack(entry.getKey(), entry.getValue());
            }
            return data;
        }
    }
}
