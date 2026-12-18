package com.itlesports.nightmaremode.skill;

import btw.community.nightmaremode.NightmareMode;

import java.util.function.Consumer;

public final class SkillRewardActions {
    public static final int NETHER_ACCESS_PROGRESS_REQUIRED = 20;
    public static final int WITHER_SUMMON_PROGRESS_REQUIRED = 6;
    private SkillRewardActions() {
    }

    private static SkillUnlockAction playerReward(Consumer<SkillTreeData> reward) {
        return (player, world) -> {
            // world replay has no player; personal bonuses are rebuilt for each player.
            if (player == null) return;
            SkillTreeData data = player.getData(NightmareMode.SKILL_TREE);
            reward.accept(data);
            player.setData(NightmareMode.SKILL_TREE, data);
        };
    }

    private static SkillUnlockAction worldReward(Consumer<WorldSkillData> reward) {
        return (player, world) -> {
            // mixed rewards must not apply their global bonuses again during player replay.
            if (SkillRewardReload.isReplayingPlayer()) return;
            WorldSkillData data = world.getData(NightmareMode.WORLD_SKILL_TREE);
            reward.accept(data);
            world.setData(NightmareMode.WORLD_SKILL_TREE, data);
        };
    }

    public static SkillUnlockAction addCarcassHarvestSpeed(float amount) {
        return playerReward(data -> data.carcassHarvestSpeedBonus += amount);
    }

    public static SkillUnlockAction addGlobalPollutionReduction(float amount) {
        return worldReward(data -> data.globalPollutionReduction += amount);
    }

    public static SkillUnlockAction addPermanentXpHotbarSlots(int amount) {
        return playerReward(data -> data.permanentXpHotbarSlots = Math.min(5, data.permanentXpHotbarSlots + amount));
    }

    public static SkillUnlockAction unlockSecondInventoryRow() {
        return playerReward(data -> data.secondInventoryRowUnlocked = true);
    }

    public static SkillUnlockAction addBlockBreakSpeed(float amount) {
        return playerReward(data -> data.blockBreakSpeedBonus += amount);
    }

    public static SkillUnlockAction addMobLootChance(float amount) {
        return playerReward(data -> data.mobLootChanceBonus += amount);
    }

    public static SkillUnlockAction addGlobalBloodOrbRate(float amount) {
        return worldReward(data -> data.globalBloodOrbRateBonus += amount);
    }

    public static SkillUnlockAction addGlobalMobLootChance(float amount) {
        return worldReward(data -> data.globalMobLootChanceBonus += amount);
    }

    public static SkillUnlockAction setTallGrassBreaksInstantly() {
        return playerReward(data -> data.grassBreaksInstantly = true);
    }

    public static SkillUnlockAction unlockDiamondHarvest() {
        return playerReward(data -> data.canHarvestDiamondOre = true);
    }

    public static SkillUnlockAction addDiamondHarvestProgress() {
        return (player, world) -> {
            if (player == null) return;
            SkillTreeData data = player.getData(NightmareMode.SKILL_TREE);
            data.diamondHarvestProgress++;
            data.canHarvestDiamondOre = data.diamondHarvestProgress >= 5;
            player.setData(NightmareMode.SKILL_TREE, data);
            if (data.canHarvestDiamondOre) {
                WorldSkillData worldData = world.getData(NightmareMode.WORLD_SKILL_TREE);
                worldData.diamondExtractionUnlocked = true;
                world.setData(NightmareMode.WORLD_SKILL_TREE, worldData);
            }
        };
    }

    public static SkillUnlockAction addLeatherArmorProgress() {
        return playerReward(data -> data.leatherArmorUnlockProgress++);
    }

    public static SkillUnlockAction addIronIngotRecipeProgress() {
        return playerReward(data -> data.ironIngotRecipeUnlockProgress++);
    }

    public static SkillUnlockAction unlockVillagerCuring() {
        return playerReward(data -> data.canCureVillagers = true);
    }

    public static SkillUnlockAction slowFoodSpoilage() {
        return multiplyFoodSpoilageRate(0.95F);
    }

    public static SkillUnlockAction slowFoodSpoilageGlobally() {
        return multiplyFoodSpoilageRateGlobally(0.95F);
    }

    public static SkillUnlockAction multiplyFoodSpoilageRateGlobally(float multiplier) {
        return worldReward(data -> data.globalFoodSpoilageRateMultiplier *= multiplier);
    }

    public static SkillUnlockAction slowVillagerStarvationGlobally(float multiplier) {
        return worldReward(data -> data.globalVillagerHungerDrainRateMultiplier *= multiplier);
    }

    public static SkillUnlockAction multiplyFoodSpoilageRate(float multiplier) {
        return playerReward(data -> data.foodSpoilageRateMultiplier *= multiplier);
    }

    public static SkillUnlockAction thermalResilience(int percent) {
        return playerReward(data -> data.thermalReduction = Math.max(data.thermalReduction, Math.min(40, percent)));
    }

    public static SkillUnlockAction hydrationDiscipline(int percent) {
        return playerReward(data -> data.hydrationReduction = Math.max(data.hydrationReduction, percent));
    }

    public static SkillUnlockAction addClayCookTimeReduction(int ticks) {
        return playerReward(data -> data.clayCookTimeReductionTicks += ticks);
    }

    public static SkillUnlockAction addIronDustDrops(int amount) {
        return playerReward(data -> data.ironDustDropBonus += amount);
    }

    public static SkillUnlockAction addCoalDustDrops(int amount) {
        return playerReward(data -> data.coalDustDropBonus += amount);
    }

    public static SkillUnlockAction addIronPileChance(float amount) {
        return playerReward(data -> data.ironPileChanceBonus += amount);
    }

    public static SkillUnlockAction addGlobalIronPileChance(float amount) {
        return worldReward(data -> data.globalIronPileChanceBonus += amount);
    }

    public static SkillUnlockAction addKilnSpeed(float amount) {
        return playerReward(data -> data.kilnSpeedBonus += amount);
    }

    public static SkillUnlockAction addMovementSpeed(float amount) {
        return playerReward(data -> data.movementSpeedBonus += amount);
    }

    public static SkillUnlockAction addHeatDamageReduction(float amount) {
        return playerReward(data -> data.heatDamageReduction += amount);
    }

    public static SkillUnlockAction addArmorDurabilitySaveChance(float amount) {
        return playerReward(data -> data.armorDurabilitySaveChance += amount);
    }

    public static SkillUnlockAction addRangedDamage(float amount) {
        return playerReward(data -> data.rangedDamageBonus += amount);
    }

    public static SkillUnlockAction addMillstoneSpeed(float amount) {
        return playerReward(data -> data.millstoneSpeedBonus += amount);
    }

    public static SkillUnlockAction addMachineSpeed(float amount) {
        return playerReward(data -> data.machineSpeedBonus += amount);
    }

    public static SkillUnlockAction doubleLithiumDrops() {
        return playerReward(data -> data.doubleLithiumDrops = true);
    }

    public static SkillUnlockAction unlockStrataThreeOre() {
        return playerReward(data -> data.canMineStrataThreeOre = true);
    }

    public static SkillUnlockAction addDiamondRockDropChance(float amount) {
        return playerReward(data -> data.diamondRockDropChanceBonus += amount);
    }

    public static SkillUnlockAction guaranteeDiamondRockDrop() {
        return playerReward(data -> data.diamondRockDropChanceBonus = 1.0F);
    }

    public static SkillUnlockAction addDoubleNickelRockChance(float amount) {
        return playerReward(data -> data.doubleNickelRockChance += amount);
    }

    public static SkillUnlockAction addHammerDurabilitySaveChance(float amount) {
        return playerReward(data -> data.hammerDurabilitySaveChance += amount);
    }

    public static SkillUnlockAction addCisternSpeed(float amount) {
        return playerReward(data -> data.cisternSpeedBonus += amount);
    }

    public static SkillUnlockAction addOxygenLossReduction(float amount) {
        return playerReward(data -> data.oxygenLossReduction += amount);
    }

    public static SkillUnlockAction addCrystalDropChance(float amount) {
        return playerReward(data -> data.crystalDropChanceBonus += amount);
    }

    public static SkillUnlockAction addMeleeDamage(float amount) {
        return playerReward(data -> data.meleeDamageBonus += amount);
    }

    public static SkillUnlockAction addShovelSpeed(float amount) {
        return playerReward(data -> data.shovelSpeedBonus += amount);
    }

    public static SkillUnlockAction addBlazeRodDropChance(float amount) {
        return playerReward(data -> data.blazeRodDropChanceBonus += amount);
    }

    public static SkillUnlockAction addHempSeedChance(float amount) {
        return playerReward(data -> data.hempSeedChanceBonus += amount);
    }

    public static SkillUnlockAction addTwigDropChance(float amount) {
        return playerReward(data -> data.twigDropChanceBonus += amount);
    }

    public static SkillUnlockAction addRareFishChance(float amount) {
        return playerReward(data -> data.rareFishChanceBonus += amount);
    }

    public static SkillUnlockAction addTallGrassPlantFiberChance(float amount) {
        return playerReward(data -> data.tallGrassPlantFiberChanceBonus += amount);
    }

    public static SkillUnlockAction setDeathItemLossChance(float chance) {
        return playerReward(data -> data.deathItemLossChance = Math.max(0.0F, Math.min(1.0F, chance)));
    }

    public static SkillUnlockAction addDeathItemLossChance(float chance) {
        return playerReward(data -> data.deathItemLossChance = Math.max(0.0F, Math.min(1.0F, data.deathItemLossChance + chance)));
    }

    public static SkillUnlockAction alwaysDropPlantFiberFromTallGrass() {
        return playerReward(data -> data.tallGrassAlwaysDropsPlantFiber = true);
    }

    public static SkillUnlockAction unlockXpAboveThirty() {
        return playerReward(data -> data.canExceedXpLevelThirty = true);
    }

    public static SkillUnlockAction unlockNetherWartFarming() {
        return playerReward(data -> data.canFarmNetherWart = true);
    }

    public static SkillUnlockAction unlockExperienceGain() {
        return playerReward(data -> data.canGainExperience = true);
    }

    public static SkillUnlockAction addEnchantCostReduction(float amount) {
        return playerReward(data -> data.enchantCostReduction += amount);
    }

    public static SkillUnlockAction addHotbarSlots(int amount) {
        return playerReward(data -> data.extraHotbarSlots = Math.min(3, data.extraHotbarSlots + amount));
    }

    public static SkillUnlockAction unlockThirdInventoryRow() {
        return playerReward(data -> data.thirdInventoryRowUnlocked = true);
    }

    public static SkillUnlockAction setVillagerProfessionChangeChance(float chance) {
        return playerReward(data -> data.villagerProfessionChangeChance = chance);
    }

    public static SkillUnlockAction unlockCisternUse() {
        return playerReward(data -> data.canUseCistern = true);
    }

    public static SkillUnlockAction unlockEnchantmentTableUse() {
        return playerReward(data -> data.canUseEnchantmentTable = true);
    }

    public static SkillUnlockAction addXpGain(float amount) {
        return playerReward(data -> data.xpGainBonus += amount);
    }

    public static SkillUnlockAction addGlobalXpGain(float amount) {
        return worldReward(data -> data.globalXpGainBonus += amount);
    }

    public static SkillUnlockAction unlockBrewingStandUse() {
        return playerReward(data -> data.canUseBrewingStand = true);
    }

    public static SkillUnlockAction addBrewingSpeed(float amount) {
        return playerReward(data -> data.brewingSpeedBonus += amount);
    }

    public static SkillUnlockAction unlockCrystalMining() {
        return playerReward(data -> data.canMineCrystals = true);
    }

    public static SkillUnlockAction unlockNetherrackMining() {
        return playerReward(data -> data.canMineNetherrack = true);
    }

    public static SkillUnlockAction unlockNetherAccess() {
        return worldReward(data -> data.netherAccessUnlocked = true);
    }

    public static SkillUnlockAction addNetherAccessProgress() {
        return worldReward(data -> {
            data.netherAccessUnlockProgress++;
            data.netherAccessUnlocked = data.netherAccessUnlockProgress >= NETHER_ACCESS_PROGRESS_REQUIRED;
        });
    }

    public static SkillUnlockAction disableWoodGravity() {
        return worldReward(data -> data.woodBlocksIgnoreSkybaseGravity = true);
    }

    public static SkillUnlockAction addWoodGravityProgress() {
        return worldReward(data -> {
            data.woodGravityUnlockProgress++;
            data.woodBlocksIgnoreSkybaseGravity = data.woodGravityUnlockProgress >= 4;
        });
    }

    public static SkillUnlockAction addWitherSummonProgress() {
        return worldReward(data -> {
            data.witherSummonUnlockProgress++;
            data.witherSummoningUnlocked = data.witherSummonUnlockProgress >= WITHER_SUMMON_PROGRESS_REQUIRED;
        });
    }

    public static SkillUnlockAction addEndAccessProgress() {
        return worldReward(data -> {
            data.endAccessUnlockProgress++;
            data.endAccessUnlocked = data.endAccessUnlockProgress >= 1;
        });
    }
}
