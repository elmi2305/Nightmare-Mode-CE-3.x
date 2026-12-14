package com.itlesports.nightmaremode.rendering.entities;

import net.minecraft.src.EntityZombie;
import net.minecraft.src.RenderZombie;
import net.minecraft.src.ResourceLocation;

public final class RenderVoidShade extends RenderZombie {
    private static final ResourceLocation SKIN = new ResourceLocation("nightmare:textures/entity/voidShade.png");

    @Override protected ResourceLocation func_110863_a(EntityZombie entity) {
        return SKIN;
    }
}
