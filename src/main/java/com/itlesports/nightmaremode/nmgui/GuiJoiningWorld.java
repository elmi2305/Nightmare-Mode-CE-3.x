package com.itlesports.nightmaremode.nmgui;

import net.minecraft.src.GuiScreen;
import net.minecraft.src.I18n;

/**
 * Briefly displayed after an integrated server has started and before its
 * login packet creates a client world. GuiDownloadTerrain takes over once the
 * packet arrives.
 */
public class GuiJoiningWorld extends GuiScreen {
    private final boolean staged;
    private final boolean remoteSession;
    private final long openedAtMs;

    public GuiJoiningWorld() {
        this.staged = false;
        this.remoteSession = false;
        this.openedAtMs = 0L;
    }

    public GuiJoiningWorld(boolean remoteSession) {
        this.staged = true;
        this.remoteSession = remoteSession;
        this.openedAtMs = System.currentTimeMillis();
    }

    public boolean isStaged() {
        return this.staged;
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
    }

    @Override
    protected void keyTyped(char character, int keyCode) {
        // Joining is not cancellable at this stage; ignore input rather than
        // exposing the main-menu controls while the world is incomplete.
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawBackground(0);
        String label = I18n.getString("multiplayer.downloadingTerrain");
        if (this.staged) {
            long elapsed = System.currentTimeMillis() - this.openedAtMs;
            if (this.remoteSession) {
                if (elapsed < 3_000L) {
                    label = I18n.getString("connect.connecting");
                } else if (elapsed < 8_000L) {
                    label = I18n.getString("connect.authorizing");
                }
            } else {
                if (elapsed < 2_500L) {
                    label = I18n.getString("menu.loadingLevel");
                } else if (elapsed < 7_500L) {
                    label = I18n.getString("menu.generatingTerrain");
                }
            }
        }
        this.drawCenteredString(this.fontRenderer, label,
                this.width / 2, this.height / 2 - 50, 0xFFFFFF);
    }
}
