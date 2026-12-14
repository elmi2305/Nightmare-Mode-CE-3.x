package com.itlesports.nightmaremode.util;

import btw.block.BTWBlocks;
import btw.community.nightmaremode.NightmareMode;
import btw.entity.attribute.BTWAttributes;
import btw.item.BTWItems;
import com.itlesports.nightmaremode.item.JourneyAlloys;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.util.elements.NMDamageSource;
import com.itlesports.nightmaremode.worldgen.JourneyBiome;
import com.itlesports.nightmaremode.worldgen.OverworldTierHelper;
import net.minecraft.src.*;

import static com.itlesports.nightmaremode.util.ThermalBalance.Climate;

public final class JourneyTemperature {
    private JourneyTemperature() {}

    public static int icon(EntityPlayer player) {
        return ThermalBalance.frame(player.getData(NightmareMode.TEMPERATURE));
    }

    public static boolean insulated(EntityLivingBase wearer) {
        if (JourneyAlloys.TEMPERSTEEL.wornBy(wearer)) return true;
        return JourneyAlloys.CRYOLITE.wornBy(wearer) || lined(wearer);
    }

    private static boolean lined(EntityLivingBase wearer) {
        return ArmorSetHelper.getPieceCount(wearer, NMItems.linedHelmet, NMItems.linedChestplate,
                NMItems.linedLeggings, NMItems.linedBoots) == 4;
    }

    private static int warmth(EntityPlayer player) {
        int value = 0;
        for (int slot = 1; slot <= 4; slot++) {
            ItemStack stack = player.getCurrentItemOrArmor(slot);
            if (!ArmorSetHelper.isIntact(stack)) continue;
            Item item = stack.getItem();
            if (item == NMItems.linedHelmet || item == NMItems.linedChestplate
                    || item == NMItems.linedLeggings || item == NMItems.linedBoots) value += 21;
            else if (item == BTWItems.woolHelmet || item == BTWItems.woolChest
                    || item == BTWItems.woolLeggings || item == BTWItems.woolBoots) value += 16;
            else if (item == Item.helmetLeather || item == Item.plateLeather
                    || item == Item.legsLeather || item == Item.bootsLeather
                    || item == BTWItems.paddedHelmet || item == BTWItems.paddedChest
                    || item == BTWItems.paddedLeggings || item == BTWItems.paddedBoots) value += 11;
            else value += 6;
        }
        AttributeInstance weight = player.getEntityAttribute(BTWAttributes.armorWeight);
        if (weight != null) value += Math.max(0, Math.min(24, (int)weight.getAttributeValue()));
        return value;
    }

    private static Climate climate(EntityPlayer player, int x, int z) {
        if (player.dimension == -1) return Climate.SCORCHING;
        OverworldTierHelper.Region region = OverworldTierHelper.getRegion(player.worldObj, player.posX, player.posZ);
        if (region == OverworldTierHelper.Region.CRUEL_DESERT) return player.worldObj.isDaytime() ? Climate.SCORCHING : Climate.DESERT;
        if (region == OverworldTierHelper.Region.FROZEN_WASTES) return Climate.WASTES;
        BiomeGenBase biome = player.worldObj.getBiomeGenForCoords(x, z);
        JourneyBiome type = JourneyBiome.at(biome);
        if (type == JourneyBiome.VOLCANIC_CALDERA) return Climate.SCORCHING;
        if (type == JourneyBiome.GLACIAL_FROSTPEAK) return Climate.GLACIAL;
        if (type == JourneyBiome.SNOWY_VALLEY || biome.getEnableSnow()) return Climate.SNOW;
        if (type == JourneyBiome.DRY_FLATS || biome.temperature >= 1.5F) return Climate.DESERT;
        return Climate.MILD;
    }

    // sampling only the occupied column and already-loaded neighbors keeps this off the chunk generator.
    private static boolean sheltered(World world, int x, int y, int z) {
        if (world.canBlockSeeTheSky(x, y, z)) return false;
        for (int top = y + 1; top < 256; top++)
            if (world.isBlockNormalCube(x, top, z)) return true;
        return false;
    }

    private static boolean nearHearth(World world, int x, int y, int z) {
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (dx * dx + dz * dz > 10 || !world.blockExists(x + dx, y, z + dz)) continue;
                for (int yy = Math.max(0, y - 2); yy <= Math.min(255, y + 2); yy++) {
                    int id = world.getBlockId(x + dx, yy, z + dz);
                    if (id == Block.fire.blockID || id == Block.lavaStill.blockID || id == Block.lavaMoving.blockID)
                        return true;
                    if (id == BTWBlocks.smallCampfire.blockID || id == BTWBlocks.mediumCampfire.blockID
                            || id == BTWBlocks.largeCampfire.blockID) return true;
                }
            }
        }
        return false;
    }

    public static void tick(EntityPlayer player) {
        World world = player.worldObj;
        if (world.isRemote || !player.isEntityAlive() || player.ticksExisted % 20 != 0) return;
        int previous = player.getData(NightmareMode.TEMPERATURE);
        if (player.capabilities.disableDamage || (player.dimension != 0 && player.dimension != -1)) {
            if (previous != 0) player.setData(NightmareMode.TEMPERATURE, 0);
            return;
        }
        int x = MathHelper.floor_double(player.posX);
        int y = Math.max(0, Math.min(255, MathHelper.floor_double(player.posY)));
        int z = MathHelper.floor_double(player.posZ);
        if (!world.blockExists(x, y, z)) return;
        Climate climate = climate(player, x, z);
        boolean roof = player.dimension == 0 && sheltered(world, x, y, z);
        boolean heat = player.dimension == -1 ? ArmorSetHelper.isProtectedFromNetherAmbientHeat(player)
                : ArmorSetHelper.isProtectedFromDesertHeat(player);
        boolean cold = JourneyAlloys.CRYOLITE.wornBy(player) || JourneyAlloys.TEMPERSTEEL.wornBy(player);
        heat |= com.itlesports.nightmaremode.expansion.ExpeditionInfusions.cooling(player);
        int current = ThermalBalance.next(previous, world.getWorldTime(), climate, world.isDaytime(),
                roof, roof && y < 55, !roof && world.canLightningStrikeAtPos(x, y, z),
                player.isInWater(), world.getSavedLightValue(EnumSkyBlock.Block, x, y, z),
                nearHearth(world, x, y, z), warmth(player), heat, cold);
        current = ThermalBalance.resist(previous, current,
                player.getData(NightmareMode.SKILL_TREE).thermalReduction, player.ticksExisted / 20);
        if (current != previous) player.setData(NightmareMode.TEMPERATURE, current);
        if (world.getWorldTime() < 120000L || Math.abs(current) < ThermalBalance.WARNING) return;
        boolean hot = current > 0;
        player.addPotionEffect(new PotionEffect(hot ? Potion.digSlowdown.id : Potion.moveSlowdown.id, 50, 0));
        if (Math.abs(current) < ThermalBalance.DANGER) return;
        if (hot) {
            if (player.ticksExisted % 300 == 0) JourneyThirst.drain(player, 1);
            if (player.ticksExisted % 240 == 0) player.addPotionEffect(new PotionEffect(Potion.confusion.id, 100, 0));
        }
        // the outer bands and Nether already have their own cold or fire damage timer.
        if (climate == Climate.WASTES || player.dimension == -1
                || OverworldTierHelper.getRegion(world, player.posX, player.posZ) == OverworldTierHelper.Region.CRUEL_DESERT)
            return;
        if (player.ticksExisted % 100 == 0 && player.hurtResistantTime <= 0)
            player.attackEntityFrom(hot ? NMDamageSource.heatstroke : NMDamageSource.hypothermia, 1.0F);
    }
}
