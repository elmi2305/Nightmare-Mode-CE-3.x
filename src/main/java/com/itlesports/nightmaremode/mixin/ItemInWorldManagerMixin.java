package com.itlesports.nightmaremode.mixin;

import api.achievement.AchievementEventDispatcher;
import api.block.blocks.OreBlockStaged;
import api.item.items.PickaxeItem;
import btw.community.nightmaremode.NightmareMode;
import btw.item.items.ChiselItem;
import btw.item.BTWItems;
import btw.block.BTWBlocks;
import api.item.util.ItemUtils;
import com.itlesports.nightmaremode.skill.SkillHandler;
import com.itlesports.nightmaremode.world.SandboxRules;
import com.itlesports.nightmaremode.util.elements.LogSettings;
import com.itlesports.nightmaremode.util.NMUtils;
import com.itlesports.nightmaremode.util.MachineSpeedBonuses;
import com.itlesports.nightmaremode.util.NMBlockBreakingRules;
import com.itlesports.nightmaremode.util.StorageColor;
import com.itlesports.nightmaremode.achievements.NMAchievementEvents;
import com.itlesports.nightmaremode.block.NMBlocks;
import com.itlesports.nightmaremode.block.blocks.BlockOreNode;
import com.itlesports.nightmaremode.block.blocks.CrystalPocketBlock;
import com.itlesports.nightmaremode.block.blocks.LithiumOreBlock;
import com.itlesports.nightmaremode.item.items.ItemMechanicalWrench;
import com.itlesports.nightmaremode.item.NMItems;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static com.itlesports.nightmaremode.util.NMFields.POSTWITHER;

@Mixin(ItemInWorldManager.class)
public class ItemInWorldManagerMixin {
    @Shadow
    public World theWorld;

    @Shadow
    public EntityPlayerMP thisPlayerMP;

    @Inject(method = "onBlockClicked", at = @At("HEAD"))
    private void rememberClickedMachineSpeed(int x, int y, int z, int side, CallbackInfo ci) {
        MachineSpeedBonuses.interact(this.theWorld, x, y, z, this.thisPlayerMP);
    }

    @Inject(method = "activateBlockOrUseItem", at = @At("HEAD"))
    private void rememberMachineSkillSpeed(EntityPlayer player, World world, ItemStack stack,
                                           int x, int y, int z, int side,
                                           float clickX, float clickY, float clickZ,
                                           CallbackInfoReturnable<Boolean> cir) {
        MachineSpeedBonuses.interact(world, x, y, z, player);
        Block station = Block.blocksList[world.getBlockId(x, y, z)];
        if (station != null && this.nightmareMode$isStation(station)) {
            SandboxRules.recordAcquisition(player, new ItemStack(this.nightmareMode$stationItemId(station.blockID), 1, 0));
        }
    }

    @Redirect(method = {"onBlockClicked", "updateBlockRemoving", "uncheckedTryHarvestBlock"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/src/Block;getPlayerRelativeBlockHardness(Lnet/minecraft/src/EntityPlayer;Lnet/minecraft/src/World;III)F"))
    private float enforceBreakingRules(Block block, EntityPlayer player, World world, int x, int y, int z) {
        return NMBlockBreakingRules.getBreakingSpeed(block, player, world, x, y, z);
    }

    @Redirect(method = "removeBlock", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/src/World;setBlockToAir(III)Z"))
    private boolean countRemovedBlock(World world, int x, int y, int z) {
        int blockId = world.getBlockId(x, y, z);
        int metadata = world.getBlockMetadata(x, y, z);
        ItemStack held = this.thisPlayerMP.getCurrentEquippedItem();
        boolean matureCrop = !this.thisPlayerMP.capabilities.isCreativeMode && held != null
                && held.getItem() instanceof com.itlesports.nightmaremode.item.items.ItemScythe
                && SkillHandler.isMatureCrop(world, Block.blocksList[blockId], x, y, z, metadata);
        boolean removed = NMBlockBreakingRules.removeBlock(world, this.thisPlayerMP,
                Block.blocksList[blockId], x, y, z);
        if (removed && blockId > 0) SkillHandler.incrementBlocksMined(this.thisPlayerMP, blockId, metadata);
        if (removed && matureCrop) SkillHandler.incrementMatureCropsHarvested(this.thisPlayerMP);
        return removed;
    }

    @Inject(method = "activateBlockOrUseItem", at = @At("HEAD"), cancellable = true)
    private void inspectMechanicalPowerBeforeBlockGui(EntityPlayer player, World world, ItemStack stack,
                                                       int x, int y, int z, int side,
                                                       float clickX, float clickY, float clickZ,
                                                       CallbackInfoReturnable<Boolean> cir) {
        if (stack != null && stack.getItem() instanceof ItemMechanicalWrench
                && ItemMechanicalWrench.inspect(player, world, x, y, z)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "activateBlockOrUseItem", at = @At("HEAD"), cancellable = true)
    private void nightmareMode$limitSandboxUse(EntityPlayer player, World world, ItemStack stack,
                                               int x, int y, int z, int side,
                                               float clickX, float clickY, float clickZ,
                                               CallbackInfoReturnable<Boolean> cir) {
        if (!NightmareMode.lockDownCreative || !(player.capabilities.isCreativeMode || SandboxRules.isSandbox(world))) return;
        int blockId = world.getBlockId(x, y, z);
        Block block = blockId > 0 ? Block.blocksList[blockId] : null;
        if (block != null && nightmareMode$isStation(block)
                && !SandboxRules.mayUseStation(world, nightmareMode$stationItemId(blockId))) {
            cir.setReturnValue(false);
            return;
        }
        if (block instanceof com.itlesports.nightmaremode.block.blocks.CisternBlock && player.isSneaking()
                && (stack == null || stack.itemID != NMBlocks.cisternInterface.blockID)) {
            cir.setReturnValue(block.onBlockActivated(world, x, y, z, player, side, clickX, clickY, clickZ));
        }
    }

    @Unique private boolean nightmareMode$isStation(Block block) {
        if (block.blockID == Block.workbench.blockID || block.blockID == Block.furnaceIdle.blockID
                || block.blockID == Block.furnaceBurning.blockID || block.blockID == Block.brewingStand.blockID
                || block.blockID == Block.enchantmentTable.blockID) return true;
        if (block == BTWBlocks.workbench || block == BTWBlocks.workStump || block == BTWBlocks.cauldron
                || block == BTWBlocks.crucible || block == BTWBlocks.millstone
                || block == BTWBlocks.soulforge || block == BTWBlocks.dormandSoulforge
                || block == BTWBlocks.kiln || block == BTWBlocks.idleOven
                || block == BTWBlocks.burningOven || block == BTWBlocks.idleLooseOven
                || block == BTWBlocks.burningLooseOven || block == BTWBlocks.infernalEnchanter
                || block == NMBlocks.netherWorkbench || block == NMBlocks.obsidianMillstone
                || block instanceof com.itlesports.nightmaremode.block.blocks.CisternBlock || block == NMBlocks.alchemicalColumn || block == NMBlocks.disenchantmentTable) return true;
        String name = block.getClass().getSimpleName().toLowerCase(java.util.Locale.ROOT);
        return name.contains("workbench") || name.contains("craftingtable")
                || name.contains("cauldron") || name.contains("crucible")
                || name.contains("millstone") || name.contains("soulforge")
                || name.contains("oven") || name.contains("kiln")
                || name.contains("cistern") || name.contains("enchanter");
    }

    @Unique private int nightmareMode$stationItemId(int blockId) {
        if (blockId == NMBlocks.cistern.blockID) return Item.cauldron.itemID;
        if (blockId == BTWBlocks.soulforge.blockID) return BTWBlocks.dormandSoulforge.blockID;
        if (blockId == Block.brewingStand.blockID) return Item.brewingStand.itemID;
        if (blockId == Block.furnaceBurning.blockID) return Block.furnaceIdle.blockID;
        if (blockId == BTWBlocks.burningOven.blockID) return BTWBlocks.idleOven.blockID;
        if (blockId == BTWBlocks.burningLooseOven.blockID) return BTWBlocks.idleLooseOven.blockID;
        return blockId;
    }

    @Inject(method = "survivalTryHarvestBlock", at = @At("HEAD"), cancellable = true)
    private void minePersistentOreNode(int x, int y, int z, int fromSide, CallbackInfoReturnable<Boolean> cir) {
        if (!NMBlockBreakingRules.canAttemptBreak(this.thisPlayerMP,
                Block.blocksList[this.theWorld.getBlockId(x, y, z)], this.theWorld, x, y, z)) {
            cir.setReturnValue(false);
            return;
        }
        if (this.theWorld.getBlockId(x, y, z) == Block.whiteStone.blockID
                && this.theWorld.getBlockMetadata(x, y, z) == 1) {
            ItemStack tool = this.thisPlayerMP.getCurrentEquippedItem();
            if (tool == null || tool.getItem() != NMItems.enderPickaxe) {
                cir.setReturnValue(false);
                return;
            }
        }
        Block block = Block.blocksList[this.theWorld.getBlockId(x, y, z)];
        if (block instanceof LithiumOreBlock lithium) {
            ItemStack held = this.thisPlayerMP.getCurrentEquippedItem();
            int metadata = this.theWorld.getBlockMetadata(x, y, z);
            if (!lithium.mineDeposit(this.theWorld, this.thisPlayerMP, x, y, z, fromSide)) {
                cir.setReturnValue(false);
                return;
            }
            this.theWorld.playAuxSFXAtEntity(this.thisPlayerMP, 2001, x, y, z, block.blockID + (metadata << 12));
            held.onBlockDestroyed(this.theWorld, block.blockID, x, y, z, this.thisPlayerMP);
            if (held.stackSize <= 0) this.thisPlayerMP.destroyCurrentEquippedItem();
            cir.setReturnValue(true);
            return;
        }
        if (this.isSkillLockedOre(block, x, y, z)) {
            ItemStack held = this.thisPlayerMP.getCurrentEquippedItem();
            block.convertBlock(held, this.theWorld, x, y, z, fromSide);
            if (held != null) {
                held.onBlockDestroyed(this.theWorld, block.blockID, x, y, z, this.thisPlayerMP);
                if (held.stackSize <= 0) {
                    this.thisPlayerMP.destroyCurrentEquippedItem();
                }
            }
            cir.setReturnValue(true);
            return;
        }
        if (!(block instanceof BlockOreNode oreNode)) {
            if (!(block instanceof CrystalPocketBlock crystalPocket)) {
                return;
            }

            ItemStack held = this.thisPlayerMP.getCurrentEquippedItem();
            int metadata = this.theWorld.getBlockMetadata(x, y, z);
            if (!crystalPocket.isValidMiningTool(held, this.theWorld, x, y, z)
                    || !crystalPocket.minePocket(this.theWorld, this.thisPlayerMP, x, y, z, fromSide)) {
                cir.setReturnValue(false);
                return;
            }

            this.theWorld.playAuxSFXAtEntity(this.thisPlayerMP, 2001, x, y, z,
                    block.blockID + (metadata << 12));
            held.onBlockDestroyed(this.theWorld, block.blockID, x, y, z, this.thisPlayerMP);
            if (held.stackSize <= 0) {
                this.thisPlayerMP.destroyCurrentEquippedItem();
            }
            cir.setReturnValue(true);
            return;
        }

        ItemStack held = this.thisPlayerMP.getCurrentEquippedItem();
        if (!oreNode.isValidMiningTool(held, this.theWorld, x, y, z)) {
            cir.setReturnValue(false);
            return;
        }

        this.theWorld.playAuxSFXAtEntity(this.thisPlayerMP, 2001, x, y, z,
                block.blockID + (this.theWorld.getBlockMetadata(x, y, z) << 12));
        oreNode.mineNode(this.theWorld, this.thisPlayerMP, x, y, z);
        held.onBlockDestroyed(this.theWorld, block.blockID, x, y, z, this.thisPlayerMP);
        if (held.stackSize <= 0) {
            this.thisPlayerMP.destroyCurrentEquippedItem();
        }
        cir.setReturnValue(true);
    }

    @Unique
    private boolean isSkillLockedOre(Block block, int x, int y, int z) {
        if (!(block instanceof OreBlockStaged ore)) {
            return false;
        }

        if (com.itlesports.nightmaremode.util.NMBlockBreakingRules.requiresBlackstoneAuthority(block) && ore.getStrata(this.theWorld, x, y, z) == 2
                && !SkillHandler.getPlayerData(this.thisPlayerMP).canMineStrataThreeOre) {
            return true;
        }

        return block.blockID == Block.oreDiamond.blockID
                && !SkillHandler.canHarvestDiamondOre(this.thisPlayerMP);
    }

    @Inject(method = "survivalTryHarvestBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/World;playAuxSFXAtEntity(Lnet/minecraft/src/EntityPlayer;IIIII)V"))
    private void sendNightmareAchievementData(int i, int j, int k, int iFromSide, CallbackInfoReturnable<Boolean> cir) {
        int id = this.theWorld.getBlockId(i, j, k);
        if(this.shouldActivate(id, i, j, k)){
            AchievementEventDispatcher.triggerEvent(NMAchievementEvents.LustEvent.class, this.thisPlayerMP);
        }
        if(NightmareMode.getInstance().isGriefLogging()){
            LogSettings ls = NightmareMode.getInstance().getLogSettings();

            TileEntity te = this.theWorld.getBlockTileEntity(i,j,k);
            if(te == null) return;

            String text = this.thisPlayerMP.username + " broke [" + Block.blocksList[id].getLocalizedName() + "] at " + i + " " + j + " " + k;

            if(ls.logAllTileEntities){
                NightmareMode.appendLogLine(text);
                return;
            }
            if(ls.logContainers && Block.blocksList[id] instanceof BlockContainer){
                NightmareMode.appendLogLine(text);
                return;
            }
            if(ls.logChests && te instanceof TileEntityChest){
                NightmareMode.appendLogLine(text);
                return;
            }
        }
    }

    @Unique
    private boolean shouldActivate(int id, int i, int j, int k) {
        ItemStack held = this.thisPlayerMP.getHeldItem();
        boolean isDiamond = id == Block.oreDiamond.blockID;
        boolean isSteel   = id == NMBlocks.steelOre.blockID;

        if (!isDiamond && !isSteel) {
            return false;
        }

        if (isSteel && NMUtils.getWorldProgress() < POSTWITHER) {
            return true;
        }

        Item item = held != null ? held.getItem() : null;
        if (item instanceof PickaxeItem p) {
            float strength = p.getStrVsBlock(held, this.theWorld, Block.oreDiamond, i, j, k);
            return strength < 3.9f;
        }

        return !(item instanceof ChiselItem);
    }

    @Redirect(method = "survivalTryHarvestBlock", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/src/Block;convertBlock(Lnet/minecraft/src/ItemStack;Lnet/minecraft/src/World;IIII)Z"))
    private boolean applySkillConversionRewards(Block block, ItemStack stack, World world, int x, int y, int z, int side) {
        int metadata = world.getBlockMetadata(x, y, z);
        boolean converted = block.convertBlock(stack, world, x, y, z, side);
        if (converted) {
            com.itlesports.nightmaremode.skill.SkillMiningRewards.award(
                    this.thisPlayerMP, block, stack, world, x, y, z, side);
            if (block == Block.oreIron || block == Block.oreCoal) {
                SkillHandler.incrementBlocksMined(this.thisPlayerMP, block.blockID, 0);
            } else if ((block == Block.oreDiamond || block == Block.stone)
                    && world.getBlockId(x, y, z) != block.blockID) {
                // count ore and stone once when converted to rough stone, not when merely cracked.
                SkillHandler.incrementBlocksMined(this.thisPlayerMP, block.blockID, metadata);
            }
        }
        if (converted && block.blockID == Block.grass.blockID && !world.isRemote
                && world.rand.nextFloat() < SkillHandler.getPlayerData(this.thisPlayerMP).hempSeedChanceBonus) {
            ItemUtils.ejectStackFromBlockTowardsFacing(world, x, y, z, new ItemStack(BTWItems.hempSeeds), side);
        }
        return converted;
    }

    @Redirect(method = "survivalTryHarvestBlock", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/src/Block;harvestBlock(Lnet/minecraft/src/World;Lnet/minecraft/src/EntityPlayer;IIII)V"))
    private void applySkillHarvestRewards(Block block, World world, EntityPlayer player,
                                          int x, int y, int z, int metadata) {
        if (!NMBlockBreakingRules.canHarvestPlant(player, block)) return;
        block.harvestBlock(world, player, x, y, z, metadata);
        // Silk Touch must not produce repeatable bonus dust from the same placed ore.
        if (!EnchantmentHelper.getSilkTouchModifier(player)) {
            com.itlesports.nightmaremode.skill.SkillMiningRewards.award(
                    player, block, player.getCurrentEquippedItem(), world, x, y, z, 1);
        }
    }

    @Inject(method = "survivalTryHarvestBlock", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/src/ItemInWorldManager;removeBlock(III)Z"))
    private void captureStorageColorBeforeRemovingBlock(int x, int y, int z, int fromSide,
                                                        CallbackInfoReturnable<Boolean> cir) {
        StorageColor.captureStorageColorBeforeHarvest(this.theWorld, x, y, z);
    }

    @Inject(method = "survivalTryHarvestBlock", at = @At("TAIL"))
    private void clearCapturedStorageColorAfterHarvest(int x, int y, int z, int fromSide,
                                                       CallbackInfoReturnable<Boolean> cir) {
        StorageColor.clearCapturedStorageColor();
    }

    @Inject(method = "tryHarvestBlock(IIII)Z", at = @At("HEAD"))
    private void rememberOreMiner(int x, int y, int z, int side, CallbackInfoReturnable<Boolean> cir) {
        com.itlesports.nightmaremode.util.OreMiningContext.begin(this.thisPlayerMP, this.theWorld, x, y, z);
    }

    @Inject(method = "tryHarvestBlock(IIII)Z", at = @At("RETURN"))
    private void clearOreMiner(int x, int y, int z, int side, CallbackInfoReturnable<Boolean> cir) {
        com.itlesports.nightmaremode.util.OreMiningContext.clear();
    }

}
