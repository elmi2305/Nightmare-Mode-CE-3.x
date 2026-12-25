package com.itlesports.nightmaremode.mixin.render;

import com.itlesports.nightmaremode.rendering.InfiniteSlabRender;
import net.minecraft.src.EntityItem;
import net.minecraft.src.ItemStack;
import net.minecraft.src.RenderItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(RenderItem.class)
public class SlabItemRenderMixin {
    @ModifyVariable(method = "renderItemIntoGUI", at = @At("HEAD"), argsOnly = true)
    private ItemStack showInventorySlab(ItemStack stack) {
        return InfiniteSlabRender.forDisplay(stack);
    }

    @Redirect(method = {"doRenderItem", "func_110796_a"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/src/EntityItem;getEntityItem()Lnet/minecraft/src/ItemStack;"))
    private ItemStack showDroppedSlab(EntityItem entity) {
        return InfiniteSlabRender.forDisplay(entity.getEntityItem());
    }
}
