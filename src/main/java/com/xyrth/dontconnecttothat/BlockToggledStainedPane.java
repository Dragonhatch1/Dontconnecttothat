package com.xyrth.dontconnecttothat;

import net.minecraft.block.BlockStainedGlassPane;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Hidden stained pane with some sides turned off. Metadata holds the colour, so the mask is fixed per block. It has no
 * item: every way of getting one gives the vanilla stained pane.
 */
public class BlockToggledStainedPane extends BlockStainedGlassPane {

    public final int mask;

    public BlockToggledStainedPane(int mask) {
        this.mask = mask;
        setHardness(0.3F);
        setStepSound(soundTypeGlass);
        setBlockName("thinStainedGlass");
        setBlockTextureName("glass");
        setCreativeTab(null);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Item getItem(World world, int x, int y, int z) {
        return Item.getItemFromBlock(Blocks.stained_glass_pane);
    }

    @Override
    protected ItemStack createStackedBlock(int meta) {
        return new ItemStack(Blocks.stained_glass_pane, 1, meta);
    }
}
