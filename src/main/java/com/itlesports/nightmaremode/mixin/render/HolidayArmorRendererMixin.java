package com.itlesports.nightmaremode.mixin.render;

import api.item.items.ArmorItemMod;
import btw.entity.model.PlayerArmorModel;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.item.items.christmas.ItemHolidayArmor;
import com.itlesports.nightmaremode.rendering.entities.models.HolidayArmorModels;
import net.minecraft.src.Item;
import net.minecraft.src.ItemStack;
import net.minecraft.src.ModelBiped;
import net.minecraft.src.RenderBiped;
import net.minecraft.src.RenderPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.IdentityHashMap;
import java.util.Map;

@Mixin({RenderPlayer.class, RenderBiped.class})
public abstract class HolidayArmorRendererMixin {
    @Unique private final Map<Item, ModelBiped> holidayModels = new IdentityHashMap<>();

    // keep btw's slot visibility, animation state, texture binding and enchantment passes
    @ModifyVariable(method = "shouldRenderPassModArmor", at = @At("STORE"), ordinal = 0, remap = false)
    private ModelBiped selectHolidayModel(ModelBiped original, ItemStack stack, int slot, ArmorItemMod armor) {
        if (!(armor instanceof ItemHolidayArmor) || armor == NMItems.uglyChristmasSweater) return original;
        ModelBiped model = this.holidayModels.computeIfAbsent(armor,
                item -> HolidayArmorModels.create(item, original instanceof PlayerArmorModel));
        model.isSneak = original.isSneak;
        model.heldItemLeft = original.heldItemLeft;
        model.heldItemRight = original.heldItemRight;
        model.aimedBow = original.aimedBow;
        return model;
    }
}

