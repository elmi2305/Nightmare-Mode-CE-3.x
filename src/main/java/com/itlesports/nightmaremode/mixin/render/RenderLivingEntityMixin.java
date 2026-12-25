package com.itlesports.nightmaremode.mixin.render;

import com.itlesports.nightmaremode.entity.EntityPhantomZombie;
import com.itlesports.nightmaremode.rendering.entities.models.ModelChristmasHat;
import com.itlesports.nightmaremode.util.NMChristmasUtils;
import net.minecraft.src.EntityLivingBase;
import net.minecraft.src.ModelBase;
import net.minecraft.src.RendererLivingEntity;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RendererLivingEntity.class)
public abstract class RenderLivingEntityMixin {
    @Shadow protected ModelBase mainModel;

    @Inject(
            method = "renderModel",
            at = @At("HEAD")
    )
    private void nm$startTransparency(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale, CallbackInfo ci) {
        if (entity instanceof EntityPhantomZombie) {
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.5F);
        }
    }

    @Inject(
            method = "renderModel",
            at = @At("RETURN")
    )
    private void nm$endTransparency(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale, CallbackInfo ci) {
        if (entity instanceof EntityPhantomZombie) {
            GL11.glDisable(GL11.GL_BLEND);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    // finish translucent passes (especially slime shells) before binding the hat texture
    @Inject(method = "doRenderLiving", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/src/RendererLivingEntity;renderEquippedItems(Lnet/minecraft/src/EntityLivingBase;F)V"))
    private void renderHolidayHat(EntityLivingBase entity, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
        if (NMChristmasUtils.isChristmasActive()) {
            ModelChristmasHat.renderHatsOnModel(entity, this.mainModel, 0.0625F, partialTicks);
        }
    }
}
