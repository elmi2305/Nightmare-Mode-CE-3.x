package com.itlesports.nightmaremode.rendering.entities.models;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.Entity;
import net.minecraft.src.ModelRenderer;
import net.minecraft.src.ModelSquid;

@Environment(EnvType.CLIENT)
public class ModelAngelSquid extends ModelSquid {
    private final ModelRenderer leftWing = wing(1);
    private final ModelRenderer rightWing = wing(-1);

    private ModelRenderer wing(int side) {
        ModelRenderer wing = new ModelRenderer(this, 0, 28);
        wing.mirror = side < 0;
        wing.setRotationPoint(side * 5, 7, 1);
        for (int row = 0; row < 3; row++) {
            int length = 10 - 2 * row;
            wing.setTextureOffset(row * 22, 28).addBox(side < 0 ? -length : 0, row * 2, 0, length, 2, 1);
        }
        return wing;
    }

    @Override
    public void render(Entity entity, float swing, float amount, float pulse, float yaw, float pitch, float scale) {
        // the default model casts to a btw attack squid, but this mount is a plain squid
        this.setRotationAngles(swing, amount, pulse, yaw, pitch, scale, entity);
        this.squidBody.render(scale);
        for (ModelRenderer tentacle : this.squidTentacles) tentacle.render(scale);
        this.leftWing.rotateAngleZ = -pulse;
        this.rightWing.rotateAngleZ = pulse;
        this.leftWing.render(scale);
        this.rightWing.render(scale);
    }
}
