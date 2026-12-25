package com.itlesports.nightmaremode.rendering.entities;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class RenderMiniGolem extends RenderIronGolem {
    @Override
    protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
        super.preRenderCallback(entity, partialTicks);
        GL11.glScalef(0.52F, 0.52F, 0.52F);
    }
}
