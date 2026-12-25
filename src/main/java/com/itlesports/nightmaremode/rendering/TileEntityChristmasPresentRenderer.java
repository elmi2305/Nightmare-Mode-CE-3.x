package com.itlesports.nightmaremode.rendering;

import com.itlesports.nightmaremode.rendering.entities.models.ModelChristmasPresent;
import com.itlesports.nightmaremode.util.ChristmasPresentRarity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.TileEntity;
import net.minecraft.src.TileEntitySpecialRenderer;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class TileEntityChristmasPresentRenderer extends TileEntitySpecialRenderer {
    @Override
    public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float partialTicks) {
        int meta = 0;
        if (tileEntity.worldObj != null) {
            meta = tileEntity.getBlockMetadata();
        }
        ChristmasPresentRarity rarity = ChristmasPresentRarity.fromId(meta);

        GL11.glPushMatrix();
        GL11.glTranslatef((float) x + 0.5F, (float) y, (float) z + 0.5F);
        GL11.glScalef(1.0F, -1.0F, -1.0F);
        this.bindTexture(rarity.getTexture());
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        ModelChristmasPresent.getInstance().renderAll(0.0625F);
        GL11.glPopMatrix();
    }
}
