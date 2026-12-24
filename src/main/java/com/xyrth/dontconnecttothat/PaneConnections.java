package com.xyrth.dontconnecttothat;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockWall;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemLead;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Shared logic for panes, fences and walls, including other mods' subclasses. Each block can have a "disabled" bit per
 * horizontal side; a mask of 0 is vanilla behaviour. The masks are kept by {@link MaskStorage}.
 */
public final class PaneConnections {

    public static final float POST_MIN = 0.4375F;
    public static final float POST_MAX = 0.5625F;

    private static final ForgeDirection[] SIDES = { ForgeDirection.NORTH, ForgeDirection.SOUTH, ForgeDirection.WEST,
        ForgeDirection.EAST };

    private PaneConnections() {}

    private static int bit(ForgeDirection dir) {
        return 1 << (dir.ordinal() - 2);
    }

    public static boolean isSupported(IBlockAccess world, int x, int y, int z) {
        return family(world, x, y, z) != null;
    }

    /** What the thing at this position can link with, or null if it can't be toggled. */
    private static Object family(IBlockAccess world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        if (isPane(block)) return BlockPane.class;
        if (block instanceof BlockFence) return BlockFence.class;
        if (block instanceof BlockWall) return BlockWall.class;
        if (block instanceof ToggleableCurtain) return ToggleableCurtain.class;
        if (block instanceof ToggleableHedge) return ToggleableHedge.class;
        ToggleablePart part = MultipartParts.find(world, x, y, z);
        return part == null ? null : part.getClass();
    }

    private static boolean isPane(Block block) {
        return block instanceof BlockPane || block instanceof ToggleablePane;
    }

    private static boolean paneCanConnect(Block pane, IBlockAccess world, int nx, int y, int nz, ForgeDirection dir) {
        if (pane instanceof BlockPane) return ((BlockPane) pane).canPaneConnectTo(world, nx, y, nz, dir);
        return ((ToggleablePane) pane).canPaneConnectTo(world, nx, y, nz, dir);
    }

    /**
     * True if this block, or the supported block on that side, has turned the link off. Different families never link
     * to each other, so a neighbour's mask only counts within the same one.
     */
    public static boolean isSuppressed(IBlockAccess world, int x, int y, int z, ForgeDirection dir) {
        if ((MaskStorage.get(world, x, y, z) & bit(dir)) != 0) return true;
        int nx = x + dir.offsetX;
        int nz = z + dir.offsetZ;
        return (MaskStorage.get(world, nx, y, nz) & bit(dir.getOpposite())) != 0 && sameFamily(world, x, y, z, nx, nz);
    }

    private static boolean sameFamily(IBlockAccess world, int x, int y, int z, int nx, int nz) {
        Object family = family(world, x, y, z);
        return family != null && family == family(world, nx, y, nz);
    }

    /** Stands in for a pane's connection check, so mods that override it are covered too. */
    public static boolean paneConnects(BlockPane pane, IBlockAccess world, int nx, int y, int nz, ForgeDirection dir) {
        return !isSuppressed(world, nx - dir.offsetX, y, nz - dir.offsetZ, dir)
            && pane.canPaneConnectTo(world, nx, y, nz, dir);
    }

    /**
     * For fences and walls, whose connection checks get no side. nx and nz are the neighbour's coordinates, x and z the
     * block's own.
     */
    public static boolean isCutOff(IBlockAccess world, int nx, int y, int nz, int x, int z) {
        for (ForgeDirection dir : SIDES) {
            if (x + dir.offsetX == nx && z + dir.offsetZ == nz) return isSuppressed(world, x, y, z, dir);
        }
        return false;
    }

    private static boolean canConnect(World world, int x, int y, int z, ForgeDirection dir) {
        Block block = world.getBlock(x, y, z);
        int nx = x + dir.offsetX;
        int nz = z + dir.offsetZ;
        if (block instanceof BlockFence) return ((BlockFence) block).canConnectFenceTo(world, nx, y, nz);
        if (block instanceof BlockWall) return ((BlockWall) block).canConnectWallTo(world, nx, y, nz);
        if (isPane(block)) return paneCanConnect(block, world, nx, y, nz, dir);
        if (block instanceof ToggleableCurtain) {
            Block neighbor = world.getBlock(nx, y, nz);
            return neighbor == block || neighbor.isOpaqueCube();
        }
        if (block instanceof ToggleableHedge) return ((ToggleableHedge) block).canConnectFenceTo(world, nx, y, nz);
        ToggleablePart part = MultipartParts.find(world, x, y, z);
        return part != null && part.shouldConnect(nx, y, nz, dir.ordinal());
    }

    /** Multipart fences and walls keep their arms until told to work them out again. */
    static void refresh(World world, int x, int y, int z) {
        ToggleablePart part = MultipartParts.find(world, x, y, z);
        if (part != null) part.reloadShape();
    }

    /** True only if no side of a pane connects and at least one side is suppressed. */
    public static boolean isLonePost(Block pane, IBlockAccess world, int x, int y, int z) {
        boolean suppressed = false;
        for (ForgeDirection dir : SIDES) {
            if (isSuppressed(world, x, y, z, dir)) suppressed = true;
            else if (paneCanConnect(pane, world, x + dir.offsetX, y, z + dir.offsetZ, dir)) return false;
        }
        return suppressed;
    }

    /**
     * {@link #isLonePost} for renderers that only connect to blocks, not to solid sides, like Chisel's. Such a renderer
     * draws a full cross when nothing connects, which would show the sides that were turned off.
     */
    public static boolean isLonePostByBlock(BlockPane pane, IBlockAccess world, int x, int y, int z) {
        boolean suppressed = false;
        for (ForgeDirection dir : SIDES) {
            if (isSuppressed(world, x, y, z, dir)) suppressed = true;
            else if (pane.canPaneConnectToBlock(world.getBlock(x + dir.offsetX, y, z + dir.offsetZ))) return false;
        }
        return suppressed;
    }

    /**
     * What a pane renderer at x, y, z should see at nx, ny, nz: air where a turned off side means there is no arm to
     * join up with, either beside it or on the pane above or below.
     */
    public static Block blockSeenByPane(IBlockAccess world, int nx, int ny, int nz, int x, int y, int z) {
        Block block = world.getBlock(nx, ny, nz);
        if (nx == x && nz == z) {
            return block instanceof BlockPane && isLonePostByBlock((BlockPane) block, world, nx, ny, nz) ? Blocks.air
                : block;
        }
        for (ForgeDirection dir : SIDES) {
            if (x + dir.offsetX == nx && z + dir.offsetZ == nz) {
                return isSuppressed(world, x, ny, z, dir) ? Blocks.air : block;
            }
        }
        return block;
    }

    /**
     * Sneak + empty hand on a supported block toggles the side aimed at. Returns false for any other click, which then
     * behaves as it normally would. Only the server changes anything.
     */
    public static boolean handleClick(Block block, World world, int x, int y, int z, EntityPlayer player, int face,
        float hitX, float hitZ) {
        if (!player.isSneaking() || !isSupported(world, x, y, z)
            || player.getHeldItem() != null
            || !player.capabilities.allowEdit) {
            return false;
        }
        // Tying up leashed mobs uses the same click on a fence, so it goes first.
        if (!world.isRemote && !(block instanceof BlockFence && ItemLead.func_150909_a(player, world, x, y, z))) {
            toggle(world, x, y, z, face, hitX, hitZ);
        }
        return true;
    }

    private static void toggle(World world, int x, int y, int z, int face, float hitX, float hitZ) {
        ForgeDirection dir = chooseSide(world, x, y, z, ForgeDirection.getOrientation(face), hitX, hitZ);
        if (dir == null) return;

        int nx = x + dir.offsetX;
        int nz = z + dir.offsetZ;
        if (isSuppressed(world, x, y, z, dir)) {
            MaskStorage.set(world, x, y, z, MaskStorage.get(world, x, y, z) & ~bit(dir));
            if (sameFamily(world, x, y, z, nx, nz)) {
                int neighbourMask = MaskStorage.get(world, nx, y, nz);
                if (neighbourMask != 0) {
                    MaskStorage.set(world, nx, y, nz, neighbourMask & ~bit(dir.getOpposite()));
                }
            }
        } else if (canConnect(world, x, y, z, dir)) {
            MaskStorage.set(world, x, y, z, MaskStorage.get(world, x, y, z) | bit(dir));
        }
        refresh(world, x, y, z);
        refresh(world, nx, y, nz);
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
