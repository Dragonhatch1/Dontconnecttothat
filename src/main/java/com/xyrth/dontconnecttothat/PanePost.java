package com.xyrth.dontconnecttothat;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

/** Draws the post of a pane that has sides turned off and no side connected. Client only. */
public final class PanePost {

    private PanePost() {}

    public static void render(IBlockAccess blockAccess, Block block, int x, int y, int z, IIcon icon) {
        // Not cached in a field: Angelica swaps in its own instance per thread.
        Tessellator tessellator = Tessellator.instance;
        tessellator.setBrightness(block.getMixedBrightnessForBlock(blockAccess, x, y, z));
        int color = block.colorMultiplier(blockAccess, x, y, z);
        float r = (color >> 16 & 255) / 255.0F;
        float g = (color >> 8 & 255) / 255.0F;
        float b = (color & 255) / 255.0F;
        if (EntityRenderer.anaglyphEnable) {
            float ar = (r * 30.0F + g * 59.0F + b * 11.0F) / 100.0F;
            float ag = (r * 30.0F + g * 70.0F) / 100.0F;
            float ab = (r * 30.0F + b * 70.0F) / 100.0F;
            r = ar;
            g = ag;
            b = ab;
        }
        tessellator.setColorOpaque_F(r, g, b);

        double u0 = icon.getInterpolatedU(7.0D);
        double u1 = icon.getInterpolatedU(9.0D);
        double v0 = icon.getMinV();
        double v1 = icon.getMaxV();
        double capV0 = icon.getInterpolatedV(7.0D);
        double capV1 = icon.getInterpolatedV(9.0D);
        double x0 = x + PaneConnections.POST_MIN;
        double x1 = x + PaneConnections.POST_MAX;
        double z0 = z + PaneConnections.POST_MIN;
        double z1 = z + PaneConnections.POST_MAX;
        double bottom = y + 0.001D;
        double top = y + 0.999D;

        // North
        tessellator.addVertexWithUV(x1, top, z0, u1, v0);
        tessellator.addVertexWithUV(x1, bottom, z0, u1, v1);
        tessellator.addVertexWithUV(x0, bottom, z0, u0, v1);
        tessellator.addVertexWithUV(x0, top, z0, u0, v0);
        // South
        tessellator.addVertexWithUV(x0, top, z1, u0, v0);
        tessellator.addVertexWithUV(x0, bottom, z1, u0, v1);
        tessellator.addVertexWithUV(x1, bottom, z1, u1, v1);
        tessellator.addVertexWithUV(x1, top, z1, u1, v0);
        // West
        tessellator.addVertexWithUV(x0, top, z0, u0, v0);
        tessellator.addVertexWithUV(x0, bottom, z0, u0, v1);
        tessellator.addVertexWithUV(x0, bottom, z1, u1, v1);
        tessellator.addVertexWithUV(x0, top, z1, u1, v0);
        // East
        tessellator.addVertexWithUV(x1, top, z1, u0, v0);
        tessellator.addVertexWithUV(x1, bottom, z1, u0, v1);
        tessellator.addVertexWithUV(x1, bottom, z0, u1, v1);
        tessellator.addVertexWithUV(x1, top, z0, u1, v0);
        // Top
        tessellator.addVertexWithUV(x0, top, z1, u1, capV0);
        tessellator.addVertexWithUV(x1, top, z1, u1, capV1);
        tessellator.addVertexWithUV(x1, top, z0, u0, capV1);
        tessellator.addVertexWithUV(x0, top, z0, u0, capV0);
        // Bottom
        tessellator.addVertexWithUV(x1, bottom, z1, u0, capV1);
        tessellator.addVertexWithUV(x0, bottom, z1, u0, capV0);
        tessellator.addVertexWithUV(x0, bottom, z0, u1, capV0);
        tessellator.addVertexWithUV(x1, bottom, z0, u1, capV1);
    }
}
