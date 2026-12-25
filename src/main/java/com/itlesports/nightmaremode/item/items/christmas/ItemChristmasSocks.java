package com.itlesports.nightmaremode.item.items.christmas;

import net.minecraft.src.EntityPlayer;
import net.minecraft.src.Potion;
import net.minecraft.src.PotionEffect;

public class ItemChristmasSocks extends ItemHolidayArmor {
    private final int potionId;
    private final int potionAmplifier;

    public ItemChristmasSocks(int itemId, String unlocalizedName, String textureName, int defaultColor, int potionId, int potionAmplifier) {
        super(itemId, 3, 110, defaultColor, unlocalizedName, textureName);
        this.potionId = potionId;
        this.potionAmplifier = potionAmplifier;
    }

    public void applySockEffect(EntityPlayer player) {
        if (player == null || player.worldObj.isRemote) return;
        int duration = (this.potionId == Potion.nightVision.id) ? 260 : 60;
        player.addPotionEffect(new PotionEffect(this.potionId, duration, this.potionAmplifier, true));
    }
}
