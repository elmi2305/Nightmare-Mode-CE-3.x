package com.itlesports.nightmaremode.mixin;

import com.itlesports.nightmaremode.item.items.ItemWaterVessel;
import emi.dev.emi.emi.recipe.EmiCookingRecipe;
import emi.dev.emi.emi.recipe.btw.EmiCampfireRecipe;
import net.minecraft.src.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = {EmiCookingRecipe.class, EmiCampfireRecipe.class}, remap = false)
public abstract class EmiWaterCookingMixin {
    // both registries store input ids only. emi needs the filled subtype for usage lookup.
    @ModifyArg(method = "<init>", remap = false, at = @At(value = "INVOKE", ordinal = 0, remap = true,
            target = "Lemi/dev/emi/emi/api/stack/EmiStack;of(Lnet/minecraft/src/ItemStack;)Lemi/dev/emi/emi/api/stack/EmiStack;"))
    private ItemStack showFilledDirtyVessel(ItemStack input) {
        return input.getItem() instanceof ItemWaterVessel vessel && vessel.isDirty() ? vessel.filled() : input;
    }
}
