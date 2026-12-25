package com.itlesports.nightmaremode.item.items.christmas;

import net.minecraft.src.Potion;

public class ItemBloodElfShoes extends ItemChristmasSocks {
    public ItemBloodElfShoes(int itemId) {
        super(itemId, "nmBloodElfShoes", "nightmare:nmBloodElfShoes", 0x9E0B0B, Potion.digSpeed.id, 0);
        this.setMaxDamage(320);
    }

    @Override
    public String getWornTexturePrefix() {
        return "nmBloodElfShoes";
    }

    @Override
    public String getWornTextureDirectory() {
        return "nightmare:textures/armor/";
    }

    @Override
    public boolean hasSecondRenderLayerWhenWorn() {
        return false;
    }
}
