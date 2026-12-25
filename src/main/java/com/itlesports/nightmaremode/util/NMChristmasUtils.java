package com.itlesports.nightmaremode.util;

import btw.community.nightmaremode.NightmareMode;
import com.itlesports.nightmaremode.mixin.interfaces.EntityFireworkRocketAccessor;
import net.minecraft.src.*;

import java.time.LocalDate;
import java.time.Month;

public class NMChristmasUtils {
    private NMChristmasUtils() {}

    public static boolean isNearChristmasDate() {
        LocalDate now = LocalDate.now();
        Month month = now.getMonth();
        int day = now.getDayOfMonth();
        return (month == Month.DECEMBER && day >= 15) || (month == Month.JANUARY && day <= 5);
    }

    public static boolean isChristmasToggleWindow() {
        LocalDate now = LocalDate.now();
        Month month = now.getMonth();
        int day = now.getDayOfMonth();
        return (month == Month.DECEMBER && day >= 24) || (month == Month.JANUARY && day <= 1);
    }

    public static boolean isChristmasActive() {
        return Boolean.TRUE.equals(NightmareMode.christmasSeason);
    }

    public static void spawnPresentFireworkBurst(World world, double x, double y, double z, int color1, int color2) {
        if (world == null || world.isRemote) return;

        ItemStack fireworkItem = new ItemStack(Item.firework);
        NBTTagCompound root = new NBTTagCompound();
        NBTTagCompound fireworks = new NBTTagCompound();
        NBTTagList explosions = new NBTTagList("Explosions");

        NBTTagCompound explosion = new NBTTagCompound();
        explosion.setByte("Type", (byte) 0); // small ball
        explosion.setIntArray("Colors", new int[]{color1, color2, 0xFFFFFF});
        explosion.setIntArray("FadeColors", new int[]{color2, 0xFFD83D});
        explosion.setBoolean("Trail", true);
        explosion.setBoolean("Flicker", true);
        explosions.appendTag(explosion);

        fireworks.setTag("Explosions", explosions);
        fireworks.setByte("Flight", (byte) 0);
        root.setTag("Fireworks", fireworks);
        fireworkItem.setTagCompound(root);

        EntityFireworkRocket rocket = new EntityFireworkRocket(world, x, y + 0.35D, z, fireworkItem);
        rocket.motionX = 0.0D;
        rocket.motionY = 0.0D;
        rocket.motionZ = 0.0D;
        ((EntityFireworkRocketAccessor) rocket).setLifetime(0);
        world.spawnEntityInWorld(rocket);
    }
}
