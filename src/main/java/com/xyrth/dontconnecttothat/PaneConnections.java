package com.xyrth.dontconnecttothat;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockPane;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import cpw.mods.fml.common.registry.GameRegistry;

/**
 * Shared logic for panes and fences. Each one keeps a "disabled" bit per horizontal side; a mask of 0 is vanilla
 * behaviour. For clear panes, iron bars and fences the mask is the block metadata. Stained panes need their metadata
 * for the colour, so each non-zero mask is a separate hidden block.
 */
public final class PaneConnections {

    public static final float POST_MIN = 0.4375F;
    public static final float POST_MAX = 0.5625F;

    private static final ForgeDirection[] SIDES = { ForgeDirection.NORTH, ForgeDirection.SOUTH, ForgeDirection.WEST,
        ForgeDirection.EAST };

    /** Indexed by mask; index 0 stays empty because that is the vanilla block. */
    private static final Block[] TOGGLED_STAINED = new Block[16];

    private PaneConnections() {}

    static void registerBlocks() {
        for (int mask = 1; mask < TOGGLED_STAINED.length; mask++) {
            TOGGLED_STAINED[mask] = new BlockToggledStainedPane(mask);
            GameRegistry.registerBlock(TOGGLED_STAINED[mask], null, "toggled_stained_pane_" + mask);
        }
    }

    private static int bit(ForgeDirection dir) {
        return 1 << (dir.ordinal() - 2);
    }

    public static boolean isSupported(Block block) {
        return storesMaskInMeta(block) || block == Blocks.stained_glass_pane
            || block instanceof BlockToggledStainedPane;
    }

    public static boolean storesMaskInMeta(Block block) {
        return block == Blocks.glass_pane || block == Blocks.iron_bars || isFence(block);
    }

    private static boolean isFence(Block block) {
        return block == Blocks.fence || block == Blocks.nether_brick_fence;
    }

    private static int getMask(IBlockAccess world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        if (storesMaskInMeta(block)) return world.getBlockMetadata(x, y, z) & 15;
        if (block instanceof BlockToggledStainedPane) return ((BlockToggledStainedPane) block).mask;
        return 0;
    }

    private static void setMask(World world, int x, int y, int z, int mask) {
        // Flag 2 syncs to clients; the re-render it triggers also covers the neighbouring blocks.
        if (storesMaskInMeta(world.getBlock(x, y, z))) {
            world.setBlockMetadataWithNotify(x, y, z, mask, 2);
        } else {
            Block variant = mask == 0 ? Blocks.stained_glass_pane : TOGGLED_STAINED[mask];
            world.setBlock(x, y, z, variant, world.getBlockMetadata(x, y, z), 2);
        }
    }

    /**
     * True if this block, or the supported block on that side, has turned the link off. Panes and fences never link to
     * each other, so a neighbour's mask only counts within the same family.
     */
    public static boolean isSuppressed(IBlockAccess world, int x, int y, int z, ForgeDirection dir) {
        if ((getMask(world, x, y, z) & bit(dir)) != 0) return true;
        int nx = x + dir.offsetX;
        int nz = z + dir.offsetZ;
        return sameFamily(world.getBlock(x, y, z), world.getBlock(nx, y, nz))
            && (getMask(world, nx, y, nz) & bit(dir.getOpposite())) != 0;
    }

    private static boolean sameFamily(Block a, Block b) {
        return isFence(a) == isFence(b);
    }

    /**
     * Stands in for the fence's own connection check, which gets no side. nx and nz are the neighbour's coordinates, x
     * and z the fence's.
     */
    public static boolean fenceConnects(BlockFence fence, IBlockAccess world, int nx, int y, int nz, int x, int z) {
        if (isFence(fence)) {
            for (ForgeDirection dir : SIDES) {
                if (x + dir.offsetX == nx && z + dir.offsetZ == nz && isSuppressed(world, x, y, z, dir)) return false;
            }
        }
        return fence.canConnectFenceTo(world, nx, y, nz);
    }

    private static boolean canConnect(Block block, World world, int nx, int y, int nz, ForgeDirection dir) {
        if (block instanceof BlockFence) return ((BlockFence) block).canConnectFenceTo(world, nx, y, nz);
        return ((BlockPane) block).canPaneConnectTo(world, nx, y, nz, dir);
    }

    /** True only if no side connects and at least one side is suppressed. */
    public static boolean isLonePost(BlockPane pane, IBlockAccess world, int x, int y, int z) {
        if (!isSupported(pane)) return false;
        boolean suppressed = false;
        for (ForgeDirection dir : SIDES) {
            if (isSuppressed(world, x, y, z, dir)) suppressed = true;
            else if (pane.canPaneConnectTo(world, x + dir.offsetX, y, z + dir.offsetZ, dir)) return false;
        }
        return suppressed;
    }

    /** Server side only. Turns the side the player aimed at on or off. */
    public static void toggle(World world, int x, int y, int z, int face, float hitX, float hitZ) {
        Block block = world.getBlock(x, y, z);
        if (!isSupported(block)) return;
        ForgeDirection dir = chooseSide(world, x, y, z, ForgeDirection.getOrientation(face), hitX, hitZ);
        if (dir == null) return;

        int nx = x + dir.offsetX;
        int nz = z + dir.offsetZ;
        if (isSuppressed(world, x, y, z, dir)) {
            setMask(world, x, y, z, getMask(world, x, y, z) & ~bit(dir));
            Block neighbour = world.getBlock(nx, y, nz);
            if (isSupported(neighbour) && sameFamily(block, neighbour)) {
                setMask(world, nx, y, nz, getMask(world, nx, y, nz) & ~bit(dir.getOpposite()));
            }
        } else if (canConnect(block, world, nx, y, nz, dir)) {
            setMask(world, x, y, z, getMask(world, x, y, z) | bit(dir));
        }
    }

    /** The hit position arrives rounded down to 1/16 of a block, hence the 1/32 tolerance. */
    private static ForgeDirection chooseSide(World world, int x, int y, int z, ForgeDirection face, float hitX,
        float hitZ) {
        float dx = hitX - 0.5F;
        float dz = hitZ - 0.5F;

        // A click near the middle of a horizontal face targets that face. This is how a side is turned back on, since
        // the selection box is flush with the post on any side that isn't connected.
        if (face.offsetX != 0 || face.offsetZ != 0) {
            float along = face.offsetX == 0 ? dx : dz;
            float limit = (isSuppressed(world, x, y, z, face) ? 0.1875F : 0.125F) + 0.03125F;
            if (Math.abs(along) <= limit) return face;
        }

        if (Math.abs(dx) < 0.07F && Math.abs(dz) < 0.07F) return null;
        if (Math.abs(dx) > Math.abs(dz)) return dx > 0 ? ForgeDirection.EAST : ForgeDirection.WEST;
        return dz > 0 ? ForgeDirection.SOUTH : ForgeDirection.NORTH;
    }
}
