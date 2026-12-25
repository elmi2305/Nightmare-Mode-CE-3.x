package com.itlesports.nightmaremode.mixin.render;

import com.itlesports.nightmaremode.rendering.entities.models.ModelChristmasHat;
import net.minecraft.src.EntityHorse;
import net.minecraft.src.ModelHorse;
import net.minecraft.src.ModelRenderer;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelHorse.class)
public abstract class ModelHorseMixin implements ModelChristmasHat.HorsePose {
    @Shadow private ModelRenderer headParts;
    @Shadow private ModelRenderer head;
    @Shadow private ModelRenderer bitLeft;
    @Shadow private ModelRenderer bitRight;
    @Shadow private ModelRenderer leftFrontLeg;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void attachBitsToBridle(CallbackInfo ci) {
        // the bits use the neck's rest pivot but need to follow its animation
        this.bitLeft.setRotationPoint(0, 0, 0);
        this.bitRight.setRotationPoint(0, 0, 0);
        this.headParts.addChild(this.bitLeft);
        this.headParts.addChild(this.bitRight);
    }

    @Redirect(method = "renderAllParts", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/ModelRenderer;render(F)V"))
    private void renderRootPart(ModelRenderer part, float scale) {
        // the bridle and reins already render recursively with the head
        if (!this.headParts.childModels.contains(part)) part.render(scale);
    }

    @Override
    public void nm$applyHorseHeadPose(EntityHorse horse, float scale) {
        if (!horse.isAdultHorse()) {
            float size = horse.getHorseSize();
            GL11.glTranslatef(0, (1 - size) * (this.leftFrontLeg.rotationPointY + 9.99F) * scale, 0);
            GL11.glScalef(size, size, size);
        }
        this.headParts.postRender(scale);
        this.head.postRender(scale);
    }
}
