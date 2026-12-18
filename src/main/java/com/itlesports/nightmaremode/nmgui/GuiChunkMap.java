package com.itlesports.nightmaremode.nmgui;

import btw.community.nightmaremode.NightmareMode;
import com.itlesports.nightmaremode.world.TestChunkMap;
import net.minecraft.src.*;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.util.LinkedHashSet;
import java.util.Set;

public final class GuiChunkMap extends GuiScreen {
    private static final int TOP = 29, EDGE = 8;
    private static boolean keyDown;
    private final TestChunkMap map;
    private final int playerX, playerZ, dimension;
    private final Set<ChunkCoordIntPair> selected = new LinkedHashSet<>();
    private int centerX, centerZ, size = 16, lastX, lastY, repeat;
    private int boxStartX, boxStartZ, boxEndX, boxEndZ;
    private boolean dragging, boxSelecting, erase, confirm, running;
    private GuiButton regenerate, clear;

    public static void tickKey(Minecraft mc) {
        if (!NightmareMode.showBetaOverlay) return;
        boolean down = Keyboard.isKeyDown(Keyboard.KEY_G);
        if (down && !keyDown && mc.currentScreen == null && mc.inGameHasFocus && mc.thePlayer != null
                && mc.isSingleplayer() && TestChunkMap.allowed(mc.getIntegratedServer())) {
            mc.displayGuiScreen(new GuiChunkMap(mc));
        }
        keyDown = down;
    }

    private GuiChunkMap(Minecraft game) {
        dimension = game.thePlayer.dimension;
        playerX = centerX = MathHelper.floor_double(game.thePlayer.posX) >> 4;
        playerZ = centerZ = MathHelper.floor_double(game.thePlayer.posZ) >> 4;
        map = new TestChunkMap(game.getIntegratedServer(), dimension);
    }

    @Override public void initGui() {
        buttonList.clear();
        int x = width / 2, y = height - 36;
        buttonList.add(new GuiButton(0, x - 150, y, 20, 20, "-"));
        buttonList.add(new GuiButton(1, x - 128, y, 20, 20, "+"));
        buttonList.add(new GuiButton(2, x - 104, y, 56, 20, "Center"));
        buttonList.add(clear = new GuiButton(3, x - 44, y, 50, 20, "Clear"));
        buttonList.add(regenerate = new GuiButton(4, x + 10, y, 90, 20, "Regenerate"));
        buttonList.add(new GuiButton(5, x + 104, y, 46, 20, "Done"));
        refresh();
    }

    private int bottom() { return height - 53; }
    private int originX() { return width / 2 - size / 2; }
    private int originY() { return (TOP + bottom()) / 2 - size / 2; }
    private int chunkX(int x) { return centerX + Math.floorDiv(x - originX(), size); }
    private int chunkZ(int y) { return centerZ + Math.floorDiv(y - originY(), size); }
    private int clampedChunkX(int x) { return chunkX(Math.max(EDGE, Math.min(width - EDGE - 1, x))); }
    private int clampedChunkZ(int y) { return chunkZ(Math.max(TOP, Math.min(bottom() - 1, y))); }
    private boolean inside(int x, int y) { return x >= EDGE && x < width - EDGE && y >= TOP && y < bottom(); }

    private void refresh() {
        dragging = false;
        boxSelecting = false;
        map.view(centerX, centerZ, width / (2 * size) + 2, (bottom() - TOP) / (2 * size) + 2);
    }

    @Override public void updateScreen() {
        if (!TestChunkMap.allowed(mc.getIntegratedServer()) || mc.thePlayer == null || mc.thePlayer.dimension != dimension) {
            mc.displayGuiScreen(null);
            return;
        }
        if (running && !map.busy()) {
            running = false;
            if (!map.failed()) selected.clear();
        }
        int dx = axis(Keyboard.KEY_LEFT, Keyboard.KEY_RIGHT);
        int dz = axis(Keyboard.KEY_UP, Keyboard.KEY_DOWN);
        if (dx == 0 && dz == 0) repeat = 0;
        else if (!running && !confirm && --repeat <= 0) {
            centerX += dx;
            centerZ += dz;
            repeat = 2;
            refresh();
        }
    }

    private static int axis(int minus, int plus) {
        return (Keyboard.isKeyDown(plus) ? 1 : 0) - (Keyboard.isKeyDown(minus) ? 1 : 0);
    }

    @Override protected void actionPerformed(GuiButton button) {
        if (running) return;
        switch (button.id) {
            case 0 -> zoom(-1);
            case 1 -> zoom(1);
            case 2 -> { centerX = playerX; centerZ = playerZ; refresh(); }
            case 3 -> { if (!confirm) selected.clear(); confirm = false; }
            case 4 -> {
                if (selected.isEmpty()) return;
                if (confirm) {
                    map.regenerate(selected);
                    running = map.busy();
                }
                confirm = !confirm;
            }
            case 5 -> mc.displayGuiScreen(null);
        }
    }

    private void zoom(int direction) {
        if (running || confirm) return;
        size = Math.max(4, Math.min(48, size + direction * 4));
        refresh();
    }

    @Override public void handleMouseInput() {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) zoom(Integer.signum(wheel));
    }

    @Override protected void mouseClicked(int x, int y, int button) {
        if (button != 0 || running) return;
        if (!inside(x, y)) {
            super.mouseClicked(x, y, button);
        } else if (!confirm) {
            erase = selected.contains(new ChunkCoordIntPair(chunkX(x), chunkZ(y)));
            if (isShiftKeyDown()) {
                boxSelecting = true;
                dragging = false;
                boxStartX = boxEndX = chunkX(x);
                boxStartZ = boxEndZ = chunkZ(y);
            } else {
                dragging = true;
                boxSelecting = false;
                lastX = x;
                lastY = y;
                paint(x, y);
            }
        }
    }

    @Override protected void mouseClickMove(int x, int y, int button, long elapsed) {
        if (button != 0) return;
        if (boxSelecting) {
            boxEndX = clampedChunkX(x);
            boxEndZ = clampedChunkZ(y);
        } else if (dragging) {
            paint(x, y);
        }
    }

    @Override protected void mouseMovedOrUp(int x, int y, int button) {
        if (button == 0) {
            if (boxSelecting) {
                boxEndX = clampedChunkX(x);
                boxEndZ = clampedChunkZ(y);
                commitBoxSelection();
                boxSelecting = false;
            } else if (dragging) {
                paint(x, y);
                dragging = false;
            }
        }
        super.mouseMovedOrUp(x, y, button);
    }

    private void commitBoxSelection() {
        int minX = Math.min(boxStartX, boxEndX), maxX = Math.max(boxStartX, boxEndX);
        int minZ = Math.min(boxStartZ, boxEndZ), maxZ = Math.max(boxStartZ, boxEndZ);
        Set<ChunkCoordIntPair> visible = map.visible();
        for (int cx = minX; cx <= maxX; cx++) {
            for (int cz = minZ; cz <= maxZ; cz++) {
                ChunkCoordIntPair p = new ChunkCoordIntPair(cx, cz);
                if (erase) selected.remove(p);
                else if (visible.contains(p)) selected.add(p);
            }
        }
    }

    private boolean inSelectionBox(ChunkCoordIntPair p) {
        return boxSelecting
                && p.chunkXPos >= Math.min(boxStartX, boxEndX) && p.chunkXPos <= Math.max(boxStartX, boxEndX)
                && p.chunkZPos >= Math.min(boxStartZ, boxEndZ) && p.chunkZPos <= Math.max(boxStartZ, boxEndZ);
    }

    private void paint(int x, int y) {
        int dx = x - lastX, dy = y - lastY;
        int steps = Math.max(1, Math.max(Math.abs(dx), Math.abs(dy)));
        for (int i = 0; i <= steps; i++) {
            int px = lastX + dx * i / steps, py = lastY + dy * i / steps;
            if (!inside(px, py)) continue;
            ChunkCoordIntPair p = new ChunkCoordIntPair(chunkX(px), chunkZ(py));
            if (erase) selected.remove(p);
            else if (map.visible().contains(p)) selected.add(p);
        }
        lastX = x;
        lastY = y;
    }

    @Override protected void keyTyped(char key, int code) {
        if (running) return;
        if (code == Keyboard.KEY_ESCAPE && confirm) confirm = false;
        else super.keyTyped(key, code);
    }

    @Override public void onGuiClosed() { map.close(); }

    @Override public void drawScreen(int mx, int my, float partial) {
        drawDefaultBackground();
        drawString(fontRenderer, "Chunk map  /  DIM " + dimension, EDGE, 6, 0xffffff);
        String coords = "X " + chunkX(inside(mx, my) ? mx : width / 2) + "   Z " + chunkZ(inside(mx, my) ? my : (TOP + bottom()) / 2);
        drawString(fontRenderer, coords, width - EDGE - fontRenderer.getStringWidth(coords), 6, 0xffffff);
        drawCenteredString(fontRenderer, "Click or drag to mark   /   Shift-drag for box   /   Scroll to zoom   /   Arrows to pan", width / 2, 17, 0xbbcbd4);
        drawRect(EDGE, TOP, width - EDGE, bottom(), 0xff101921);
        Set<ChunkCoordIntPair> chunks = map.visible();
        int boxChunks = 0;
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        for (ChunkCoordIntPair p : chunks) {
            boolean inBox = inSelectionBox(p);
            if (inBox) boxChunks++;
            int x = originX() + (p.chunkXPos - centerX) * size;
            int y = originY() + (p.chunkZPos - centerZ) * size;
            if (x >= width - EDGE || x + size <= EDGE || y >= bottom() || y + size <= TOP) continue;
            boolean hover = !boxSelecting && inside(mx, my) && chunkX(mx) == p.chunkXPos && chunkZ(my) == p.chunkZPos;
            int fill = inBox
                    ? (erase ? 0xc05246 : 0xf4b956)
                    : (selected.contains(p) ? 0xe79c35 : hover ? 0x61c980 : 0x328554);
            quad(t, x, y, x + size, y + size, 0xffffff);
            quad(t, x + 1, y + 1, x + size, y + size, fill);
            if (!chunks.contains(new ChunkCoordIntPair(p.chunkXPos + 1, p.chunkZPos)))
                quad(t, x + size - 1, y, x + size, y + size, 0xffffff);
            if (!chunks.contains(new ChunkCoordIntPair(p.chunkXPos, p.chunkZPos + 1)))
                quad(t, x, y + size - 1, x + size, y + size, 0xffffff);
        }
        t.draw();
        if (boxSelecting) {
            int bx1 = Math.max(EDGE, originX() + (Math.min(boxStartX, boxEndX) - centerX) * size);
            int by1 = Math.max(TOP, originY() + (Math.min(boxStartZ, boxEndZ) - centerZ) * size);
            int bx2 = Math.min(width - EDGE, originX() + (Math.max(boxStartX, boxEndX) + 1 - centerX) * size);
            int by2 = Math.min(bottom(), originY() + (Math.max(boxStartZ, boxEndZ) + 1 - centerZ) * size);
            if (bx1 < bx2 && by1 < by2) {
                int border = erase ? 0xffe06050 : 0xfff4b956;
                drawRect(bx1, by1, bx2, by2, erase ? 0x33c05246 : 0x33f4b956);
                drawRect(bx1, by1, bx2, by1 + 1, border);
                drawRect(bx1, by2 - 1, bx2, by2, border);
                drawRect(bx1, by1, bx1 + 1, by2, border);
                drawRect(bx2 - 1, by1, bx2, by2, border);
            }
        }
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        int hx = width / 2 + (playerX - centerX) * size, hy = (TOP + bottom()) / 2 + (playerZ - centerZ) * size;
        if (inside(hx - 6, hy - 6) && inside(hx + 6, hy + 6)) {
            drawRect(hx - 6, hy - 6, hx + 6, hy + 6, selected.contains(new ChunkCoordIntPair(playerX, playerZ)) ? 0xffffaa22 : 0xff101921);
            GL11.glColor4f(1, 1, 1, 1);
            mc.getTextureManager().bindTexture(AbstractClientPlayer.locationStevePng);
            t.startDrawingQuads();
            t.addVertexWithUV(hx - 5, hy + 5, 0, .125, .5);
            t.addVertexWithUV(hx + 5, hy + 5, 0, .25, .5);
            t.addVertexWithUV(hx + 5, hy - 5, 0, .25, .25);
            t.addVertexWithUV(hx - 5, hy - 5, 0, .125, .25);
            t.draw();
        }
        for (Object obj : buttonList) {
            GuiButton b = (GuiButton)obj;
            b.enabled = !running && (!confirm || b == clear || b == regenerate);
        }
        regenerate.enabled &= !selected.isEmpty();
        clear.displayString = confirm ? "Cancel" : "Clear";
        regenerate.displayString = confirm ? "Confirm reset" : "Regenerate";
        String status = confirm ? "Erase builds, items and mobs in " + selected.size() + " chunks?"
                : boxSelecting ? (erase ? "Deselect " : "Select ") + boxChunks + " chunks (" + (Math.abs(boxEndX - boxStartX) + 1) + "x" + (Math.abs(boxEndZ - boxStartZ) + 1) + ")"
                : running || map.failed() || selected.isEmpty() && !map.message().isEmpty() ? map.message() : selected.size() + " selected";
        drawCenteredString(fontRenderer, status, width / 2, height - 48, confirm ? 0xff8565 : 0xffcb73);
        drawCenteredString(fontRenderer, "don't use this to cheat, it's a testing environment lol", width / 2, height - 12, 0xbbcbd4);
        super.drawScreen(mx, my, partial);
    }

    private void quad(Tessellator t, int x1, int y1, int x2, int y2, int color) {
        x1 = Math.max(EDGE, x1);
        y1 = Math.max(TOP, y1);
        x2 = Math.min(width - EDGE, x2);
        y2 = Math.min(bottom(), y2);
        if (x1 >= x2 || y1 >= y2) return;
        t.setColorOpaque_I(color);
        t.addVertex(x1, y2, 0);
        t.addVertex(x2, y2, 0);
        t.addVertex(x2, y1, 0);
        t.addVertex(x1, y1, 0);
    }
}
