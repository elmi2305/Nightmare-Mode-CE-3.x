package com.itlesports.nightmaremode.rendering.entities.models;

import net.minecraft.src.Entity;
import net.minecraft.src.MathHelper;
import net.minecraft.src.ModelBase;
import net.minecraft.src.ModelRenderer;

public final class ModelEnderScuttler extends ModelBase {
    private final ModelRenderer head = new ModelRenderer(this, 0, 0);
    private final ModelRenderer thorax = new ModelRenderer(this, 32, 0);
    private final ModelRenderer abdomen = new ModelRenderer(this, 0, 14);
    private final ModelRenderer[] legs = new ModelRenderer[6];

    public ModelEnderScuttler() {
        head.addBox(-4, -3, -6, 8, 6, 6);
        head.setRotationPoint(0, 16, -3);
        thorax.addBox(-3, -3, -3, 6, 6, 6);
        thorax.setRotationPoint(0, 16, 0);
        abdomen.addBox(-5, -4, 0, 10, 8, 10);
        abdomen.setRotationPoint(0, 15, 3);
        for (int i = 0; i < legs.length; i++) {
            int sign = i % 2 == 0 ? -1 : 1;
            ModelRenderer leg = legs[i] = new ModelRenderer(this, 32, 12);
            leg.addBox(sign < 0 ? -14 : 0, -1, -1, 14, 2, 2);
            leg.setRotationPoint(sign * 2.5F, 16, (i / 2 - 1) * 2.5F);
        }
    }

    @Override public void render(Entity entity, float phase, float stride, float age, float yaw, float pitch, float scale) {
        head.rotateAngleY = yaw * 0.0174533F;
        head.rotateAngleX = pitch * 0.0174533F;
        head.render(scale);
        thorax.render(scale);
        abdomen.render(scale);
        for (int i = 0; i < legs.length; i++) {
            int sign = i % 2 == 0 ? -1 : 1;
            float gait = phase * 0.8F + (i / 2 + i % 2) * (float) Math.PI;
            ModelRenderer leg = legs[i];
            leg.rotateAngleY = sign * ((1 - i / 2) * 0.77F + MathHelper.cos(gait) * stride * 0.3F);
            leg.rotateAngleZ = sign * (0.54F - Math.max(0, MathHelper.sin(gait)) * stride * 0.35F);
            leg.render(scale);
        }
    }
}
