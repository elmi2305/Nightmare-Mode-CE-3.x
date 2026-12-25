package com.itlesports.nightmaremode.rendering.entities.models;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.ModelBase;
import net.minecraft.src.ModelRenderer;

@Environment(EnvType.CLIENT)
public class ModelChristmasPresent extends ModelBase {
    private static ModelChristmasPresent INSTANCE;

    private final ModelRenderer box;
    private final ModelRenderer bowLeft;
    private final ModelRenderer bowRight;
    private final ModelRenderer bowCenter;

    public ModelChristmasPresent() {
        this.textureWidth = 32;
        this.textureHeight = 32;

        // 8x8x8 hypixel-style player-head sized present box
        this.box = new ModelRenderer(this, 0, 0);
        this.box.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8);

        // small voxel bow cubes on top
        this.bowCenter = new ModelRenderer(this, 0, 16);
        this.bowCenter.addBox(-1.0F, -9.5F, -1.0F, 2, 2, 2);

        this.bowLeft = new ModelRenderer(this, 8, 16);
        this.bowLeft.addBox(-3.0F, -10.0F, -1.0F, 2, 2, 2);

        this.bowRight = new ModelRenderer(this, 16, 16);
        this.bowRight.addBox(1.0F, -10.0F, -1.0F, 2, 2, 2);
    }

    public static ModelChristmasPresent getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new ModelChristmasPresent();
        }
        return INSTANCE;
    }

    public void renderAll(float scale) {
        this.box.render(scale);
        this.bowCenter.render(scale);
        this.bowLeft.render(scale);
        this.bowRight.render(scale);
    }
}
