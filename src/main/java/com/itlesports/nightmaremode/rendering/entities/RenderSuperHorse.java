package com.itlesports.nightmaremode.rendering.entities;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;

@Environment(EnvType.CLIENT)
public class RenderSuperHorse extends RenderHorse {
    private static final ResourceLocation SUPER_HORSE_TEX = new ResourceLocation("nightmare:textures/entity/superHorse.png");

    public RenderSuperHorse() {
        super(new ModelHorse(), 0.75F);
    }

    @Override
    protected ResourceLocation func_110849_a(EntityHorse horse) {
        return SUPER_HORSE_TEX;
    }
}
