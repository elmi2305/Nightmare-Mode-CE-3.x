package com.itlesports.nightmaremode.util;

import btw.community.nightmaremode.NightmareMode;
import net.minecraft.src.EntityPlayer;

public final class JourneyThirst {
    private JourneyThirst() {}

    public static int level(EntityPlayer player) {
        return player.getData(NightmareMode.THIRST);
    }

    public static void restore(EntityPlayer player, int amount) {
        player.setData(NightmareMode.THIRST, Math.min(100, level(player) + amount));
    }

    public static void tick(EntityPlayer player) {
        if (player.worldObj.isRemote || player.capabilities.disableDamage || !player.isEntityAlive()) return;
        int elapsed = player.ticksExisted;
        int loss = (elapsed % 300 == 0 ? 1 : 0) + (player.isSprinting() && elapsed % 100 == 0 ? 1 : 0);
        int thirst = level(player);
        if (loss > 0 && thirst > 0) player.setData(NightmareMode.THIRST, Math.max(0, thirst - loss));
        if (thirst == 0 && player.isSprinting()) player.setSprinting(false);
    }
}
