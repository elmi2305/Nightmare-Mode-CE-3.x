package com.itlesports.nightmaremode.item.items.christmas;

import btw.item.items.ArmorItemWool;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.CreativeTabs;

public class ItemHolidayArmor extends ArmorItemWool {
    private final int defaultColor;
    private final String texturePrefix;

    public ItemHolidayArmor(int itemId, int armorType, int durability, int defaultColor, String unlocalizedName, String textureName) {
        super(itemId, armorType);
        this.defaultColor = defaultColor;
        this.texturePrefix = unlocalizedName;
        this.setMaxDamage(durability);
        this.setCreativeTab(CreativeTabs.tabCombat);
        this.setUnlocalizedName(unlocalizedName);
        this.setTextureName(textureName);
    }

    @Override
    public int getDefaultColor() {
        return this.defaultColor;
    }

    @Override
    public boolean hasCustomColors() {
        return false;
    }

    @Override
    public String getWornTextureDirectory() {
        return "nightmare:textures/armor/";
    }

    @Override
    public String getWornTexturePrefix() {
        return this.texturePrefix;
    }

    @Override
    public boolean hasSecondRenderLayerWhenWorn() {
        return false;
    }

    @Override
    @Environment(EnvType.CLIENT)
    public boolean requiresMultipleRenderPasses() {
        return false;
    }
}
