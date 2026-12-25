package com.itlesports.nightmaremode.mixin;

import btw.inventory.container.WorkbenchContainer;
import net.minecraft.src.EntityPlayer;
import net.minecraft.src.Item;
import net.minecraft.src.ItemPotion;
import net.minecraft.src.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemPotion.class)
public class ItemPotionMixin extends Item {
    public ItemPotionMixin(int par1) {
        super(par1);
    }

    @Inject(method = "getMaxItemUseDuration", at = @At("HEAD"),cancellable = true)
    private void makePotionsDrinkQuicker(ItemStack par1ItemStack, CallbackInfoReturnable<Integer> cir){
        cir.setReturnValue(20);
    }
    @Inject(method = "onUsedInCrafting", at = @At("HEAD"), cancellable = true)
    private void doNotGivePlayerItemWhenUsedInCrafting(EntityPlayer player, ItemStack outputStack, CallbackInfo ci){
        // only cancel returning an empty bottle when the recipe output itself is an empty glass bottle (emptying potions)
        if (outputStack != null && outputStack.itemID == Item.glassBottle.itemID) {
            ci.cancel();
        }
    }

}
