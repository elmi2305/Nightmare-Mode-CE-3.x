package com.itlesports.nightmaremode.mixin;

import api.world.WorldUtils;
import btw.BTWMod;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.item.items.ItemAlloyPickaxe;
import net.minecraft.src.EntityLivingBase;
import net.minecraft.src.Enchantment;
import net.minecraft.src.EnchantmentHelper;
import net.minecraft.src.ItemStack;
import net.minecraft.src.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

@Mixin(EnchantmentHelper.class)
public class EnchantmentHelperMixin {
    @ModifyConstant(method = "calcItemStackEnchantability", constant = @Constant(intValue = 15))
    private static int increaseEnchantability(int constant){
        return 30;
    }

    @Inject(method = "calcItemStackEnchantability", at = @At("TAIL"),cancellable = true)
    private static void manageItemEnchantabilityScore(Random rand, int iTableSlotNum, int iNumBookShelves, ItemStack stack, CallbackInfoReturnable<Integer> cir){
        if (WorldUtils.gameProgressHasWitherBeenSummonedServerOnly()) {
            int a = cir.getReturnValue();
            if(iTableSlotNum == 0){a+=1;}
            if(a>7 && iTableSlotNum == 1){a = 7;}
            if(a<5 && iTableSlotNum == 1){a = 4;}
            cir.setReturnValue((a << 1) + iNumBookShelves % 2);
        } else if(WorldUtils.gameProgressHasNetherBeenAccessedServerOnly()){
            int a = cir.getReturnValue();
            if(iTableSlotNum == 0){a+=1;}
            if(a>8 && iTableSlotNum == 1){a = 8;}
            if(a<5 && iTableSlotNum == 1){a = 5;}
            cir.setReturnValue(MathHelper.floor_double(((a << 1) + iNumBookShelves % 2) / 1.5));
        }
    }

    @Inject(method = "getEnchantmentLevel", at = @At("RETURN"), cancellable = true)
    private static void applyVerdantFortune(int enchantment, ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (stack != null && stack.getItem() instanceof ItemAlloyPickaxe && stack.getItem() == NMItems.verdantPickaxe
                && enchantment == Enchantment.fortune.effectId) {
            cir.setReturnValue(cir.getReturnValue() + 1);
        }
    }

    @Inject(method = "getFortuneModifier", at = @At("RETURN"), cancellable = true)
    private static void applyVerdantFortuneToPotion(EntityLivingBase entity, CallbackInfoReturnable<Integer> cir) {
        ItemStack held = entity.getHeldItem();
        if (held != null && held.getItem() == NMItems.verdantPickaxe && entity.isPotionActive(BTWMod.potionFortune)) {
            int boostedPotion = entity.getActivePotionEffect(BTWMod.potionFortune).getAmplifier() + 2;
            if (boostedPotion > cir.getReturnValue()) cir.setReturnValue(boostedPotion);
        }
    }

    @Inject(method = "getLootingModifier", at = @At("RETURN"), cancellable = true)
    private static void applyVerdantLooting(EntityLivingBase entity, CallbackInfoReturnable<Integer> cir) {
        ItemStack held = entity.getHeldItem();
        if (held != null && held.getItem() == NMItems.verdantSword) {
            cir.setReturnValue(cir.getReturnValue() + 1);
        }
    }
}
