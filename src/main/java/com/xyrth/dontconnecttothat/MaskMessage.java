package com.xyrth.dontconnecttothat;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Server to client: either every mask in a chunk (snapshot) or single changes, where mask 0 removes. */
public class MaskMessage implements IMessage {

    /** Filled on the network thread, drained by the client on its main thread. */
    static final Queue<MaskMessage> RECEIVED = new ConcurrentLinkedQueue<>();

    int dimension;
    int chunkX;
    int chunkZ;
    boolean snapshot;
    int[] entries;

    public MaskMessage() {}

    MaskMessage(int dimension, int chunkX, int chunkZ, boolean snapshot, int[] entries) {
        this.dimension = dimension;
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.snapshot = snapshot;
        this.entries = entries;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(dimension);
        buf.writeInt(chunkX);
        buf.writeInt(chunkZ);
        buf.writeBoolean(snapshot);
        buf.writeInt(entries.length);
        for (int entry : entries) buf.writeInt(entry);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        dimension = buf.readInt();
        chunkX = buf.readInt();
        chunkZ = buf.readInt();
        snapshot = buf.readBoolean();
        // Forge decodes this on the server too, so a client could send any count.
        int count = buf.readInt();
        if (count < 0 || count > buf.readableBytes() / 4) {
            throw new IllegalArgumentException("Bad mask count: " + count);
        }
        entries = new int[count];
        for (int i = 0; i < entries.length; i++) entries[i] = buf.readInt();
    }

    public static class Handler implements IMessageHandler<MaskMessage, IMessage> {

        @Override
        public IMessage onMessage(MaskMessage message, MessageContext ctx) {
            RECEIVED.add(message);
            return null;
        }
    }
}
