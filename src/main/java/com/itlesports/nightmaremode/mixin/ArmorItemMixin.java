package com.itlesports.nightmaremode.mixin;

import api.entity.attribute.AttributeOperation;
import api.item.items.ArmorItem;
import com.google.common.collect.Multimap;
import com.itlesports.nightmaremode.util.JourneyTemperature;
import net.minecraft.src.AttributeModifier;
import net.minecraft.src.EnumArmorMaterial;
import net.minecraft.src.ItemArmor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@Mixin(ArmorItem.class)
public abstract class ArmorItemMixin extends ItemArmor {
    @Unique
    private static final UUID[] INSULATION_ATTRIBUTE_UUIDS = new UUID[]{
            UUID.fromString("6a4f1b2e-9c83-4d71-8e52-3b7a1f4c9d01"),
            UUID.fromString("6a4f1b2e-9c83-4d71-8e52-3b7a1f4c9d02"),
            UUID.fromString("6a4f1b2e-9c83-4d71-8e52-3b7a1f4c9d03"),
            UUID.fromString("6a4f1b2e-9c83-4d71-8e52-3b7a1f4c9d04")
    };

    private ArmorItemMixin(int id, EnumArmorMaterial material, int renderIndex, int armorType) {
        super(id, material, renderIndex, armorType);
    }

    @Inject(method = "getItemAttributeModifiers", at = @At("RETURN"))
    private void addInsulationAttribute(CallbackInfoReturnable<Multimap> cir) {
        Multimap modifiers = cir.getReturnValue();
        String key = JourneyTemperature.INSULATION.getAttributeUnlocalizedName();
        if (modifiers == null || modifiers.containsKey(key)) return;
        int insulation = JourneyTemperature.insulation(this);
        if (insulation > 0 && this.armorType >= 0 && this.armorType < INSULATION_ATTRIBUTE_UUIDS.length) {
            modifiers.put(key, new AttributeModifier(
                    INSULATION_ATTRIBUTE_UUIDS[this.armorType],
                    "Insulation",
                    insulation,
                    AttributeOperation.ADDITIVE.value));
        }
    }
}
