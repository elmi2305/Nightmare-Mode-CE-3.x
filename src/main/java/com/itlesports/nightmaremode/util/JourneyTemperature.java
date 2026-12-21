package com.itlesports.nightmaremode.util;

import btw.block.BTWBlocks;
import btw.community.nightmaremode.NightmareMode;
import btw.entity.attribute.BTWAttributes;
import btw.item.BTWItems;
import com.itlesports.nightmaremode.item.JourneyAlloys;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.util.elements.NMDamageSource;
import com.itlesports.nightmaremode.util.interfaces.INetherItem;
import com.itlesports.nightmaremode.world.BalanceProfile;
import com.itlesports.nightmaremode.worldgen.JourneyBiome;
import com.itlesports.nightmaremode.worldgen.OverworldTierHelper;
import net.minecraft.src.*;

import java.util.Collection;

import static com.itlesports.nightmaremode.util.ThermalBalance.Climate;
import static com.itlesports.nightmaremode.util.ThermalBalance.Heat;

public final class JourneyTemperature {
    public static final Attribute INSULATION = new RangedAttribute("generic.insulation", 0.0D, 0.0D, Double.MAX_VALUE)
            .func_111117_a("Insulation").setShouldWatch(true);

    private JourneyTemperature() {}

    public static int icon(EntityPlayer player) {
        return ThermalBalance.frame(player.getData(NightmareMode.TEMPERATURE));
    }

    public static boolean insulated(EntityLivingBase wearer) {
        return JourneyAlloys.TEMPERSTEEL.wornBy(wearer) || JourneyAlloys.CRYOLITE.wornBy(wearer);
    }

    public static boolean lined(EntityLivingBase wearer) {
        return ArmorSetHelper.getPieceCount(wearer, NMItems.linedHelmet, NMItems.linedChestplate,
                NMItems.linedLeggings, NMItems.linedBoots) == 4;
    }

    private static final int[] LATEGAME_INSULATION = {30, 50, 40, 20};
    private static final int[] NETHER_INSULATION = {21, 36, 28, 15};
    private static final int[] LINED_INSULATION = {18, 30, 24, 12};
    private static final int[] WOOL_INSULATION = {14, 22, 18, 10};
    private static final int[] LEATHER_INSULATION = {9, 16, 12, 7};
    private static final int[] ORDINARY_INSULATION = {5, 9, 7, 3};

    private static boolean isLateGameArmor(Item item) {
        return item == BTWItems.plateHelmet || item == BTWItems.plateBreastplate
                || item == BTWItems.plateLeggings || item == BTWItems.plateBoots
                || item == NMItems.bloodHelmet || item == NMItems.bloodChestplate
                || item == NMItems.bloodLeggings || item == NMItems.bloodBoots
                || item == NMItems.refinedPrismaHelmet || item == NMItems.refinedPrismaChestplate
                || item == NMItems.refinedPrismaLeggings || item == NMItems.refinedPrismaBoots
                || item == NMItems.deadzoneHelmet || item == NMItems.deadzoneChestplate
                || item == NMItems.deadzoneLeggings || item == NMItems.deadzoneBoots
                || item == NMItems.darkHelmet || item == NMItems.darkChestplate
                || item == NMItems.darkLeggings || item == NMItems.darkBoots
                || item == NMItems.sunHelmet || item == NMItems.sunChestplate
                || item == NMItems.sunLeggings || item == NMItems.sunBoots
                || item == NMItems.sunVisor || item == NMItems.sunReservoir
                || item == NMItems.enderHelmet || item == NMItems.enderChestplate
                || item == NMItems.enderLeggings || item == NMItems.enderBoots
                || item == NMItems.quicksilverHelmet || item == NMItems.quicksilverChestplate
                || item == NMItems.quicksilverLeggings || item == NMItems.quicksilverBoots
                || item == NMItems.endstoneHelmet || item == NMItems.endstoneChest
                || item == NMItems.endstoneLeggings || item == NMItems.endstoneBoots
                || JourneyAlloys.TEMPERSTEEL.ownsArmor(item)
                || JourneyAlloys.GRAVITITE.ownsArmor(item)
                || JourneyAlloys.SOLAR_QUARTZ.ownsArmor(item)
                || JourneyAlloys.ABYSS.ownsArmor(item)
                || JourneyAlloys.CRYOLITE.ownsArmor(item)
                || JourneyAlloys.AETHER.ownsArmor(item);
    }

    private static boolean isNetherArmor(Item item) {
        return item instanceof INetherItem
                || item == NMItems.reinforcedIronHelmet || item == NMItems.reinforcedIronChestplate
                || item == NMItems.reinforcedIronLeggings || item == NMItems.reinforcedIronBoots
                || JourneyAlloys.REFINED_DIAMOND.ownsArmor(item);
    }

    public static int insulation(Item item) {
        if (!(item instanceof ItemArmor armor)) return 0;
        int slot = armor.armorType;
        if (slot < 0 || slot >= 4) return 0;
        if (isLateGameArmor(item)) return LATEGAME_INSULATION[slot];
        if (isNetherArmor(item)) return NETHER_INSULATION[slot];
        if (item == NMItems.linedHelmet || item == NMItems.linedChestplate
                || item == NMItems.linedLeggings || item == NMItems.linedBoots) return LINED_INSULATION[slot];
        if (item == BTWItems.woolHelmet || item == BTWItems.woolChest
                || item == BTWItems.woolLeggings || item == BTWItems.woolBoots) return WOOL_INSULATION[slot];
        if (item == Item.helmetLeather || item == Item.plateLeather
                || item == Item.legsLeather || item == Item.bootsLeather
                || item == BTWItems.paddedHelmet || item == BTWItems.paddedChest
                || item == BTWItems.paddedLeggings || item == BTWItems.paddedBoots
                || item == BTWItems.tannedLeatherHelmet || item == BTWItems.tannedLeatherChest
                || item == BTWItems.tannedLeatherLeggings || item == BTWItems.tannedLeatherBoots
                || item == NMItems.anglerHelmet || item == NMItems.anglerChestplate
                || item == NMItems.anglerLeggings || item == NMItems.anglerBoots) return LEATHER_INSULATION[slot];
        return ORDINARY_INSULATION[slot];
    }

    public static int insulation(ItemStack stack) {
        if (!ArmorSetHelper.isIntact(stack) || !(stack.getItem() instanceof ItemArmor)) return 0;
        Collection modifiers = stack.getAttributeModifiers().get(INSULATION.getAttributeUnlocalizedName());
        if (modifiers == null || modifiers.isEmpty()) return insulation(stack.getItem());
        double base = 0.0D;
        double addPercent = 0.0D;
        double multPercent = 1.0D;
        for (Object entry : modifiers) {
            AttributeModifier mod = (AttributeModifier)entry;
            if (mod.getOperation() == 0) base += mod.getAmount();
            else if (mod.getOperation() == 1) addPercent += mod.getAmount();
            else if (mod.getOperation() == 2) multPercent *= 1.0D + mod.getAmount();
        }
        return Math.max(0, (int)Math.round(base * (1.0D + addPercent) * multPercent));
    }

    private static int warmth(EntityPlayer player) {
        int value = 0;
        for (int slot = 1; slot <= 4; slot++) {
            value += insulation(player.getCurrentItemOrArmor(slot));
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

    public static boolean isHeatSource(World world, int x, int y, int z, boolean coresteel) {
        Block block = Block.blocksList[world.getBlockId(x, y, z)];
        if (block == null) return false;
        if (block == Block.fire || block == BTWBlocks.stokedFire || block == Block.lavaMoving
                || block == Block.lavaStill || block == BTWBlocks.smallCampfire
                || block == BTWBlocks.mediumCampfire || block == BTWBlocks.largeCampfire) return true;
        // only the original open fires and lava prevent passive coresteel cooling
        if (coresteel) return false;
        // hellforges share a single active furnace block even when out of fuel
        if (block instanceof com.itlesports.nightmaremode.block.blocks.BlockHellforge)
            return world.getBlockTileEntity(x, y, z) instanceof TileEntityFurnace furnace && furnace.isBurning();
        return block == BTWBlocks.burningOven || block == BTWBlocks.burningLooseOven
                || block.getCanBlockLightItemOnFire(world, x, y, z)
                || block.getDoesFireDamageToEntities(world, x, y, z);
    }

    private static Heat heatSource(EntityPlayer player, int x, int y, int z) {
        if (player.handleLavaMovement()) return Heat.LAVA;
        if (player.isBurning() && !player.isInWater()) return Heat.BURNING;
        World world = player.worldObj;
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (dx * dx + dz * dz > 10 || !world.blockExists(x + dx, y, z + dz)) continue;
                for (int yy = Math.max(0, y - 2); yy <= Math.min(255, y + 2); yy++) {
                    if (isHeatSource(world, x + dx, yy, z + dz, false)) return Heat.NEARBY;
                }
            }
        }
        return Heat.NONE;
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
        boolean cave = roof && y < 55;
        boolean heat = player.dimension == -1 ? ArmorSetHelper.isProtectedFromNetherAmbientHeat(player)
                : ArmorSetHelper.isProtectedFromDesertHeat(player);
        boolean cold = JourneyAlloys.CRYOLITE.wornBy(player) || JourneyAlloys.TEMPERSTEEL.wornBy(player)
                || ThermalBalance.caveColdProtected(climate, cave, lined(player));
        heat |= com.itlesports.nightmaremode.expansion.ExpeditionInfusions.cooling(player);
        int exposure = ThermalBalance.exposurePercent(NMUtils.getWorldProgress(), BalanceProfile.isCombatEasy(),
                player.getData(NightmareMode.SKILL_TREE).thermalReduction);
        int current = ThermalBalance.next(previous, world.getWorldTime(), climate, world.isDaytime(),
                roof, cave, !roof && world.canLightningStrikeAtPos(x, y, z),
                player.isInWater(), world.getSavedLightValue(EnumSkyBlock.Block, x, y, z),
                heatSource(player, x, y, z), warmth(player), heat, cold, exposure, player.ticksExisted / 20);
        if (current != previous) player.setData(NightmareMode.TEMPERATURE, current);
        if (world.getWorldTime() < ThermalBalance.GRACE_END || Math.abs(current) < ThermalBalance.WARNING) return;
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
