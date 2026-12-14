package com.itlesports.nightmaremode.nmgui;

import com.itlesports.nightmaremode.block.tileEntities.AlchemicalColumnTileEntity;
import com.itlesports.nightmaremode.crafting.recipe.types.CisternCompoundRecipe;
import net.minecraft.src.*;
import org.lwjgl.opengl.GL11;

public final class GuiColumn extends GuiContainer {
    private static final ResourceLocation PANEL = new ResourceLocation("nightmare:textures/gui/ifhyAlchemicalColumn.png");
    private final AlchemicalColumnTileEntity column;
    private GuiButton empty;

    public GuiColumn(InventoryPlayer player, AlchemicalColumnTileEntity column) {
        super(new ContainerColumn(player, column));
        this.column = column;
        ySize = 205;
    }

    @Override public void initGui() {
        super.initGui();
        empty = new GuiButton(0, guiLeft + 128, guiTop + 94, 41, 16, I18n.getString("column.empty"));
        buttonList.add(empty);
    }

    @Override protected void actionPerformed(GuiButton button) {
        if (button == empty && empty.enabled) mc.playerController.sendEnchantPacket(inventorySlots.windowId, 0);
    }

    private void centered(String key, int x, int y) {
        String label = I18n.getString(key);
        fontRenderer.drawString(label, x - fontRenderer.getStringWidth(label) / 2, y, 0x404040);
    }

    @Override protected void drawGuiContainerForegroundLayer(int mx, int my) {
        centered("tile.ifhyAlchemicalColumn.name", 88, 6);
        centered("column.input", 26, 20);
        centered("column.mod", 65, 20);
        centered("column.reagent", 104, 20);
        centered("column.fuel", 147, 20);
        String bath = column.nm$getCompound();
        String text = bath.isEmpty() ? I18n.getString("column.noBath")
                : CisternCompoundRecipe.displayName(bath) + " " + column.displayValue(1) + "/" + column.capacity();
        if (fontRenderer.getStringWidth(text) > 118) {
            text = CisternCompoundRecipe.displayName(bath) + " " + column.displayValue(1);
        }
        fontRenderer.drawString(text, 8, 98, 0x404040);
        fontRenderer.drawString(I18n.getString("container.inventory"), 8, 112, 0x404040);
        fontRenderer.drawString(Integer.toString(column.nm$getBlazeCharge()), 158, 37, 0x583411);
    }

    @Override protected void drawGuiContainerBackgroundLayer(float partial, int mx, int my) {
        GL11.glColor4f(1, 1, 1, 1);
        mc.getTextureManager().bindTexture(PANEL);
        drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
        int width = column.nm$getCompoundProgress() * 136 / 400;
        if (width > 0) drawTexturedModalRect(guiLeft+20, guiTop+56, 20, 208, width, 5);
        empty.enabled = column.displayValue(1) != 0 && column.nm$getCompoundProgress() == 0;
    }
}
