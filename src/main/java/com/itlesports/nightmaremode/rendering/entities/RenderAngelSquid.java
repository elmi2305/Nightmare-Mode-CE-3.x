package com.itlesports.nightmaremode.rendering.entities;

import com.itlesports.nightmaremode.rendering.entities.models.ModelAngelSquid;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class RenderAngelSquid extends RenderLiving {
    private static final ResourceLocation ANGEL_SQUID_TEX = new ResourceLocation("nightmare:textures/entity/angelSquid.png");

    public RenderAngelSquid() {
        super(new ModelAngelSquid(), 0.7F);
    }

    @Override
    protected void rotateCorpse(EntityLivingBase entity, float ageInTicks, float yawOffset, float partialTicks) {
        GL11.glTranslatef(0.0F, 0.5F, 0.0F);
        GL11.glRotatef(180.0F - yawOffset, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(entity.rotationPitch, 1.0F, 0.0F, 0.0F);
        GL11.glTranslatef(0.0F, -1.2F, 0.0F);
    }

    @Override
    protected float handleRotationFloat(EntityLivingBase entity, float partialTicks) {
        return 0.45F + (float) Math.sin((entity.ticksExisted + partialTicks) * 0.25F) * 0.22F;
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return ANGEL_SQUID_TEX;
    }
}
