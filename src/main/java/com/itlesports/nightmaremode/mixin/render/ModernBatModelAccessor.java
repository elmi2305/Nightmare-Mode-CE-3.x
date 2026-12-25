package com.itlesports.nightmaremode.mixin.render;

import btw.entity.model.ModernBatModel;
import net.minecraft.src.ModelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = ModernBatModel.class, remap = false)
public interface ModernBatModelAccessor {
    @Accessor(value = "head", remap = false)
    ModelRenderer nm$getBatHead();
}
