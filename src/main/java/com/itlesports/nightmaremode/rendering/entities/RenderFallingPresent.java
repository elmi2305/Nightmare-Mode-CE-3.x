package com.itlesports.nightmaremode.rendering.entities;

import com.itlesports.nightmaremode.entity.EntityFallingPresent;
import com.itlesports.nightmaremode.rendering.entities.models.ModelChristmasPresent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.Entity;
import net.minecraft.src.Render;
import net.minecraft.src.ResourceLocation;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class RenderFallingPresent extends Render {
    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        EntityFallingPresent present = (EntityFallingPresent) entity;
        GL11.glPushMatrix();
        GL11.glTranslatef((float) x, (float) y, (float) z);
        GL11.glRotatef(present.rotationYaw + partialTicks * 1.6F, 0.0F, 1.0F, 0.0F);
        GL11.glScalef(1.0F, -1.0F, -1.0F);
        this.bindEntityTexture(present);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        ModelChristmasPresent.getInstance().renderAll(0.0625F);
        GL11.glPopMatrix();
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return ((EntityFallingPresent) entity).getRarity().getTexture();
    }
}
