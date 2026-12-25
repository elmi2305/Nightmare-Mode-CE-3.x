package com.itlesports.nightmaremode.util;

import btw.block.BTWBlocks;
import btw.item.BTWItems;
import com.itlesports.nightmaremode.block.NMBlocks;
import com.itlesports.nightmaremode.entity.EntityFallingPresent;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.item.items.christmas.ItemJellyBall;
import com.itlesports.nightmaremode.item.items.christmas.ItemSnowglobe;
import net.minecraft.src.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ChristmasPresentLoot {
    private static final int[] VALID_ENCHANT_IDS = new int[]{
            0, 1, 2, 3, 4, 5, 6, 16, 17, 18, 19, 20, 21, 32, 33, 34, 35, 48, 49, 50, 51
    };

    private ChristmasPresentLoot() {}

    public static void spawnFallingPresentNear(World world, double centerX, double centerZ, int minRadius, int maxRadius, Random rand) {
        spawnFallingPresentNear(world, centerX, centerZ, minRadius, maxRadius, 24, 72, rand);
    }

    public static void spawnFallingPresentNear(World world, double centerX, double centerZ, int minRadius, int maxRadius, int minHeightAbove, int maxHeightAbove, Random rand) {
        if (world == null || world.isRemote || world.provider.dimensionId != 0) return;

        double angle = rand.nextDouble() * Math.PI * 2.0D;
        double dist = minRadius + rand.nextDouble() * Math.max(1, maxRadius - minRadius);
        int x = MathHelper.floor_double(centerX + Math.cos(angle) * dist);
        int z = MathHelper.floor_double(centerZ + Math.sin(angle) * dist);

        if (!world.blockExists(x, 64, z)) return;

        int topY = world.getTopSolidOrLiquidBlock(x, z);
        if (topY < 10) topY = 64;
        int heightSpan = Math.max(1, maxHeightAbove - minHeightAbove);
        double spawnY = Math.min(248.0D, topY + minHeightAbove + rand.nextInt(heightSpan));

        boolean isNight = !world.isDaytime();
        ChristmasPresentRarity rarity = ChristmasPresentRarity.rollSpawnRarity(rand, isNight);
        EntityFallingPresent present = new EntityFallingPresent(world, x + 0.5D, spawnY, z + 0.5D, rarity);
        world.spawnEntityInWorld(present);
    }

    public static void openPresent(World world, EntityPlayer player, double x, double y, double z, ChristmasPresentRarity presentRarity) {
        if (world == null || world.isRemote) return;
        Random rand = world.rand;
        int worldProgress = NMUtils.getWorldProgress();
        boolean isNight = !world.isDaytime();

        boolean wearingSantaHat = player != null
                && player.inventory.armorInventory[3] != null
                && player.inventory.armorInventory[3].itemID == NMItems.santaHat.itemID;

        ChristmasPresentRarity itemTier = rollItemTier(presentRarity, isNight, wearingSantaHat, rand);
        ItemStack reward = pickReward(itemTier, worldProgress, rand);
        if (reward == null) {
            reward = new ItemStack(Item.cookie, 3);
        }

        EntityItem drop = new EntityItem(world, x, y + 0.2D, z, reward.copy());
        drop.motionX = (rand.nextDouble() - 0.5D) * 0.14D;
        drop.motionY = 0.24D;
        drop.motionZ = (rand.nextDouble() - 0.5D) * 0.14D;
        drop.delayBeforeCanPickup = 5;
        world.spawnEntityInWorld(drop);

        world.playSoundEffect(x, y, z, "random.levelup", 0.85F, 1.0F + rand.nextFloat() * 0.25F);
        NMChristmasUtils.spawnPresentFireworkBurst(world, x, y, z, presentRarity.getPrimaryColor(), presentRarity.getRibbonColor());

        if (player != null) {
            String countStr = reward.stackSize > 1 ? (" x" + reward.stackSize) : "";
            String msg = "" + EnumChatFormatting.BOLD + itemTier.getChatColor()
                    + "[" + itemTier.getDisplayName().toUpperCase() + "] "
                    + EnumChatFormatting.RESET + EnumChatFormatting.WHITE + "Found: "
                    + EnumChatFormatting.BOLD + itemTier.getChatColor()
                    + reward.getDisplayName() + countStr;
            ChatMessageComponent chat = new ChatMessageComponent();
            chat.addText(msg);
            player.sendChatToPlayer(chat);
        }
    }

    private static ChristmasPresentRarity rollItemTier(ChristmasPresentRarity presentRarity, boolean isNight, boolean wearingSantaHat, Random rand) {
        int base = presentRarity.getId();
        int roll = rand.nextInt(100);
        int upgradeChance = 6 + (isNight ? 5 : 0) + (wearingSantaHat ? 6 : 0);
        if (base == 4) {
            upgradeChance /= 2; // keep mythical upgrades genuinely rare
        }

        int tier = base;
        if (roll < upgradeChance && tier < 5) {
            tier++;
        } else if (roll >= 86 + (isNight ? 4 : 0) && tier > 0 && !wearingSantaHat) {
            tier--;
        }
        return ChristmasPresentRarity.fromId(tier);
    }

    private static ItemStack randomArcaneScroll(Random rand) {
        int enchId = VALID_ENCHANT_IDS[rand.nextInt(VALID_ENCHANT_IDS.length)];
        return new ItemStack(BTWItems.arcaneScroll, 1, enchId);
    }

    private static final class Reward extends WeightedRandomItem {
        private final ItemStack stack;

        private Reward(int weight, ItemStack stack) {
            super(weight);
            this.stack = stack;
        }
    }

    private static final class RewardPool {
        private final List<Reward> entries = new ArrayList<>();

        private void add(int weight, ItemStack stack) {
            this.entries.add(new Reward(weight, stack));
        }

        private ItemStack roll(Random rand) {
            return ((Reward) WeightedRandom.getRandomItem(rand, this.entries)).stack;
        }
    }

    private static ItemStack pickReward(ChristmasPresentRarity tier, int progress, Random rand) {
        // weights are relative within the rolled tier, after progression gates.
        // ordinary supplies weigh around 100. price permanent effects separately from single-use rewards.
        RewardPool pool = new RewardPool();
        switch (tier) {
            case COMMON -> {
                pool.add(100, new ItemStack(Item.cookie, 2 + rand.nextInt(4)));
                pool.add(110, new ItemStack(NMItems.candyCane, 1 + rand.nextInt(3)));
                pool.add(110, new ItemStack(BTWItems.chocolate, 1 + rand.nextInt(3)));
                pool.add(110, new ItemStack(NMItems.fruitcake, 1 + rand.nextInt(2)));
                pool.add(110, new ItemStack(NMItems.gingerbreadMan, 1 + rand.nextInt(3)));
                pool.add(70, new ItemStack(NMItems.lumpOfCoal, 3 + rand.nextInt(4)));
                pool.add(85, new ItemStack(NMItems.popperCracker, 1 + rand.nextInt(2)));
                pool.add(100, new ItemStack(NMItems.ornamentRed, 1 + rand.nextInt(2)));
                pool.add(100, new ItemStack(NMItems.superSnowball, 3 + rand.nextInt(4)));
                pool.add(100, new ItemStack(NMItems.jellyBall, 3 + rand.nextInt(4), rand.nextInt(6)));
                pool.add(70, new ItemStack(NMBlocks.pricklyBush, 1 + rand.nextInt(2)));
                pool.add(70, new ItemStack(Item.stick, 4 + rand.nextInt(6)));
                pool.add(120, new ItemStack(Block.wood, 2 + rand.nextInt(4), rand.nextInt(4)));
                pool.add(100, new ItemStack(NMItems.calamari, 1 + rand.nextInt(3)));
                pool.add(100, new ItemStack(BTWItems.cookedScrambledEggs, 1 + rand.nextInt(2)));
                if (progress == NMFields.PREHARDMODE) {
                    pool.add(120, new ItemStack(Item.coal, 3 + rand.nextInt(4)));
                    pool.add(120, new ItemStack(Item.bone, 3 + rand.nextInt(4)));
                    pool.add(120, new ItemStack(Item.arrow, 4 + rand.nextInt(5)));
                    pool.add(120, new ItemStack(Item.clay, 4 + rand.nextInt(5)));
                    pool.add(120, new ItemStack(BTWItems.hempSeeds, 1 + rand.nextInt(3)));
                } else {
                    pool.add(120, new ItemStack(BTWItems.nethercoal, 2 + rand.nextInt(3)));
                    pool.add(100, new ItemStack(Item.glowstone, 2 + rand.nextInt(4)));
                    pool.add(120, new ItemStack(Item.arrow, 6 + rand.nextInt(6)));
                }
            }
            case UNCOMMON -> {
                pool.add(110, new ItemStack(NMItems.candyCane, 2 + rand.nextInt(4)));
                pool.add(110, new ItemStack(NMItems.fruitcake, 2 + rand.nextInt(2)));
                pool.add(110, new ItemStack(NMItems.gingerbreadMan, 2 + rand.nextInt(3)));
                pool.add(110, new ItemStack(NMItems.peppermintBark, 2 + rand.nextInt(3)));
                pool.add(110, new ItemStack(NMItems.hotCocoaMug, 1 + rand.nextInt(2)));
                pool.add(110, new ItemStack(NMItems.eggnog, 1 + rand.nextInt(2)));
                pool.add(110, new ItemStack(NMItems.recallPotion, 1 + rand.nextInt(2)));
                pool.add(85, new ItemStack(NMItems.popperCracker, 2 + rand.nextInt(3)));
                pool.add(100, new ItemStack(NMItems.ornamentRed, 2 + rand.nextInt(3)));
                pool.add(100, new ItemStack(NMItems.ornamentBlue, 2 + rand.nextInt(4)));
                pool.add(100, new ItemStack(NMItems.ornamentGreen, 2 + rand.nextInt(3)));
                pool.add(100, new ItemStack(NMItems.superSnowball, 4 + rand.nextInt(5)));
                pool.add(100, new ItemStack(NMItems.frostbiteSnowball, 3 + rand.nextInt(5)));
                pool.add(100, new ItemStack(NMItems.jellyBall, 4 + rand.nextInt(5), rand.nextInt(6)));
                pool.add(100, new ItemStack(NMItems.jellyBall, 3 + rand.nextInt(4), ItemJellyBall.COLOR_FIRE));
                pool.add(100, new ItemStack(NMItems.jellyBall, 2 + rand.nextInt(3), ItemJellyBall.COLOR_SLIME));
                pool.add(100, new ItemStack(NMItems.snowglobe, 1 + rand.nextInt(2), rand.nextInt(ItemSnowglobe.VARIANTS.length)));
                pool.add(110, new ItemStack(NMItems.miracleFertilizer, 1 + rand.nextInt(2)));
                pool.add(70, new ItemStack(NMBlocks.pricklyBush, 2 + rand.nextInt(3)));
                pool.add(85, new ItemStack(Block.bookShelf, 1 + rand.nextInt(2)));
                pool.add(100, new ItemStack(BTWBlocks.hamper, 1));
                pool.add(100, new ItemStack(BTWBlocks.chest, 1));
                pool.add(120, new ItemStack(Block.wood, 4 + rand.nextInt(5), rand.nextInt(4)));
                // advanced foods & stews
                pool.add(100, new ItemStack(NMItems.calamariRoast, 1 + rand.nextInt(2)));
                pool.add(100, new ItemStack(NMItems.friedCalamari, 1 + rand.nextInt(2)));
                pool.add(85, new ItemStack(BTWItems.chowder, 1 + rand.nextInt(2)));
                pool.add(85, new ItemStack(BTWItems.cookedKebab, 1 + rand.nextInt(2)));
                pool.add(85, new ItemStack(BTWItems.steakDinner, 1 + rand.nextInt(2)));
                pool.add(85, new ItemStack(BTWItems.wolfDinner, 1 + rand.nextInt(2)));
                pool.add(85, new ItemStack(BTWItems.porkDinner, 1 + rand.nextInt(2)));
                pool.add(85, new ItemStack(BTWItems.heartyStew, 1 + rand.nextInt(2)));
                pool.add(85, new ItemStack(BTWItems.chickenSoup, 1 + rand.nextInt(2)));
                pool.add(85, new ItemStack(BTWItems.hamAndEggs, 1 + rand.nextInt(2)));
                pool.add(85, new ItemStack(BTWItems.steakAndPotatoes, 1 + rand.nextInt(2)));
                pool.add(85, new ItemStack(Item.pumpkinPie, 1 + rand.nextInt(2)));
                pool.add(100, new ItemStack(Item.goldenCarrot, 1 + rand.nextInt(2)));
                if (progress == NMFields.PREHARDMODE) {
                    pool.add(120, new ItemStack(BTWItems.ironOreChunk, 2 + rand.nextInt(3)));
                    pool.add(120, new ItemStack(BTWItems.ironNugget, 2 + rand.nextInt(4)));
                    pool.add(120, new ItemStack(Item.redstone, 3 + rand.nextInt(5)));
                } else {
                    pool.add(120, new ItemStack(BTWItems.ironNugget, 4 + rand.nextInt(5)));
                    pool.add(100, new ItemStack(Item.goldNugget, 3 + rand.nextInt(5)));
                    pool.add(120, new ItemStack(BTWItems.tannedLeather, 2 + rand.nextInt(3)));
                }

                pool.add(45, new ItemStack(NMItems.socksSpeed, 1));
                pool.add(45, new ItemStack(NMItems.socksJumpBoost, 1));
                pool.add(45, new ItemStack(NMItems.socksNightVision, 1));
                pool.add(55, new ItemStack(NMItems.elfSlippers, 1));
                pool.add(55, new ItemStack(NMItems.icicleDagger, 1));
                pool.add(55, new ItemStack(NMItems.tinselWhip, 1));
            }
            case RARE -> {
                pool.add(85, new ItemStack(NMItems.ornamentGold, 1 + rand.nextInt(2)));
                pool.add(100, new ItemStack(NMItems.ornamentBlue, 4 + rand.nextInt(4)));
                pool.add(100, new ItemStack(NMItems.ornamentGreen, 3 + rand.nextInt(4)));
                pool.add(110, new ItemStack(NMItems.teleportSnowball, 2 + rand.nextInt(4)));
                pool.add(100, new ItemStack(NMItems.jellyBall, 3 + rand.nextInt(4), ItemJellyBall.COLOR_WHITE));
                pool.add(100, new ItemStack(NMItems.jellyBall, 4 + rand.nextInt(4), ItemJellyBall.COLOR_FIRE));
                pool.add(80, new ItemStack(NMItems.jellyBall, 2 + rand.nextInt(3), ItemJellyBall.COLOR_EXPLOSIVE));
                pool.add(100, new ItemStack(NMItems.jellyBall, 2 + rand.nextInt(3), ItemJellyBall.COLOR_SHUFFLE));
                pool.add(100, new ItemStack(NMItems.jellyBall, 2 + rand.nextInt(3), ItemJellyBall.COLOR_SLIME));
                pool.add(100, new ItemStack(NMItems.snowglobe, 2 + rand.nextInt(2), rand.nextInt(ItemSnowglobe.VARIANTS.length)));
                pool.add(110, new ItemStack(NMItems.miracleFertilizer, 2 + rand.nextInt(3)));
                pool.add(110, new ItemStack(NMItems.superXPBottle, 1 + rand.nextInt(2)));
                pool.add(100, new ItemStack(NMItems.miniGolemSnowball, 1 + rand.nextInt(2)));
                pool.add(30, new ItemStack(NMItems.lifeFruit, 1));
                pool.add(30, new ItemStack(NMItems.honeyMelon, 1));
                pool.add(22, new ItemStack(NMItems.fruitSpeed, 1));
                pool.add(16, new ItemStack(NMItems.fruitDamage, 1));
                pool.add(22, new ItemStack(NMItems.fruitJump, 1));
                pool.add(16, new ItemStack(NMItems.fruitResist, 1));
                pool.add(55, new ItemStack(NMItems.diamondNugget, 1 + rand.nextInt(2)));
                pool.add(55, new ItemStack(NMItems.emeraldNugget, 1 + rand.nextInt(2)));
                pool.add(70, new ItemStack(Item.goldNugget, 2 + rand.nextInt(4)));
                pool.add(45, new ItemStack(Item.ingotIron, 1 + rand.nextInt(2)));
                pool.add(45, new ItemStack(Item.ingotGold, 1));
                pool.add(100, new ItemStack(NMItems.obsidianShard, 2 + rand.nextInt(4)));
                pool.add(85, new ItemStack(Block.obsidian, 1 + rand.nextInt(2), 1)); // crude obsidian
                pool.add(70, new ItemStack(BTWBlocks.lightningRod, 1));
                pool.add(70, new ItemStack(BTWBlocks.companionCube, 1));
                pool.add(70, new ItemStack(Item.book, 1 + rand.nextInt(2)));
                pool.add(85, new ItemStack(Block.bookShelf, 2 + rand.nextInt(2)));
                pool.add(75, randomArcaneScroll(rand));
                pool.add(100, new ItemStack(Item.appleGold, 1));
                if (progress == NMFields.PREHARDMODE) {
                    pool.add(120, new ItemStack(Item.silk, 1 + rand.nextInt(2)));
                    pool.add(120, new ItemStack(BTWItems.tannedLeather, 1 + rand.nextInt(2)));
                }
                if (progress >= NMFields.HARDMODE) {
                    pool.add(100, new ItemStack(BTWItems.soulFlux, 2 + rand.nextInt(3)));
                    pool.add(100, new ItemStack(Item.blazePowder, 1 + rand.nextInt(3)));
                    pool.add(100, new ItemStack(NMItems.bloodOrb, 1 + rand.nextInt(2)));
                    pool.add(55, new ItemStack(NMBlocks.bloodChest, 1));
                }
                if (progress >= NMFields.POSTWITHER) {
                    pool.add(120, new ItemStack(BTWItems.steelNugget, 2 + rand.nextInt(4)));
                    pool.add(100, new ItemStack(NMItems.magicArrow, 4 + rand.nextInt(5)));
                    pool.add(55, new ItemStack(NMBlocks.steelLocker, 1));
                }

                pool.add(50, new ItemStack(BTWItems.milkChocolateBucket, 1));
                pool.add(25, new ItemStack(Item.bucketLava, 1));
                pool.add(12, new ItemStack(Block.enchantmentTable, 1));
                pool.add(12, new ItemStack(Block.brewingStand, 1));
                pool.add(45, new ItemStack(NMBlocks.comfyBed, 1));
                pool.add(70, new ItemStack(NMItems.lightningBolt, 1));
                pool.add(6, new ItemStack(NMItems.infiniteCrudeTorch, 1));
                pool.add(45, new ItemStack(NMItems.creeperOysterSword, 1));
                pool.add(45, new ItemStack(NMItems.treasureHunter, 1));
                pool.add(35, new ItemStack(NMItems.slimeBounceBoots, 1));
                pool.add(9, new ItemStack(NMItems.magneticCandyCane, 1));
                pool.add(55, new ItemStack(NMItems.candyCaneSword, 1));
                pool.add(55, new ItemStack(NMItems.candyCaneHammer, 1));
                pool.add(45, new ItemStack(NMItems.mistletoeBlade, 1));
                pool.add(55, new ItemStack(NMItems.frostbitePickaxe, 1));
                pool.add(35, new ItemStack(NMItems.ultimateStoneAxe, 1));
                pool.add(35, new ItemStack(NMItems.santaHat, 1));
                pool.add(55, new ItemStack(NMItems.uglyChristmasSweater, 1));
                pool.add(45, new ItemStack(NMItems.reindeerAntlers, 1));
                pool.add(45, new ItemStack(NMItems.socksFireResistance, 1));
                pool.add(35, new ItemStack(NMItems.socksResistance, 1));
                pool.add(35, new ItemStack(NMItems.socksStrength, 1));
                pool.add(55, createWeakBloodSword(rand));
            }
            case EPIC -> {
                pool.add(55, new ItemStack(NMItems.jellyBall, 2 + rand.nextInt(3), ItemJellyBall.COLOR_BLACK));
                pool.add(100, new ItemStack(NMItems.jellyBall, 5 + rand.nextInt(4), ItemJellyBall.COLOR_WHITE));
                pool.add(80, new ItemStack(NMItems.jellyBall, 3 + rand.nextInt(3), ItemJellyBall.COLOR_EXPLOSIVE));
                pool.add(100, new ItemStack(NMItems.jellyBall, 3 + rand.nextInt(3), ItemJellyBall.COLOR_SHUFFLE));
                pool.add(100, new ItemStack(NMItems.jellyBall, 1 + rand.nextInt(2), ItemJellyBall.COLOR_GROWTH));
                pool.add(100, new ItemStack(NMItems.snowglobe, 2 + rand.nextInt(3), rand.nextInt(ItemSnowglobe.VARIANTS.length)));
                pool.add(110, new ItemStack(NMItems.superXPBottle, 2 + rand.nextInt(3)));
                pool.add(100, new ItemStack(NMItems.miniGolemSnowball, 2));
                pool.add(38, new ItemStack(NMItems.lifeFruit, 1 + rand.nextInt(2)));
                pool.add(38, new ItemStack(NMItems.honeyMelon, 1 + rand.nextInt(2)));
                pool.add(28, new ItemStack(NMItems.fruitSpeed, 1));
                pool.add(22, new ItemStack(NMItems.fruitDamage, 1));
                pool.add(28, new ItemStack(NMItems.fruitJump, 1));
                pool.add(22, new ItemStack(NMItems.fruitResist, 1));
                pool.add(110, new ItemStack(NMItems.teleportSnowball, 4 + rand.nextInt(4)));
                pool.add(60, new ItemStack(NMItems.diamondNugget, 2 + rand.nextInt(2)));
                pool.add(60, new ItemStack(NMItems.emeraldNugget, 2 + rand.nextInt(2)));
                pool.add(75, randomArcaneScroll(rand));
                if (progress == NMFields.PREHARDMODE) {
                    pool.add(90, new ItemStack(Item.silk, 1 + rand.nextInt(2)));
                    pool.add(55, new ItemStack(Item.ingotIron, 1 + rand.nextInt(2)));
                    pool.add(55, new ItemStack(Item.ingotGold, 1 + rand.nextInt(2)));
                    pool.add(80, new ItemStack(BTWItems.gear, 1 + rand.nextInt(2)));
                } else {
                    pool.add(70, new ItemStack(BTWItems.steelNugget, 1 + rand.nextInt(3)));
                    pool.add(55, new ItemStack(BTWItems.diamondIngot, 1));
                    pool.add(75, new ItemStack(NMItems.bloodOrb, 1 + rand.nextInt(2)));
                    pool.add(45, new ItemStack(Item.diamond, 1));
                    pool.add(40, new ItemStack(NMBlocks.bloodChest, 1));
                }
                if (progress >= NMFields.POSTWITHER) {
                    pool.add(85, new ItemStack(NMItems.bloodIngot, 1));
                    pool.add(85, new ItemStack(NMItems.refinedDiamondIngot, 1));
                    pool.add(100, new ItemStack(Item.enderPearl, 2 + rand.nextInt(3)));
                    pool.add(55, new ItemStack(NMBlocks.steelLocker, 1));
                }

                pool.add(70, new ItemStack(BTWItems.milkChocolateBucket, 1));
                pool.add(45, new ItemStack(NMBlocks.comfyBed, 1));
                pool.add(9, new ItemStack(NMItems.infiniteCrudeTorch, 1));
                pool.add(5, new ItemStack(NMItems.infiniteBonemeal, 1));
                pool.add(55, new ItemStack(NMItems.snowballCannon, 1));
                pool.add(7, new ItemStack(NMItems.santasSack, 1));
                pool.add(7, new ItemStack(NMItems.quiverNormal, 1));
                pool.add(12, new ItemStack(NMItems.quiverRotten, 1));
                pool.add(3, new ItemStack(NMItems.quiverMagic, 1));
                pool.add(12, new ItemStack(NMItems.infiniteSnowball, 1));
                pool.add(5, new ItemStack(NMItems.infiniteBandage, 1));
                pool.add(7, new ItemStack(NMItems.infiniteLooseDirtSlab, 1));
                pool.add(35, new ItemStack(NMItems.ultimateStoneAxe, 1));
                pool.add(35, new ItemStack(NMItems.grapplingHook, 1));
                pool.add(45, new ItemStack(NMItems.bloodElfShoes, 1));
                pool.add(45, new ItemStack(NMItems.creeperOysterSword, 1));
                pool.add(45, new ItemStack(NMItems.treasureHunter, 1));
                pool.add(35, new ItemStack(NMItems.slimeBounceBoots, 1));
                pool.add(12, new ItemStack(NMItems.magneticCandyCane, 1));
                pool.add(55, createWeakBloodSword(rand));
                pool.add(45, new ItemStack(NMItems.darknessSword, 1));
                pool.add(45, new ItemStack(NMItems.lightSword, 1));
                pool.add(45, new ItemStack(NMItems.snowmanScarf, 1));
                pool.add(25, new ItemStack(NMItems.socksRegeneration, 1));
                if (progress >= NMFields.HARDMODE) {
                    pool.add(3, new ItemStack(NMItems.infiniteSplashHealth, 1));
                }
                if (progress >= NMFields.POSTWITHER) {
                    pool.add(3, new ItemStack(NMItems.quiverBroadhead, 1));
                }
            }
            case LEGENDARY -> {
                pool.add(100, new ItemStack(NMItems.jellyBall, 2 + rand.nextInt(2), ItemJellyBall.COLOR_GROWTH));
                pool.add(55, new ItemStack(NMItems.jellyBall, 3 + rand.nextInt(4), ItemJellyBall.COLOR_BLACK));
                pool.add(80, new ItemStack(NMItems.jellyBall, 4 + rand.nextInt(3), ItemJellyBall.COLOR_EXPLOSIVE));
                pool.add(110, new ItemStack(NMItems.superXPBottle, 3 + rand.nextInt(3)));
                pool.add(45, new ItemStack(NMItems.lifeFruit, 2));
                pool.add(45, new ItemStack(NMItems.honeyMelon, 2));
                pool.add(35, new ItemStack(NMItems.fruitSpeed, 1 + rand.nextInt(2)));
                pool.add(28, new ItemStack(NMItems.fruitDamage, 1 + rand.nextInt(2)));
                pool.add(35, new ItemStack(NMItems.fruitJump, 1 + rand.nextInt(2)));
                pool.add(28, new ItemStack(NMItems.fruitResist, 1 + rand.nextInt(2)));
                pool.add(65, new ItemStack(NMItems.diamondNugget, 3 + rand.nextInt(3)));
                pool.add(65, new ItemStack(NMItems.emeraldNugget, 3 + rand.nextInt(3)));
                if (progress == NMFields.PREHARDMODE) {
                    pool.add(80, new ItemStack(BTWItems.tannedLeather, 2 + rand.nextInt(3)));
                    pool.add(60, new ItemStack(Item.ingotIron, 2 + rand.nextInt(3)));
                    pool.add(60, new ItemStack(Item.ingotGold, 2 + rand.nextInt(2)));
                } else if (progress == NMFields.HARDMODE) {
                    pool.add(65, new ItemStack(BTWItems.diamondIngot, 1 + rand.nextInt(2)));
                    pool.add(55, new ItemStack(NMItems.refinedDiamondIngot, 1));
                    pool.add(75, new ItemStack(BTWItems.steelNugget, 2 + rand.nextInt(3)));
                } else {
                    pool.add(70, new ItemStack(BTWItems.soulforgedSteelIngot, 1 + rand.nextInt(2)));
                    pool.add(60, new ItemStack(NMItems.bloodIngot, 1 + rand.nextInt(2)));
                    pool.add(25, new ItemStack(Item.netherStar, 1));
                    pool.add(18, new ItemStack(Block.beacon, 1));
                }

                pool.add(16, new ItemStack(NMItems.infiniteSnowball, 1));
                pool.add(4, new ItemStack(NMItems.permanentEnderPearl, 1));
                pool.add(7, new ItemStack(NMItems.infiniteBandage, 1));
                pool.add(10, new ItemStack(NMItems.infiniteLooseDirtSlab, 1));
                pool.add(7, new ItemStack(NMItems.infiniteBonemeal, 1));
                pool.add(10, new ItemStack(NMItems.santasSack, 1));
                pool.add(55, new ItemStack(NMItems.snowballCannon, 1));
                pool.add(35, new ItemStack(NMItems.grapplingHook, 1));
                pool.add(45, new ItemStack(NMItems.bloodElfShoes, 1));
                pool.add(35, new ItemStack(NMItems.superHorseWhistle, 1));
                pool.add(35, new ItemStack(NMItems.angelSquidBell, 1));
                pool.add(85, new ItemStack(NMItems.waterJellyBall, 1));
                pool.add(70, new ItemStack(NMItems.lavaJellyBall, 1));
                pool.add(10, new ItemStack(NMItems.quiverNormal, 1));
                pool.add(4, new ItemStack(NMItems.quiverMagic, 1));
                pool.add(45, new ItemStack(NMItems.darknessSword, 1));
                pool.add(45, new ItemStack(NMItems.lightSword, 1));
                pool.add(45, new ItemStack(NMItems.snowmanScarf, 1));
                if (progress == NMFields.PREHARDMODE) {
                    pool.add(55, new ItemStack(Item.pickaxeIron, 1));
                    pool.add(55, new ItemStack(Item.swordIron, 1));
                    pool.add(55, new ItemStack(Item.axeIron, 1));
                } else if (progress == NMFields.HARDMODE) {
                    pool.add(4, new ItemStack(NMItems.infiniteSplashHealth, 1));
                    pool.add(55, new ItemStack(Item.pickaxeDiamond, 1));
                    pool.add(55, new ItemStack(Item.swordDiamond, 1));
                } else {
                    pool.add(4, new ItemStack(NMItems.infiniteSplashHealth, 1));
                    pool.add(4, new ItemStack(NMItems.quiverBroadhead, 1));
                    pool.add(55, new ItemStack(BTWItems.steelPickaxe, 1));
                    pool.add(55, new ItemStack(BTWItems.steelSword, 1));
                }
            }
            case MYTHICAL -> {
                pool.add(100, new ItemStack(NMItems.jellyBall, 3 + rand.nextInt(2), ItemJellyBall.COLOR_GROWTH));
                pool.add(55, new ItemStack(NMItems.jellyBall, 5 + rand.nextInt(4), ItemJellyBall.COLOR_BLACK));
                pool.add(110, new ItemStack(NMItems.superXPBottle, 4 + rand.nextInt(4)));
                pool.add(55, new ItemStack(NMItems.lifeFruit, 2 + rand.nextInt(2)));
                pool.add(55, new ItemStack(NMItems.honeyMelon, 2 + rand.nextInt(2)));
                if (progress == NMFields.PREHARDMODE) {
                    pool.add(55, new ItemStack(BTWItems.diamondIngot, 1));
                    pool.add(65, new ItemStack(Item.ingotIron, 4 + rand.nextInt(3)));
                    pool.add(45, new ItemStack(Item.diamond, 1 + rand.nextInt(2)));
                } else if (progress == NMFields.HARDMODE) {
                    pool.add(65, new ItemStack(BTWItems.soulforgedSteelIngot, 1 + rand.nextInt(2)));
                    pool.add(55, new ItemStack(NMItems.refinedDiamondIngot, 1 + rand.nextInt(2)));
                    pool.add(55, new ItemStack(NMItems.bloodIngot, 1 + rand.nextInt(2)));
                } else {
                    pool.add(65, new ItemStack(BTWItems.soulforgedSteelIngot, 2 + rand.nextInt(2)));
                    pool.add(60, new ItemStack(NMItems.refinedDiamondIngot, 2));
                    pool.add(60, new ItemStack(NMItems.bloodIngot, 2));
                    pool.add(30, new ItemStack(Item.netherStar, 1));
                    pool.add(20, new ItemStack(Block.beacon, 1));
                }

                pool.add(6, new ItemStack(NMItems.permanentEnderPearl, 1));
                pool.add(20, new ItemStack(NMItems.infiniteSnowball, 1));
                pool.add(9, new ItemStack(NMItems.infiniteBandage, 1));
                pool.add(13, new ItemStack(NMItems.infiniteLooseDirtSlab, 1));
                pool.add(9, new ItemStack(NMItems.infiniteBonemeal, 1));
                pool.add(13, new ItemStack(NMItems.santasSack, 1));
                pool.add(35, new ItemStack(NMItems.grapplingHook, 1));
                pool.add(45, new ItemStack(NMItems.bloodElfShoes, 1));
                pool.add(35, new ItemStack(NMItems.superHorseWhistle, 1));
                pool.add(35, new ItemStack(NMItems.angelSquidBell, 1));
                pool.add(85, new ItemStack(NMItems.waterJellyBall, 1));
                pool.add(70, new ItemStack(NMItems.lavaJellyBall, 1));
                if (progress == NMFields.PREHARDMODE) {
                    pool.add(55, new ItemStack(Item.pickaxeDiamond, 1));
                    pool.add(55, new ItemStack(Item.swordDiamond, 1));
                } else if (progress == NMFields.HARDMODE) {
                    pool.add(6, new ItemStack(NMItems.infiniteSplashHealth, 1));
                    pool.add(55, new ItemStack(BTWItems.steelPickaxe, 1));
                    pool.add(55, new ItemStack(BTWItems.steelSword, 1));
                } else {
                    pool.add(6, new ItemStack(NMItems.infiniteSplashHealth, 1));
                    pool.add(6, new ItemStack(NMItems.quiverBroadhead, 1));
                    pool.add(55, new ItemStack(NMItems.bloodPickaxe, 1));
                    pool.add(55, new ItemStack(NMItems.bloodSword, 1));
                }
            }
        }

        return pool.roll(rand);
    }

    private static ItemStack createWeakBloodSword(Random rand) {
        int used = rand.nextInt(7);
        return new ItemStack(NMItems.weakBloodSword, 1, used);
    }
}
