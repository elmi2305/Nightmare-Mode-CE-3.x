package com.itlesports.nightmaremode.skill;

import api.world.data.DataSyncManager;
import btw.community.nightmaremode.NightmareMode;
import com.itlesports.nightmaremode.block.NMBlocks;
import com.itlesports.nightmaremode.world.JourneyProfile;
import com.itlesports.nightmaremode.world.SandboxRules;
import net.minecraft.src.*;

public class SkillHandler {
    private static final ThreadLocal<Boolean> APPLYING_ALL_SKILLS = new ThreadLocal<>();

    public static SkillTreeData getPlayerData(EntityPlayer player) {
        SkillTreeData data = SkillRewardReload.validatePlayer(player);
        if (!SkillRewardReload.isReplaying() && NightmareMode.allSkillsUnlocked && !NightmareMode.lockDownCreative
                && !Boolean.TRUE.equals(APPLYING_ALL_SKILLS.get())) {
            unlockAllSkills(player, data);
            data = player.getData(NightmareMode.SKILL_TREE);
        }
        return data;
    }

    public static WorldSkillData getWorldData(World world) {
        return SkillRewardReload.validateWorld(world, false);
    }

    public static boolean isUnlocked(EntityPlayer player, SkillNode node) {
        if (node == null || player == null) {
            return false;
        }
        if (node.worldReward && isWorldUnlocked(player.worldObj, node)) {
            return true;
        }
        return getPlayerData(player).isUnlocked(node);
    }

    public static boolean isUnlocked(EntityPlayer player, String nodeId) {
        return isUnlocked(player, SkillRegistry.getNode(nodeId));
    }

    public static boolean isWorldUnlocked(World world, SkillNode node) {
        return world != null && ((NightmareMode.allSkillsUnlocked && !NightmareMode.lockDownCreative) || getWorldData(world).isUnlocked(node));
    }

    public static void unlockAllSkillsForTester(EntityPlayerMP player) {
        unlockAllSkills(player, player.getData(NightmareMode.SKILL_TREE));
        sync(player);
    }

    public static void clearSkillsForTester(EntityPlayerMP player) {
        if (player.worldObj == null || player.worldObj.isRemote) return;
        NightmareMode.allSkillsUnlocked = false;
        WorldSkillData worldData = getWorldData(player.worldObj);
        worldData.clearUnlockedNodes();
        player.worldObj.setData(NightmareMode.WORLD_SKILL_TREE, worldData);
        SkillTreeData playerData = player.getData(NightmareMode.SKILL_TREE);
        playerData.getUnlockedNodes().clear();
        playerData.rewardsSchema = 0;
        player.setData(NightmareMode.SKILL_TREE, playerData);
        SkillRewardReload.validateWorld(player.worldObj, true);
        SkillRewardReload.validatePlayer(player);
        for (Object entry : player.mcServer.getConfigurationManager().playerEntityList) {
            if (entry instanceof EntityPlayerMP online && online != player) SkillRewardReload.validatePlayer(online);
        }
        sync(player);
    }

    private static void unlockAllSkills(EntityPlayer player, SkillTreeData playerData) {
        if (player.worldObj == null) {
            return;
        }

        boolean changed = false;
        APPLYING_ALL_SKILLS.set(true);
        try {
            WorldSkillData worldData = getWorldData(player.worldObj);
            for (SkillNode node : SkillRegistry.getNodes()) {
                if (node.worldReward) {
                    if (!playerData.isUnlocked(node)) {
                        playerData.unlock(node);
                        changed = true;
                    }
                    if (!worldData.isUnlocked(node)) {
                        worldData.unlock(node);
                        changed = true;
                        node.reward.getAction().apply(player, player.worldObj);
                    }
                } else if (!playerData.isUnlocked(node)) {
                    playerData.unlock(node);
                    changed = true;
                    node.reward.getAction().apply(player, player.worldObj);
                }
            }
            if (changed) {
                playerData.rewardsSchema = 0;
                worldData.rewardsRevision++;
            }
            player.setData(NightmareMode.SKILL_TREE, playerData);
            player.worldObj.setData(NightmareMode.WORLD_SKILL_TREE, worldData);
            recordJourneySkillProgress(player);
        } finally {
            APPLYING_ALL_SKILLS.remove();
        }
        if (changed) SkillRewardReload.validatePlayer(player);
    }

    public static boolean hasUnlockedAllParents(EntityPlayer player, SkillNode node) {
        for (SkillNode parent : node.parents) {
            if (parent != null && !isUnlocked(player, parent)) {
                return false;
            }
        }
        return true;
    }

    public static boolean isEligible(EntityPlayer player, SkillNode node) {
        return player != null && (!NightmareMode.lockDownCreative || !player.capabilities.isCreativeMode)
                && !SandboxRules.isSandbox(player.worldObj) && node != null
                && !isUnlocked(player, node)
                && hasUnlockedAllParents(player, node)
                && node.triggerCondition.test(player, player.worldObj);
    }

    public static boolean tryUnlock(EntityPlayerMP player, String nodeId) {
        if (SandboxRules.isSandbox(player.worldObj)
                || NightmareMode.lockDownCreative && player.capabilities.isCreativeMode) {
            sendStatus(player, "Skills cannot be unlocked in Sandbox.");
            return false;
        }
        SkillNode node = SkillRegistry.getNode(nodeId);
        if (!isEligible(player, node)
                && !(NightmareMode.unlockSkillsWithClick && !NightmareMode.lockDownCreative)) {
            sendStatus(player, "Skill is not ready to unlock.");
            return false;
        }

        SkillTreeData playerData = getPlayerData(player);
        WorldSkillData worldData = getWorldData(player.worldObj);
        if (node.onUnlockConsume != null) {
            node.onUnlockConsume.apply(player, player.worldObj);
        }
        playerData.unlock(node);
        if (node.worldReward) {
            worldData.unlock(node);
            worldData.rewardsRevision++;
        }
        node.reward.getAction().apply(player, player.worldObj);
        player.setData(NightmareMode.SKILL_TREE, playerData);
        player.worldObj.setData(NightmareMode.WORLD_SKILL_TREE, worldData);
        if (node.worldReward) {
            for (Object entity : player.mcServer.getConfigurationManager().playerEntityList) {
                if (entity instanceof EntityPlayer online) SkillRewardReload.validatePlayer(online);
            }
        }
        recordJourneySkillProgress(player);
        sync(player);
        sendStatus(player, "Unlocked skill: " + node.name);
        return true;
    }

    private static void recordJourneySkillProgress(EntityPlayer player) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote) return;
        JourneyProfile profile = JourneyProfile.getOrCreate(player.worldObj);
        profile.recordSkillState(player, player.worldObj);
        player.worldObj.setData(NightmareMode.JOURNEY_PROFILE, profile);
    }

    public static void incrementBlocksMined(EntityPlayer player, int blockId, int metadata) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote) {
            return;
        }
        SkillTreeData data = getPlayerData(player);
        data.blocksMined++;
        if (blockId == Block.oreCoal.blockID) {
            data.coalOreMined++;
        } else if (blockId == Block.oreIron.blockID) {
            data.ironOreMined++;
        } else if (blockId == Block.oreDiamond.blockID) {
            data.diamondOreMined++;
        } else if (blockId == Block.tallGrass.blockID) {
            data.tallGrassMined++;
        }
        if (blockId == Block.blockClay.blockID) {
            data.clayMined++;
        }
        if (blockId == Block.stone.blockID) {
            data.stoneMined++;
        }
        if (NMBlocks.nickelOre != null && blockId == NMBlocks.nickelOre.blockID) {
            data.nickelOreMined++;
        }
        if (blockId == Block.stone.blockID && (metadata & 3) == 0) {
            data.strataOneStoneMined++;
        }
        if (blockId == Block.dirt.blockID) {
            data.dirtMined++;
        }
        if (blockId == Block.leaves.blockID) {
            data.leavesMined++;
        }
        player.setData(NightmareMode.SKILL_TREE, data);
    }

    public static boolean isMatureCrop(World world, Block block, int x, int y, int z, int metadata) {
        if (block instanceof btw.block.blocks.HempCropBlock) return (metadata & 8) != 0 || (metadata & 7) >= 7;
        if (block instanceof btw.block.blocks.WheatCropTopBlock) return (metadata & 7) >= 3;
        if (block instanceof btw.block.blocks.WheatCropBlock) {
            return world.getBlockId(x, y + 1, z) == btw.block.BTWBlocks.wheatCropTop.blockID
                    && (world.getBlockMetadata(x, y + 1, z) & 7) >= 3;
        }
        return (block instanceof api.block.blocks.CropsBlock || block instanceof BlockCrops) && (metadata & 7) >= 7;
    }

    public static void incrementGlassAnvilsBroken(EntityPlayer player) {
        increment(player, 1, data -> data.glassAnvilsBroken++);
    }

    public static void incrementMatureCropsHarvested(EntityPlayer player) {
        increment(player, 1, data -> data.fullyGrownCropsHarvested++);
    }

    public static void incrementMobKill(EntityPlayer player, net.minecraft.src.EntityLivingBase killed) {
        if (player == null || killed == null || player.worldObj.isRemote || !(killed instanceof IMob)) {
            return;
        }
        SkillTreeData data = getPlayerData(player);
        data.mobsKilled++;
        JourneyProfile profile = JourneyProfile.getOrCreate(player.worldObj);
        profile.recordMobKills(player, data.mobsKilled);
        player.worldObj.setData(NightmareMode.JOURNEY_PROFILE, profile);
        if (killed instanceof net.minecraft.src.EntityZombie) {
            data.zombiesKilled++;
        } else if (killed instanceof net.minecraft.src.EntitySkeleton) {
            data.skeletonsKilled++;
        }
        if (killed instanceof EntityWitch) {
            data.witchesKilled++;
        }
        if (killed instanceof EntityEnderman) {
            data.endermenKilled++;
        }
        if (killed instanceof EntitySpider) {
            data.spidersKilled++;
        }
        if (killed instanceof EntitySlime) {
            data.slimesKilled++;
        }
        if (killed instanceof EntityWither) {
            data.withersKilled++;
        }
        player.setData(NightmareMode.SKILL_TREE, data);
    }

    public static void incrementFishCaught(EntityPlayer player, boolean rare) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote) {
            return;
        }
        SkillTreeData data = getPlayerData(player);
        data.fishCaught++;
        if (rare) {
            data.rareItemsCaught++;
        }
        player.setData(NightmareMode.SKILL_TREE, data);
    }

    public static void incrementAnimalsTamed(EntityPlayer player) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote) {
            return;
        }
        SkillTreeData data = getPlayerData(player);
        data.animalsTamed++;
        player.setData(NightmareMode.SKILL_TREE, data);
    }

    public static void incrementAnimalsBred(EntityPlayer player) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote) {
            return;
        }
        SkillTreeData data = getPlayerData(player);
        data.animalsBred++;
        player.setData(NightmareMode.SKILL_TREE, data);
    }

    public static void incrementPotionsBrewed(EntityPlayer player, int count) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote || count <= 0) {
            return;
        }
        SkillTreeData data = getPlayerData(player);
        data.potionsBrewed += count;
        player.setData(NightmareMode.SKILL_TREE, data);
    }

    public static void incrementFoodCooked(EntityPlayer player, int count) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote || count <= 0) {
            return;
        }
        SkillTreeData data = getPlayerData(player);
        data.foodCooked += count;
        player.setData(NightmareMode.SKILL_TREE, data);
    }

    public static void incrementBooksCrafted(EntityPlayer player, int count) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote || count <= 0) {
            return;
        }
        SkillTreeData data = getPlayerData(player);
        data.booksCrafted += count;
        player.setData(NightmareMode.SKILL_TREE, data);
    }

    public static void incrementBookshelvesCrafted(EntityPlayer player, int count) {
        increment(player, count, data -> data.bookshelvesCrafted += count);
    }

    public static void incrementSaplingsPlanted(EntityPlayer player) {
        increment(player, 1, data -> data.saplingsPlanted++);
    }

    public static void incrementCropsPlanted(EntityPlayer player) {
        increment(player, 1, data -> data.cropsPlanted++);
    }

    public static void incrementWeedsRemoved(EntityPlayer player) {
        increment(player, 1, data -> data.weedsRemoved++);
    }

    public static void incrementCowsMilked(EntityPlayer player) {
        increment(player, 1, data -> data.cowsMilked++);
    }

    public static void incrementTradesCompleted(EntityPlayer player) {
        increment(player, 1, data -> data.tradesCompleted++);
    }

    public static void incrementJumps(EntityPlayer player) {
        increment(player, 1, data -> data.jumps++);
    }

    public static void incrementArrowsFired(EntityPlayer player) {
        increment(player, 1, data -> data.arrowsFired++);
    }

    public static void incrementTurntableRotations(EntityPlayer player) {
        increment(player, 1, data -> data.turntableRotations++);
    }

    public static void incrementIronNuggetsKilned(EntityPlayer player, int count) {
        increment(player, count, data -> data.ironNuggetsKilned += count);
    }

    public static void recordCraftedOutput(EntityPlayer player, ItemStack output) {
        if (player == null || output == null || player.worldObj == null || player.worldObj.isRemote) {
            return;
        }
        SkillTreeData data = getPlayerData(player);
        if (data.recordCraftedOutput(output)) {
            player.setData(NightmareMode.SKILL_TREE, data);
            if (player instanceof EntityPlayerMP serverPlayer) {
                sync(serverPlayer);
            }
        }
    }

    public static void recordCurrentBiome(EntityPlayer player) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote) {
            return;
        }
        BiomeGenBase biome = player.worldObj.getBiomeGenForCoords(
                MathHelper.floor_double(player.posX),
                MathHelper.floor_double(player.posZ));
        if (biome == null) {
            return;
        }
        SkillTreeData data = getPlayerData(player);
        if (data.visitBiome(biome.biomeID)) {
            player.setData(NightmareMode.SKILL_TREE, data);
        }
    }

    private static void increment(EntityPlayer player, int amount, java.util.function.Consumer<SkillTreeData> increment) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote || amount <= 0) {
            return;
        }
        SkillTreeData data = getPlayerData(player);
        increment.accept(data);
        player.setData(NightmareMode.SKILL_TREE, data);
    }

    public static boolean canHarvestDiamondOre(EntityPlayer player) {
        return player != null && getPlayerData(player).canHarvestDiamondOre;
    }

    public static boolean canExplodeDiamondOre(World world) {
        if (world == null) return false;
        if (NightmareMode.allSkillsUnlocked && !NightmareMode.lockDownCreative) return true;
        WorldSkillData worldData = getWorldData(world);
        if (worldData.diamondExtractionUnlocked) return true;
        for (Object entity : world.playerEntities) {
            if (entity instanceof EntityPlayer player && canHarvestDiamondOre(player)) {
                worldData.diamondExtractionUnlocked = true;
                if (!world.isRemote) world.setData(NightmareMode.WORLD_SKILL_TREE, worldData);
                return true;
            }
        }
        return false;
    }

    public static boolean hasNetherAccess(EntityPlayer player) {
        return player != null && ((NightmareMode.allSkillsUnlocked && !NightmareMode.lockDownCreative)
                || getWorldData(player.worldObj).netherAccessUnlocked);
    }

    public static boolean woodBlocksIgnoreSkybaseGravity(World world) {
        return world != null && ((NightmareMode.allSkillsUnlocked && !NightmareMode.lockDownCreative)
                || getWorldData(world).woodBlocksIgnoreSkybaseGravity);
    }

    public static void sync(EntityPlayerMP player) {
        if (player.worldObj instanceof WorldServer worldServer) {
            DataSyncManager.syncPlayerDataToAllPlayers(worldServer, NightmareMode.SKILL_TREE);
            DataSyncManager.syncWorldDataToAllPlayers(worldServer, NightmareMode.WORLD_SKILL_TREE);
        }
    }

    public static void sendStatus(EntityPlayer player, String message) {
        if (!(player instanceof EntityPlayerMP playerMP)) {
            return;
        }
        ChatMessageComponent text = new ChatMessageComponent();
        text.addText(message);
        text.setColor(EnumChatFormatting.AQUA);
        playerMP.sendChatToPlayer(text);
    }
}
