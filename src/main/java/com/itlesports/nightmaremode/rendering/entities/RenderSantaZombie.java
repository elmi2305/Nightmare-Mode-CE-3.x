package com.itlesports.nightmaremode.rendering.entities;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class RenderSantaZombie extends RenderZombie {
    private static final ResourceLocation SANTA_TEXTURE = new ResourceLocation("nightmare:textures/entity/santaZombie.png");

    public RenderSantaZombie() {
        ModelRenderer beard = new ModelRenderer(this.modelBipedMain, 0, 32);
        beard.addBox(-4, -2, -5, 8, 3, 2);
        beard.setTextureOffset(0, 37).addBox(-3, 1, -5, 6, 2, 2);
        beard.setTextureOffset(0, 41).addBox(-2, 3, -4.75F, 4, 2, 2);
        beard.setTextureOffset(0, 45).addBox(-1, 5, -4.5F, 2, 1, 2);
        beard.setTextureOffset(20, 32).addBox(-3, -2.5F, -5.5F, 6, 1, 1);
        this.modelBipedMain.bipedHead.addChild(beard);
    }

    @Override
    protected ResourceLocation func_110863_a(EntityZombie entity) {
        return SANTA_TEXTURE;
    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
        super.preRenderCallback(entity, partialTicks);
        GL11.glScalef(1.42F, 1.42F, 1.42F);
    }
}
