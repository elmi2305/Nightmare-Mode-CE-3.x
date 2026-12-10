package com.itlesports.nightmaremode.mixin.blocks;

import com.itlesports.nightmaremode.item.items.ItemWaterVessel;
import net.minecraft.src.FurnaceRecipes;
import net.minecraft.src.ItemStack;
import net.minecraft.src.TileEntityFurnace;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(TileEntityFurnace.class)
public abstract class JourneyWaterOvenMixin {
    @Shadow private ItemStack[] furnaceItemStacks;

    @Redirect(method = {"canSmelt", "smeltItem"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/src/FurnaceRecipes;getSmeltingResult(I)Lnet/minecraft/src/ItemStack;"))
    private ItemStack preserveWaterAmount(FurnaceRecipes recipes, int inputId) {
        ItemStack input = this.furnaceItemStacks[0];
        return input != null && input.getItem() instanceof ItemWaterVessel vessel && vessel.isDirty()
                ? vessel.purify(input) : recipes.getSmeltingResult(inputId);
    }
}
