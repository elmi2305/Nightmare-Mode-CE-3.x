package com.itlesports.nightmaremode.mixin.render;

import com.itlesports.nightmaremode.rendering.InfiniteSlabRender;
import net.minecraft.src.InventoryPlayer;
import net.minecraft.src.ItemStack;
import net.minecraft.src.RenderPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(RenderPlayer.class)
public class SlabPlayerRenderMixin {
    @Redirect(method = "renderSpecials", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/src/InventoryPlayer;getCurrentItem()Lnet/minecraft/src/ItemStack;"))
    private ItemStack useSlabHandPose(InventoryPlayer inventory) {
        return InfiniteSlabRender.forDisplay(inventory.getCurrentItem());
    }
}
