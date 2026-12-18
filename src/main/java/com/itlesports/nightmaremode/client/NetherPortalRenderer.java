package com.itlesports.nightmaremode.client;

import net.minecraft.src.*;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public final class NetherPortalRenderer {
    private static final Map<World, List<PortalOpening>> OPENINGS = new WeakHashMap<>();

    private NetherPortalRenderer() {}

    public static void start(World world, int x, int y, int z, boolean alongX, int width, int height) {
        List<PortalOpening> openings = OPENINGS.computeIfAbsent(world, key -> new ArrayList<>());
        openings.removeIf(p -> p.contains(x, y, z));
        PortalOpening opening = new PortalOpening(x, y, z, alongX, width, height);
        openings.add(opening);
        refresh(world, opening);
    }

    private static void refresh(World world, PortalOpening p) {
        world.markBlockRangeForRenderUpdate(p.x, p.y, p.z,
                p.x + (p.alongX ? p.width - 1 : 0), p.y + p.height - 1, p.z + (p.alongX ? 0 : p.width - 1));
    }

    public static boolean opening(World world, int x, int y, int z) {
        List<PortalOpening> openings = OPENINGS.get(world);
        if (openings == null) return false;
        for (PortalOpening p : openings) {
            if (p.age < PortalOpening.DURATION && p.contains(x, y, z)) return true;
        }
        return false;
    }

    public static void tick(World world) {
        List<PortalOpening> openings = OPENINGS.get(world);
        if (openings == null) return;
        for (Iterator<PortalOpening> it = openings.iterator(); it.hasNext();) {
            PortalOpening p = it.next();
            // keep drawing for two ticks while the normal translucent mesh is rebuilt
            if (++p.age == PortalOpening.DURATION) refresh(world, p);
            if (p.age >= PortalOpening.DURATION + 2) it.remove();
        }
        if (openings.isEmpty()) OPENINGS.remove(world);
    }

    public static void render(Minecraft mc, float partialTicks) {
        List<PortalOpening> openings = OPENINGS.get(mc.theWorld);
        Entity camera = mc.renderViewEntity;
        if (openings == null || camera == null) return;
        double x = camera.lastTickPosX + (camera.posX - camera.lastTickPosX) * partialTicks;
        double y = camera.lastTickPosY + (camera.posY - camera.lastTickPosY) * partialTicks;
        double z = camera.lastTickPosZ + (camera.posZ - camera.lastTickPosZ) * partialTicks;
        RenderBlocks blocks = new RenderBlocks(mc.theWorld);
        Tessellator tess = Tessellator.instance;
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        try {
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glEnable(GL11.GL_CULL_FACE);
            GL11.glDepthFunc(GL11.GL_LESS);
            GL11.glDepthMask(false);
            mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
            mc.entityRenderer.enableLightmap(partialTicks);
            tess.setTranslation(-x, -y, -z);
            for (PortalOpening p : openings) {
                // match the normal face shading at handoff and keep the advancing edge luminous
                float shade = p.alongX ? 0.8F : 0.6F;
                GL11.glEnable(GL11.GL_TEXTURE_2D);
                tess.startDrawingQuads();
                tess.setColorOpaque_F(shade, shade, shade);
                p.draw(p.age + partialTicks, false, (l, b, r, t) -> drawStrip(blocks, p, l, b, r, t, false));
                tess.draw();
                GL11.glDisable(GL11.GL_TEXTURE_2D);
                tess.startDrawingQuads();
                tess.setColorRGBA_I(0xFFAC48, 225);
                p.draw(p.age + partialTicks, true, (l, b, r, t) -> drawStrip(blocks, p, l, b, r, t, true));
                tess.draw();
            }
        } finally {
            tess.setTranslation(0, 0, 0);
            mc.entityRenderer.disableLightmap(partialTicks);
            GL11.glPopAttrib();
        }
    }

    private static void drawStrip(RenderBlocks blocks, PortalOpening p, int left, int bottom, int right, int top, boolean rim) {
        Icon icon = Block.portal.getBlockTextureFromSide(2);
        for (int col = left / 16; col * 16 < right; ++col) {
            int x = p.x + (p.alongX ? col : 0), z = p.z + (p.alongX ? 0 : col);
            double min = Math.max(0, left / 16.0 - col), max = Math.min(1, right / 16.0 - col);
            for (int row = bottom / 16; row * 16 < top; ++row) {
                int y = p.y + row;
                if (blocks.blockAccess.getBlockId(x, y, z) != Block.portal.blockID) continue;
                Tessellator.instance.setBrightness(rim ? 0xF000F0 : Block.portal.getMixedBrightnessForBlock(blocks.blockAccess, x, y, z));
                double low = Math.max(0, bottom / 16.0 - row), high = Math.min(1, top / 16.0 - row);
                if (p.alongX) {
                    blocks.setRenderBounds(min, low, 0.375, max, high, 0.625);
                    blocks.renderFaceZNeg(Block.portal, x, y, z, icon);
                    blocks.renderFaceZPos(Block.portal, x, y, z, icon);
                } else {
                    blocks.setRenderBounds(0.375, low, min, 0.625, high, max);
                    blocks.renderFaceXNeg(Block.portal, x, y, z, icon);
                    blocks.renderFaceXPos(Block.portal, x, y, z, icon);
                }
            }
        }
    }
}
