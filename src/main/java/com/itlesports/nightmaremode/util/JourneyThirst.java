package com.itlesports.nightmaremode.util;

import btw.community.nightmaremode.NightmareMode;
import com.itlesports.nightmaremode.skill.SkillTreeData;
import com.itlesports.nightmaremode.util.elements.NMDamageSource;
import api.util.MiscUtils;
import net.minecraft.src.EnumMovingObjectType;
import net.minecraft.src.Material;
import net.minecraft.src.MovingObjectPosition;
import net.minecraft.src.EntityPlayer;
import net.minecraft.src.Potion;
import net.minecraft.src.PotionEffect;

public final class JourneyThirst {
    private JourneyThirst() {}

    public static int level(EntityPlayer player) {
        return player.getData(NightmareMode.THIRST);
    }

    public static void restore(EntityPlayer player, int amount) {
        if (amount <= 0) return;
        player.setData(NightmareMode.THIRST, Math.min(100, level(player) + Math.min(100, amount)));
        if (!player.worldObj.isRemote) player.getData(NightmareMode.SKILL_TREE).dehydrationTicks = 0;
    }

    private static boolean vulnerable(EntityPlayer player) {
        return !player.worldObj.isRemote && !player.capabilities.disableDamage
                && !player.capabilities.isCreativeMode && player.isEntityAlive();
    }

    private static int sprintPercent(EntityPlayer player) {
        return com.itlesports.nightmaremode.item.JourneyAlloys.GRAPHITE.wornBy(player) ? 50 : 100;
    }

    // for extra one-off costs; neither armour nor heat can change the ordinary base drain
    public static void drain(EntityPlayer player, int amount) {
        if (amount > 0 && vulnerable(player)) spend(player, Math.min(100, amount) * 100);
    }

    private static void spend(EntityPlayer player, int centipoints) {
        int thirst = level(player);
        if (thirst <= 0) return;
        SkillTreeData data = player.getData(NightmareMode.SKILL_TREE);
        int total = HydrationClock.accumulate(data.thirstProgress, centipoints, data.hydrationReduction);
        data.thirstProgress = total % HydrationClock.UNIT;
        if (total >= HydrationClock.UNIT) {
            int remaining = Math.max(0, thirst - total / HydrationClock.UNIT);
            player.setData(NightmareMode.THIRST, remaining);
            if (remaining == 0 && player.isSprinting()) player.setSprinting(false);
        }
    }

    private static void warn(EntityPlayer player, Potion effect) {
        if (!player.isPotionActive(effect.id)) player.addPotionEffect(new PotionEffect(effect.id, 40, 0));
    }

    public static int drinkFromSource(EntityPlayer player, int ticks) {
        if (!vulnerable(player) || !player.isSneaking() || player.getCurrentEquippedItem() != null
                || level(player) >= 100) return 0;
        MovingObjectPosition hit = MiscUtils.getMovingObjectPositionFromPlayerHitWaterAndLava(player.worldObj, player, true);
        if (hit == null || hit.typeOfHit != EnumMovingObjectType.TILE
                || player.getDistanceSq(hit.blockX + 0.5, hit.blockY + 0.5, hit.blockZ + 0.5) > 6.25
                || player.worldObj.getBlockMaterial(hit.blockX, hit.blockY, hit.blockZ) != Material.water
                || player.worldObj.getBlockMetadata(hit.blockX, hit.blockY, hit.blockZ) != 0) return 0;
        if (++ticks < 40) return ticks;
        if (MiscUtils.doesWaterHaveValidSource(player.worldObj, hit.blockX, hit.blockY, hit.blockZ, 128)) {
            restore(player, 5);
            player.worldObj.playSoundAtEntity(player, "random.drink", 0.5F, 1.0F);
        }
        return 0;
    }

    public static void tick(EntityPlayer player) {
        if (!vulnerable(player)) return;
        int elapsed = player.ticksExisted;
        if (elapsed % 125 == 0) {
            int cost = (elapsed % 375 == 0 ? 100 : 0) + (player.isSprinting() ? sprintPercent(player) : 0);
            if (cost != 0) spend(player, cost);
        }

        int thirst = level(player);
        if (thirst <= 10 && elapsed % 100 == 0) {
            warn(player, Potion.digSlowdown);
            warn(player, Potion.moveSlowdown);
        }
        SkillTreeData data = player.getData(NightmareMode.SKILL_TREE);
        if (thirst > 0) {
            data.dehydrationTicks = 0;
            return;
        }
        if (player.isSprinting()) player.setSprinting(false);
        if (++data.dehydrationTicks >= HydrationClock.GRACE) {
            data.dehydrationTicks = 0;
            player.attackEntityFrom(NMDamageSource.dehydration, 1.0F);
        }
    }
}
