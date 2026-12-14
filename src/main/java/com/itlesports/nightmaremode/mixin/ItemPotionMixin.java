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

    @Inject(method = "onEaten", at = @At("RETURN"))
    private void finishExpeditionTonic(ItemStack stack, net.minecraft.src.World world, EntityPlayer player,
                                       CallbackInfoReturnable<ItemStack> cir) {
        if (!world.isRemote && stack != null && stack.hasTagCompound())
            com.itlesports.nightmaremode.expansion.ExpeditionInfusions.sip(stack, player);
    }

    @Inject(method = "getMaxItemUseDuration", at = @At("HEAD"),cancellable = true)
    private void makePotionsDrinkQuicker(ItemStack par1ItemStack, CallbackInfoReturnable<Integer> cir){
        cir.setReturnValue(20);
    }
    @Inject(method = "onUsedInCrafting", at = @At("HEAD"), cancellable = true)
    private void doNotGivePlayerItemWhenUsedInCrafting(EntityPlayer player, ItemStack outputStack, CallbackInfo ci){
        // used so that emptying potions through the crafting grid doesn't give you duplicated glass bottles
        ci.cancel();
    }

}
