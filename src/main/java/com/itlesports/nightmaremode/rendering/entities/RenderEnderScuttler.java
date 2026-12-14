package com.itlesports.nightmaremode.rendering.entities;

import com.itlesports.nightmaremode.entity.variants.EntityEnderScuttler;
import com.itlesports.nightmaremode.rendering.entities.models.ModelEnderScuttler;
import net.minecraft.src.*;
import org.lwjgl.opengl.GL11;

public final class RenderEnderScuttler extends RenderLiving {
    private static final ResourceLocation SKIN = new ResourceLocation("nightmare:textures/entity/enderScuttler.png");

    public RenderEnderScuttler() {
        super(new ModelEnderScuttler(), 0.8F);
    }

    @Override protected ResourceLocation getEntityTexture(Entity entity) { return SKIN; }

    @Override protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
        if (entity instanceof EntityEnderScuttler scuttler && scuttler.onCeiling()) {
            GL11.glTranslatef(0, -entity.height, 0);
            GL11.glRotatef(180.0F, 0, 0, 1);
        }
    }
}
