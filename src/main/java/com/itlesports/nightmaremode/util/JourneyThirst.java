package com.itlesports.nightmaremode.util;

import btw.community.nightmaremode.NightmareMode;
import btw.item.BTWItems;
import btw.item.items.SoupItem;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.skill.SkillTreeData;
import com.itlesports.nightmaremode.util.elements.NMDamageSource;
import com.itlesports.nightmaremode.world.BalanceProfile;
import api.util.MiscUtils;
import net.minecraft.src.EnumMovingObjectType;
import net.minecraft.src.Material;
import net.minecraft.src.MovingObjectPosition;
import net.minecraft.src.EntityPlayer;
import net.minecraft.src.Item;
import net.minecraft.src.Potion;
import net.minecraft.src.PotionEffect;

public final class JourneyThirst {
    public static final String DRINK_CHANNEL = "nm|drink";

    private JourneyThirst() {}

    public static int level(EntityPlayer player) {
        return player.getData(NightmareMode.THIRST);
    }

    public static void restore(EntityPlayer player, int amount) {
        if (amount <= 0) return;
        player.setData(NightmareMode.THIRST, Math.min(100, level(player) + Math.min(100, amount)));
        if (!player.worldObj.isRemote) player.getData(NightmareMode.SKILL_TREE).dehydrationTicks = 0;
    }

    public static void afterMeal(EntityPlayer player, Item food) {
        if (food instanceof SoupItem || food == Item.bowlSoup || food == NMItems.creeperBallSoup) {
            restore(player, 12);
            int temperature = player.getData(NightmareMode.TEMPERATURE);
            if (temperature < 0) player.setData(NightmareMode.TEMPERATURE, Math.min(0, temperature + 3));
        } else if (food == Item.melon || food == BTWItems.mashedMelon || food == NMItems.honeyMelon) {
            restore(player, 6);
        } else if (food == Item.appleRed || food == Item.appleGold || food == NMItems.emeraldApple
                || food == NMItems.lifeFruit) {
            restore(player, 4);
        } else if (food == Item.carrot || food == BTWItems.carrot || food == BTWItems.cookedCarrot
                || food == Item.goldenCarrot || food == NMItems.mash || food == NMItems.dandelionMush) {
            restore(player, 2);
        } else if (food == Item.bucketMilk || food == BTWItems.milkChocolateBucket || food == NMItems.bloodMilk) {
            restore(player, 15);
        }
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
        int total = HydrationClock.accumulate(data.thirstProgress, centipoints, data.hydrationReduction,
                BalanceProfile.isCombatEasy());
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

    public static boolean canDrinkByHand(EntityPlayer player) {
        if (player.capabilities.disableDamage || player.capabilities.isCreativeMode || !player.isEntityAlive()
                || !player.isSneaking() || player.getCurrentEquippedItem() != null || level(player) >= 100) return false;
        MovingObjectPosition hit = MiscUtils.getMovingObjectPositionFromPlayerHitWaterAndLava(player.worldObj, player, true);
        // measure from the feet on both sides, accounting for the client's eye offset
        return hit != null && hit.typeOfHit == EnumMovingObjectType.TILE
                && player.getDistanceSq(hit.blockX + 0.5, hit.blockY + 0.5 + player.yOffset, hit.blockZ + 0.5) <= 6.25
                && player.worldObj.getBlockMaterial(hit.blockX, hit.blockY, hit.blockZ) == Material.water;
    }

    public static boolean drinkByHand(EntityPlayer player) {
        if (player.worldObj.isRemote || !canDrinkByHand(player)) return false;
        restore(player, 15);
        riskDirtyWater(player, true);
        player.worldObj.playSoundAtEntity(player, "random.drink", 0.5F, 1.0F);
        return true;
    }

    public static void riskDirtyWater(EntityPlayer player, boolean byHand) {
        double chance = HydrationClock.poisonChance(BalanceProfile.isCombatEasy(), byHand,
                NMUtils.getFirstFiveDaysMultiplier(player.worldObj));
        if (player.worldObj.rand.nextDouble() < chance) {
            player.addPotionEffect(new PotionEffect(Potion.poison.id, 200, 0));
        }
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
