package com.xyrth.dontconnecttothat;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.client.Minecraft;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.event.world.WorldEvent;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Keeps the client's copy of the masks. Concurrent maps, because chunks may be built off the main thread. */
public class ClientProxy extends CommonProxy {

    /** Dimension to chunk to position key to mask. */
    private final Map<Integer, Map<Long, Map<Integer, Integer>>> dimensions = new ConcurrentHashMap<>();

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MinecraftForge.EVENT_BUS.register(this);
        FMLCommonHandler.instance()
            .bus()
            .register(this);
    }

    @Override
    int getClientMask(IBlockAccess access, int x, int y, int z) {
        World world = access instanceof World ? (World) access : Minecraft.getMinecraft().theWorld;
        if (world == null) return 0;
        Map<Long, Map<Integer, Integer>> chunks = dimensions.get(world.provider.dimensionId);
        if (chunks == null) return 0;
        Map<Integer, Integer> masks = chunks.get(chunkKey(x >> 4, z >> 4));
        if (masks == null) return 0;
        Integer mask = masks.get(MaskStorage.key(x, y, z));
        return mask == null ? 0 : mask;
    }

    private static long chunkKey(int chunkX, int chunkZ) {
        return (long) chunkX << 32 | chunkZ & 0xFFFFFFFFL;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MaskMessage message;
        while ((message = MaskMessage.RECEIVED.poll()) != null) apply(message);
    }

    private void apply(MaskMessage message) {
        // The chunk or world may have been unloaded since the message arrived; storing it now would leave stale masks.
        World world = Minecraft.getMinecraft().theWorld;
        if (world == null || world.provider.dimensionId != message.dimension) return;
        // An unloaded chunk is an EmptyChunk here; the client's chunkExists is always true.
        if (world.getChunkFromChunkCoords(message.chunkX, message.chunkZ)
            .isEmpty()) return;

        Map<Integer, Integer> masks = dimensions.computeIfAbsent(message.dimension, d -> new ConcurrentHashMap<>())
            .computeIfAbsent(chunkKey(message.chunkX, message.chunkZ), c -> new ConcurrentHashMap<>());
        if (message.snapshot) masks.clear();

        for (int packed : message.entries) {
            int key = packed & 0xFFFF;
            int mask = packed >>> 16;
            if (mask == 0) masks.remove(key);
            else masks.put(key, mask);

            int x = (message.chunkX << 4) + (key & 15);
            int y = key >> 8;
            int z = (message.chunkZ << 4) + (key >> 4 & 15);
            PaneConnections.refresh(world, x, y, z);
            for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
                if (dir.offsetY == 0) PaneConnections.refresh(world, x + dir.offsetX, y, z + dir.offsetZ);
            }
            world.markBlockRangeForRenderUpdate(x - 1, y - 1, z - 1, x + 1, y + 1, z + 1);
        }
    }

    @SubscribeEvent
    public void onChunkUnload(ChunkEvent.Unload event) {
        if (!event.world.isRemote) return;
        Chunk chunk = event.getChunk();
        Map<Long, Map<Integer, Integer>> chunks = dimensions.get(event.world.provider.dimensionId);
        if (chunks != null) chunks.remove(chunkKey(chunk.xPosition, chunk.zPosition));
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        if (event.world.isRemote) dimensions.remove(event.world.provider.dimensionId);
    }
}
