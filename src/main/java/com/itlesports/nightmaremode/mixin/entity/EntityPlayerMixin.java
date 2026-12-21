package com.itlesports.nightmaremode.mixin.entity;

import api.AddonHandler;
import api.achievement.AchievementEventDispatcher;
import api.item.items.ToolItem;
import api.util.status.StatusEffect;
import api.world.data.DataEntry;
import api.world.BeaconStatus;
import btw.block.BTWBlocks;
import btw.community.nightmaremode.NightmareMode;
import btw.entity.mob.BTWSquidEntity;
import btw.item.BTWItems;
import btw.util.status.BTWPlayerStatuses;
import com.itlesports.nightmaremode.NightmareModeAddon;
import com.itlesports.nightmaremode.agriculture.ChunkPollutionManager;
import com.itlesports.nightmaremode.block.NMBlocks;
import com.itlesports.nightmaremode.crafting.manager.MiscRecipeManager;
import com.itlesports.nightmaremode.crafting.recipe.types.MiscRecipe;
import com.itlesports.nightmaremode.entity.underworld.IFlowerMob;
import com.itlesports.nightmaremode.network.PollutionVisualNet;
import com.itlesports.nightmaremode.util.*;
import com.itlesports.nightmaremode.achievements.NMAchievementEvents;
import com.itlesports.nightmaremode.achievements.NMAchievements;
import com.itlesports.nightmaremode.entity.EntityBloodWither;
import com.itlesports.nightmaremode.entity.outer.*;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.item.items.ItemCarbonIronArmor;
import com.itlesports.nightmaremode.util.DivingTankAttachment;
import com.itlesports.nightmaremode.util.DivingMaskAttachment;
import com.itlesports.nightmaremode.item.items.ItemOxygenGear;
import com.itlesports.nightmaremode.mixin.interfaces.EntityAnimalInvoker;
import com.itlesports.nightmaremode.skill.SkillHandler;
import com.itlesports.nightmaremode.util.interfaces.CarcassAnimal;
import com.itlesports.nightmaremode.skill.SkillTreeData;
import com.itlesports.nightmaremode.util.elements.NMDamageSource;
import com.itlesports.nightmaremode.util.elements.NMDifficultyParam;
import com.itlesports.nightmaremode.util.interfaces.EntityPlayerExt;
import com.itlesports.nightmaremode.util.interfaces.FoodStatsExt;
import com.itlesports.nightmaremode.mixin.interfaces.EntityFireworkRocketAccessor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.util.*;
import com.itlesports.nightmaremode.worldgen.OverworldTierHelper;

import static btw.community.nightmaremode.NightmareMode.*;
import static com.itlesports.nightmaremode.util.NMFields.*;

@Mixin(EntityPlayer.class)
public abstract class EntityPlayerMixin extends EntityLivingBase implements EntityPlayerExt {


    @Shadow public abstract ItemStack getHeldItem();
    @Shadow public InventoryPlayer inventory;
    @Shadow protected abstract boolean isPlayer();
    @Shadow public PlayerCapabilities capabilities;
    @Shadow public FoodStats foodStats;
    @Shadow public abstract void playSound(String par1Str, float par2, float par3);
    @Shadow public int experienceLevel;
    @Shadow public int experienceTotal;
    @Shadow public float experience;
    @Shadow protected abstract int decreaseAirSupply(int iAirSupply);
    @Shadow public abstract boolean isPlayerSleeping();
    @Shadow public abstract void wakeUpPlayer(boolean par1, boolean par2, boolean par3);
    @Shadow public abstract boolean isPlayerFullyAsleep();
    @Shadow public abstract <T> void setData(DataEntry.PlayerDataEntry<T> var1, T var2);


    @Shadow public abstract <T> T getData(DataEntry.PlayerDataEntry<T> var1);
    @Shadow protected abstract void detonateCarriedBlastingOil();
    @Shadow public abstract void addStat(StatBase par1StatBase, int par2);
    @Shadow protected abstract boolean isCarryingBlastingOil();
    @Shadow public abstract ItemStack getCurrentArmor(int par1);

    @Shadow public abstract int getGloomLevel();

    @Shadow
    public abstract EntityItem dropPlayerItemWithRandomChoice(ItemStack par1ItemStack, boolean par2);

    @Unique private int ticksInWater;
    @Unique private boolean finishedProgressiveCraft;

    @Inject(method = "onItemUseFinish", at = @At("HEAD"), cancellable = true)
    private void awaitServerProgressiveOutput(CallbackInfo ci) {
        EntityPlayer player = (EntityPlayer)(Object)this;
        ItemStack input = player.getItemInUse();
        if (this.worldObj.isRemote && input != null
                && input.getItem() instanceof api.item.items.ProgressiveCraftingItem) {
            player.clearItemInUse();
            ci.cancel();
        }
    }

    @Redirect(method = "onItemUseFinish", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/src/ItemStack;onFoodEaten(Lnet/minecraft/src/World;Lnet/minecraft/src/EntityPlayer;)Lnet/minecraft/src/ItemStack;"))
    private ItemStack finishItemUse(ItemStack input, World world, EntityPlayer player) {
        Item used = input.getItem();
        ItemStack output = input.onFoodEaten(world, player);
        if (!world.isRemote) JourneyThirst.afterMeal(player, used);
        this.finishedProgressiveCraft = !world.isRemote && used instanceof api.item.items.ProgressiveCraftingItem;
        return this.finishedProgressiveCraft ? ProgressiveCraftingInventory.finish(player, input, output) : output;
    }

    @Inject(method = "onItemUseFinish", at = @At("TAIL"))
    private void syncProgressiveCraft(CallbackInfo ci) {
        if (!this.finishedProgressiveCraft) return;
        this.finishedProgressiveCraft = false;
        EntityPlayer player = (EntityPlayer)(Object)this;
        if (player instanceof EntityPlayerMP serverPlayer) serverPlayer.sendContainerToPlayer(player.inventoryContainer);
    }
    @Unique private int ticksSleeping;
    @Unique private int noArmorTicks;
    @Unique private int blinkLength = 0;
    @Unique private float fear = 0f;
    @Unique private int heartCrackLength = 0;
    @Unique private int drowningUnconsciousTicks = -1;
    @Unique private int outerSolarExposure;
    @Unique private int carbonArmorWetTicks;
    @Unique private float lastMeleeDamage;
    @Unique private static final int DROWNING_UNCONSCIOUS_BLINK_LENGTH = 80;
    @Unique private static final int DROWNING_UNCONSCIOUS_DEATH_DELAY = 28;

    @Inject(method = "onUpdate", at = @At("TAIL"))
    private void nightmareMode$applySkillMovementSpeed(CallbackInfo ci) {
        AttributeInstance speed = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
        if (speed == null) return;
        float bonus = this.nightmareMode$getSkillData().movementSpeedBonus;
        AttributeModifier previous = speed.getModifier(SKILL_MOVEMENT_SPEED_ID);
        if (previous != null && previous.getAmount() == bonus) return;
        if (previous != null) speed.removeModifier(previous);
        if (bonus > 0.0F) {
            speed.applyModifier(new AttributeModifier(SKILL_MOVEMENT_SPEED_ID,
                    "skill movement speed", bonus, 2).setSaved(false));
        }
    }
    ;

    public void nightmareMode$setBlinkLength(int target) {
        if(!this.worldObj.isRemote){
            sendBlinkDurationToClient((EntityPlayerMP) (Object) this, target);
        }
        this.blinkLength = target;
    }

    @Override
    public void nightmareMode$setFear(float targetFear) {
        if(!this.worldObj.isRemote){
            sendTargetFearToClient((EntityPlayerMP) (Object) this, targetFear);
        }
        this.fear = targetFear;
    }

    @Override
    public void nightmareMode$setFoodMax(int targetFood) {
        if(!this.worldObj.isRemote){
            sendFoodToClient((EntityPlayerMP) (Object) this, targetFood);
        }
        ((FoodStatsExt)this.foodStats).nightmareMode$setMaxFoodLevel(targetFood);
    }

    @Override
    public float nightmareMode$getFear() {
        return this.fear;
    }

    public int nightmareMode$getBlinkLength() {
        return this.blinkLength;
    }

    @Override
    public float nightmareMode$getSkillBlockBreakSpeedBonus() {
        return this.nightmareMode$getSkillData().blockBreakSpeedBonus;
    }

    @Override
    public float nightmareMode$getSkillMobLootChanceBonus() {
        return this.nightmareMode$getSkillData().mobLootChanceBonus
                + SkillHandler.getWorldData(this.worldObj).globalMobLootChanceBonus;
    }

    @Override
    public boolean nightmareMode$canSkillHarvestDiamondOre() {
        return this.nightmareMode$getSkillData().canHarvestDiamondOre;
    }

    @Override
    public boolean nightmareMode$canSkillCureVillagers() {
        return this.nightmareMode$getSkillData().canCureVillagers;
    }

    @Override
    public float nightmareMode$getSkillFoodSpoilageRateMultiplier() {
        return this.nightmareMode$getSkillData().foodSpoilageRateMultiplier
                * SkillHandler.getWorldData(this.worldObj).globalFoodSpoilageRateMultiplier;
    }

    @Override
    public boolean nightmareMode$doesGrassBreakInstantly() {
        return this.nightmareMode$getSkillData().grassBreaksInstantly;
    }

    @Unique
    private SkillTreeData nightmareMode$getSkillData() {
        return this.getData(SKILL_TREE);
    }

    @Inject(method = "addExperience", at = @At("HEAD"), cancellable = true)
    private void gateExperienceGain(int amount, CallbackInfo ci) {
        if (amount > 0 && (!this.nightmareMode$getSkillData().canGainExperience
                || this.experienceLevel >= 30 && !this.nightmareMode$getSkillData().canExceedXpLevelThirty)) {
            ci.cancel();
        }
    }

    @ModifyVariable(method = "addExperience", at = @At("HEAD"), argsOnly = true)
    private int applySkillExperienceBonus(int amount) {
        if (amount <= 0) return amount;
        float verdantBonus = 0.0375F * ArmorSetHelper.getVerdantPieceCount(this);
        return Math.round(amount * (1.0F + this.nightmareMode$getSkillData().xpGainBonus
                + SkillHandler.getWorldData(this.worldObj).globalXpGainBonus + verdantBonus));
    }

    @Inject(method = "addExperience", at = @At("TAIL"))
    private void capExperienceAtThirty(int amount, CallbackInfo ci) {
        if (amount > 0 && !this.nightmareMode$getSkillData().canExceedXpLevelThirty && this.experienceLevel >= 30) {
            this.experienceLevel = 30;
            this.experience = 0.0F;
        }
    }

    @Inject(method = "addExperienceLevel", at = @At("HEAD"), cancellable = true)
    private void gatePositiveExperienceLevels(int amount, CallbackInfo ci) {
        SkillTreeData data = this.nightmareMode$getSkillData();
        if (amount > 0 && (!data.canGainExperience || this.experienceLevel >= 30 && !data.canExceedXpLevelThirty)) {
            ci.cancel();
        }
    }

    @Inject(method = "addExperienceLevel", at = @At("TAIL"))
    private void nightmareMode$dropItemsInLockedSlotsAfterExperienceChange(int amount, CallbackInfo ci) {
        if (amount < 0 && (Object)this instanceof EntityPlayerMP player
                && NMInventoryLocks.dropLockedItemsAfterXpLoss(player)) {
            player.sendContainerToPlayer(player.inventoryContainer);
        }
    }

    @ModifyVariable(method = "attackTargetEntityWithCurrentItem", at = @At(value = "STORE", ordinal = 0), ordinal = 0, require = 1, allow = 1)
    private float applySkillMeleeDamage(float damage) {
        float setMultiplier = ArmorSetHelper.isWearingCompleteDeadzoneSet(this)
                || ArmorSetHelper.isWearingCompleteDarkSet(this) ? 1.25F : 1.0F;
        return damage * (1.0F + this.nightmareMode$getSkillData().meleeDamageBonus) * setMultiplier;
    }

    @Inject(method = "attackTargetEntityWithCurrentItem", at = @At("TAIL"))
    private void dischargeSignalArmor(Entity target, CallbackInfo ci) {
        if (this.worldObj.isRemote || !(target instanceof EntityLivingBase)
                || !ArmorSetHelper.isWearingCompleteSignalSet(this)) return;
        int spent = ArmorSetHelper.drainSignalCharge(this, 320);
        if (spent > 0) target.attackEntityFrom(DamageSource.magic, spent / 80.0F);
    }

    public EntityPlayerMixin(World par1World) {
        super(par1World);
    }

    @Inject(method = "fall", at = @At("HEAD"))
    private void crushBlocksBelow(float fallDistance, CallbackInfo ci){
        if (this.worldObj.isRemote || fallDistance <= 0.9F) {
            return;
        }

        int yBelow = MathHelper.floor_double(this.boundingBox.minY + 0.01D);
        int minX = MathHelper.floor_double(this.posX - 0.5D);
        int maxX = MathHelper.floor_double(this.posX + 0.5D);
        int minZ = MathHelper.floor_double(this.posZ - 0.5D);
        int maxZ = MathHelper.floor_double(this.posZ + 0.5D);

        for (int x = minX; x <= maxX; ++x) {
            for (int z = minZ; z <= maxZ; ++z) {
                int blockID = this.worldObj.getBlockId(x, yBelow, z);
                Block inputBlock = blockID <= 0 ? null : Block.blocksList[blockID];
                MiscRecipe recipe = MiscRecipeManager.instance.getBlockRecipe(
                        inputBlock, this.worldObj.getBlockMetadata(x, yBelow, z));
                if (recipe == null || this.rand.nextInt(8) != 0) {
                    continue;
                }

                this.worldObj.playSound(x + 0.5D, yBelow + 0.5D, z + 0.5D, "random.break", 0.5F, 0.9F);
                this.worldObj.setBlockAndMetadataWithNotify(
                        x, yBelow, z, recipe.getOutputBlock().blockID, recipe.getOutputMetadata());
                return;
            }
        }
    }

    @Inject(method = "interactWith", at = @At("HEAD"))
    private void manageCreativeInteractionRegardingMobEquipment(Entity entityInteractedWith, CallbackInfoReturnable<Boolean> cir)
    {
        if(entityInteractedWith instanceof EntityLivingBase living && this.capabilities.isCreativeMode && !this.worldObj.isRemote){
            if (living instanceof EntityLiving) {
                for(int i = 0; i < 4; i++){
                    ((EntityLiving) living).setEquipmentDropChance(i,1.0f);
                }
            }
            if(this.isSneaking()){
                if(living.getHeldItem() != null){
                    living.entityDropItem(living.getHeldItem(), 1);
                    living.setCurrentItemOrArmor(0, null);

                    if(living instanceof EntitySkeleton skeleton){
                        skeleton.setCombatTask();
                    }

                    return;
                }

                for(int i = 1; i <= 4; i++){
                    ItemStack stack = living.getCurrentItemOrArmor(i);

                    if(stack != null){
                        living.entityDropItem(stack, 1);
                        living.setCurrentItemOrArmor(i, null);
                    }
                }

                return;
            }

            ItemStack held = this.getHeldItem();

            if(held == null){
                return;
            }

            if(held.getItem() instanceof ItemArmor armor){
                int slot = 4 - armor.armorType;

                ItemStack existing = living.getCurrentItemOrArmor(slot);

                if(existing != null){
                    living.entityDropItem(existing, 1);
                }

                living.setCurrentItemOrArmor(slot, held.copy());
                return;
            }

            if(held.getItem() instanceof ToolItem || held.getItem() instanceof ItemSword){
                ItemStack existing = living.getHeldItem();

                if(existing != null && existing.isItemEnchanted()){
                    living.entityDropItem(existing, 1);
                }

                living.setCurrentItemOrArmor(0, held.copy());

                if(living instanceof EntitySkeleton skeleton){
                    skeleton.setCombatTask();
                }

                return;
            }
        }
    }
    @Override
    public boolean attackEntityFrom(DamageSource src, float amount) {
        if (this.isEntityInvulnerable()) {
            return false;
        }
        if (this.capabilities.disableDamage && !src.canHarmInCreative()) {
            return false;
        }
        boolean fireDamage = src == DamageSource.inFire || src == DamageSource.onFire || src == DamageSource.lava;
        if (fireDamage && ArmorSetHelper.isWearingCompleteDeadzoneSet(this)) {
            this.extinguish();
            return false;
        }
        if (fireDamage && ArmorSetHelper.isWearingCompleteDarkSet(this)) {
            this.extinguish();
            return false;
        }
        if (fireDamage && !this.worldObj.isRemote && ArmorSetHelper.isWearingCompleteCoresteelSet(this)) {
            float heatPerDamage = src == DamageSource.lava ? 30.0F : 20.0F;
            int remainingCapacity = ArmorSetHelper.getCoresteelRemainingHeatCapacity(this);
            int absorbedHeat = Math.min(remainingCapacity, MathHelper.ceiling_float_int(amount * heatPerDamage));
            if (absorbedHeat > 0 && ArmorSetHelper.addCoresteelHeat(this, absorbedHeat)) {
                amount = Math.max(0.0F, amount - absorbedHeat / heatPerDamage);
                if (amount <= 0.0F) return false;
            }
        }
        if (src == DamageSource.inFire || src == DamageSource.onFire) {
            amount *= 1.0F - ArmorSetHelper.getFireTimeReduction(this);
        }
        if (fireDamage) {
            amount *= Math.max(0.0F, 1.0F - this.nightmareMode$getSkillData().heatDamageReduction);
        }
        this.entityAge = 0;
        if (this.getHealth() <= 0.0f) {
            return false;
        }
        EntityPlayer self = (EntityPlayer)(Object)this;

        AchievementEventDispatcher.triggerEvent(NMAchievementEvents.DamageSourceEvent.class, self, src);
        AchievementEventDispatcher.triggerEvent(NMAchievementEvents.DamageSourcePlayerEvent.class, self, new NMAchievementEvents.DamageSourcePlayerEvent.DamageSourceData(self, src));

        if (this.manageDrowningUnconsciousDamage(src, amount)) {
            return false;
        }

        if (this.isPlayerSleeping() && !this.worldObj.isRemote) {
            this.wakeUpPlayer(true, true, false);
        }
        if (src.isDifficultyScaled()) {
            if (this.worldObj.difficultySetting == 0) {
                amount = 0.0f;
            }
            if (this.worldObj.difficultySetting == 1) {
                amount = amount / 2.0f + 1.0f;
            }
            if (this.worldObj.difficultySetting == 3) {
                amount = amount * 3.0f / 2.0f;
            }
        }
        if (amount == 0.0f && !(src.getSourceOfDamage() instanceof EntityThrowable)) {
            return false;
        }
        Entity var3 = src.getEntity();
        if (var3 instanceof EntityArrow && ((EntityArrow)var3).shootingEntity != null) {
            var3 = ((EntityArrow)var3).shootingEntity;
        }
        this.addStat(StatList.damageTakenStat, Math.round(amount * 10.0f));
        if (!this.isDead && this.isCarryingBlastingOil()) {
            this.detonateCarriedBlastingOil();
            return false;
        }
        return super.attackEntityFrom(src, amount);
    }

    @Unique
    private boolean manageDrowningUnconsciousDamage(DamageSource src, float amount) {
        if (src != DamageSource.drown || amount <= 0.0F || this.capabilities.disableDamage) {
            return false;
        }

        if (!this.worldObj.isRemote && this.drowningUnconsciousTicks < 0) {
            this.drowningUnconsciousTicks = 0;
            this.nightmareMode$setBlinkLength(DROWNING_UNCONSCIOUS_BLINK_LENGTH);
            this.setAir(0);
        }

        return this.drowningUnconsciousTicks >= 0;
    }

    @Inject(method = "onUpdate", at = @At("TAIL"))
    private void manageDrowningUnconsciousDeath(CallbackInfo ci) {
        if (this.drowningUnconsciousTicks < 0 || this.worldObj.isRemote) {
            return;
        }

        if (!this.isEntityAlive() || this.capabilities.disableDamage) {
            this.drowningUnconsciousTicks = -1;
            return;
        }

        this.setAir(0);
        if (++this.drowningUnconsciousTicks >= DROWNING_UNCONSCIOUS_DEATH_DELAY) {
            this.drowningUnconsciousTicks = -1;
            if (!this.isInsideOfMaterial(Material.water)
                    && !this.shouldLoseOxygenInDeepCave()
                    && !this.shouldLoseOxygenAtAltitude()) {
                this.setAir(300);
                this.nightmareMode$setBlinkLength(0);
                return;
            }
            this.setHealth(0.0F);
            this.onDeath(DamageSource.drown);
        }
    }

    @Inject(method = "applyEntityAttributes", at = @At("TAIL"))
    private void noHitAttributes(CallbackInfo ci){
        if (noHit) {
            this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setAttribute(1);
            this.setHealth(1f);
        } else if(nite){
            this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setAttribute(this.getHealthForExperience());
            this.setHealth(this.getHealthForExperience());
        }
    }

    @Unique private byte getHealthForExperience(){
        return (byte) Math.min(MathHelper.floor_double((double) this.experienceLevel / 3) * 2 + 6, 20);
    }

    @Inject(method = "doesStatusPreventSprinting", at = @At("HEAD"),cancellable = true)
    private void allowSprintingOnLowHealth(CallbackInfoReturnable<Boolean> cir){
        EntityPlayer player = (EntityPlayer) (Object) this;
        if (player.worldObj != null && !player.capabilities.disableDamage && !player.capabilities.isCreativeMode
                && com.itlesports.nightmaremode.util.JourneyThirst.level(player) <= 0) {
            cir.setReturnValue(true);
            return;
        }
        if(noHit || nite){
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "isImmuneToHeadCrabDamage", at = @At("HEAD"),cancellable = true)
    private void notImmuneToSquidsEclipse(CallbackInfoReturnable<Boolean> cir){
        if(this.riddenByEntity instanceof BTWSquidEntity && NMUtils.getIsMobEclipsed((BTWSquidEntity) this.riddenByEntity)){
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "jump", at = @At("TAIL"))
    private void aprilFoolsJumpHeight(CallbackInfo ci){
        if(isAprilFools){
            if (this.rand.nextInt(6) == 0) {
                this.motionY += this.rand.nextFloat() * 0.2f * (this.rand.nextBoolean() ? 1 : -1);
            }
        }
    }

    @Inject(method = "onUpdate", at = @At("TAIL"))
    private void trackVisitedBiomes(CallbackInfo ci) {
        if (this.ticksExisted % 20 == 0) {
            SkillHandler.recordCurrentBiome((EntityPlayer)(Object)this);
        }
    }

    @Inject(method = "attackTargetEntityWithCurrentItem", at = @At("HEAD"))
    private void manageLifeSteal(Entity entity, CallbackInfo ci){
        if(entity instanceof EntityLiving &&
                NMUtils.isHoldingBloodSword(this) &&
                entity.hurtResistantTime == 0 &&
                !this.isPotionActive(Potion.weakness) &&
                !(entity instanceof EntityWither)){
            int chance = 12 - NMUtils.getBloodArmorWornCount(this) * 2;
            // 12, 10, 8, 6, 4

            if(rand.nextInt(chance) == 0){
                this.heal(rand.nextInt(chance + 2) == 0 ? 2 : 1);
            }

            if(rand.nextInt((int) (chance / 1.5)) == 0 && this.foodStats.getFoodLevel() < 57){
                this.foodStats.setFoodLevel(this.foodStats.getFoodLevel() + 3);
            }


            if(NMUtils.isWearingFullBloodArmor(this)){
                if((this.rand.nextInt(3) == 0) && this.fallDistance > 0.0F){
                    this.heal(1f);
                }
            }
        }
    }
    @ModifyArg(method = "attackTargetEntityWithCurrentItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/Entity;attackEntityFrom(Lnet/minecraft/src/DamageSource;F)Z"),index = 1)
    private float unkillableMobs(float par2){
        this.lastMeleeDamage = par2;
        if(unkillableMobs){
            this.lastMeleeDamage = 0.0F;
            return 0f;
        }
        return par2;
    }

    @Redirect(method = "attackTargetEntityWithCurrentItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/Entity;addVelocity(DDD)V"))
    private void scalePlayerAttackKnockback(Entity target, double x, double y, double z) {
        if (MeleeKnockback.isPreventedBy((EntityPlayer)(Object)this)) {
            return;
        }
        float scale = MeleeKnockback.getScale(this.lastMeleeDamage);
        target.addVelocity(x * scale, y * scale, z * scale);
    }

    @Inject(method = "attackTargetEntityWithCurrentItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/EntityPlayer;triggerAchievement(Lnet/minecraft/src/StatBase;)V"),locals = LocalCapture.CAPTURE_FAILHARD)
    private void manageAchievementsOnPlayerHit(Entity entityHit, CallbackInfo ci, float dmg){
        EntityPlayer player = (EntityPlayer)(Object)this;
        AchievementEventDispatcher.triggerEvent(NMAchievementEvents.PlayerAttackEvent.class, player, new NMAchievementEvents.PlayerAttackEvent.PlayerAttackEventData(player, entityHit, dmg));
    }
    @Inject(method = "onKillEntity", at = @At("TAIL"))
    private void setBloodWitherDataEntry(EntityLivingBase elb, CallbackInfo ci){
        if (!(elb instanceof CarcassAnimal carcass) || !carcass.nm$isCarcass()) {
            SkillHandler.incrementMobKill((EntityPlayer)(Object)this, elb);
        }
        if(elb instanceof EntityBloodWither){
            this.setData(DEFEATED_BLOODWITHER, true);
        }
    }


    @Override
    public int getMaxInPortalTime() {
        if(this.capabilities.isCreativeMode){return 0;}
        if(NMUtils.getWorldProgress() > HARDMODE) {return 25;}
        if(NMUtils.getWorldProgress() > PREHARDMODE) {return 40;}
        return 60;
    }

    @Inject(method = "dropPlayerItemWithRandomChoice", at = @At("TAIL"),locals = LocalCapture.CAPTURE_FAILHARD)
    private void manageDroppingItemsDuringBloodWither(ItemStack par1ItemStack, boolean par2, CallbackInfoReturnable<EntityItem> cir, EntityItem var3, float var4, float var5){
        if(EntityBloodWither.isBossActive()){
            var3.setFire(100);
            var3.dealFireDamage(3);
        }
    }
    @ModifyConstant(method = "addExhaustionForJump", constant = @Constant(floatValue = 0.2f))
    private float reduceExhaustion(float constant) {
        double mult = NMUtils.getFirstSevenDaysMultiplier(worldObj);
        return (float) (constant * mult);
    }
    @ModifyConstant(method = "addMovementStat", constant = @Constant(floatValue = 0.1F))
    private float conserveGroundSprintEnergy(float cost) {
        return com.itlesports.nightmaremode.item.JourneyAlloys.GRAPHITE.wornBy(this) ? cost * 0.5F : cost;
    }

    @ModifyConstant(method = "addMovementStat", constant = @Constant(floatValue = 0.025f))
    private float scaleSwimmingExhaustion(float constant) {
        return (float)(constant * 0.5F * NMUtils.getFirstSevenDaysMultiplier(worldObj));
    }

    @ModifyConstant(method = "addMovementStat", constant = @Constant(floatValue = 0.015f))
    private float scaleWaterTravelExhaustion(float constant) {
        return (float)(constant * 0.5F * NMUtils.getFirstSevenDaysMultiplier(worldObj));
    }
    @ModifyConstant(method = "addExhaustionForJump", constant = @Constant(floatValue = 1.0f))
    private float reduceExhaustion1(float constant){
        double mult = NMUtils.getFirstSevenDaysMultiplier(worldObj);
        return (float) (constant * mult);
    }
    @ModifyConstant(method = "attackTargetEntityWithCurrentItem", constant = @Constant(floatValue = 0.3f))
    private float reduceExhaustion2(float constant){
        double mult = NMUtils.getFirstSevenDaysMultiplier(worldObj);
        return (float) (constant * mult);
    }

    @Inject(method = "clonePlayer", at = @At("TAIL"))
    private void retainPreHardmodeIfhyDeathInventory(EntityPlayer oldPlayer, boolean playerLeavingTheEnd, CallbackInfo ci) {
        if (!playerLeavingTheEnd && (NMUtils.getWorldProgress() == PREHARDMODE || com.itlesports.nightmaremode.world.BalanceProfile.isCombatEasy())) {
            this.inventory.copyInventory(oldPlayer.inventory);
        }
        if (!playerLeavingTheEnd && oldPlayer.dimension == -1) {
            for (int slot = 0; slot < this.inventory.armorInventory.length; ++slot) {
                ItemStack armor = oldPlayer.inventory.armorInventory[slot];
                this.inventory.armorInventory[slot] = armor == null ? null : armor.copy();
            }
        }
    }

    @Inject(method = "onItemUseFinish", at = @At("HEAD"))
    private void manageWaterDrinking(CallbackInfo ci){

        EntityPlayer p = (EntityPlayer)(Object)this;

        if(p.getItemInUse() != null){
            int usedItemID = p.getItemInUse().itemID;

            if(usedItemID == Item.appleGold.itemID && !this.worldObj.isRemote){
                int offset = p.getItemInUse().getItemDamage() == 1 ? 1800 : 600;
                this.setData(APPLE_COOLDOWN, this.worldObj.getTotalWorldTime() + offset);
            }

            if (usedItemID == Item.potion.itemID && p.getItemInUse().getItemDamage() == 0) {
                if (this.isBurning()) {
                    this.extinguish();
                }
                if(this.isPotionActive(Potion.confusion.id)){
                    this.removePotionEffect(Potion.confusion.id);
                }
                if(this.isPotionActive(Potion.blindness.id)){
                    this.removePotionEffect(Potion.blindness.id);
                }
                if(this.isPotionActive(Potion.weakness.id)){
                    this.removePotionEffect(Potion.weakness.id);
                }
                if(this.isPotionActive(Potion.moveSlowdown.id)){
                    this.removePotionEffect(Potion.moveSlowdown.id);
                }
            }
        }
    }

    @Inject(method = "sleepInBedAt", at = @At("HEAD"),cancellable = true)
    private void preventPlayerFromSleepingIfBlocked(int par1, int par2, int par3, CallbackInfoReturnable<EnumStatus> cir){
        if(this.worldObj.getBlockId(par1, par2 + 1, par3) != 0){
            cir.setReturnValue(EnumStatus.OTHER_PROBLEM);
        }
    }

    @Unique private void addonStuff(){
        if(devMode) return;
        if(AddonHandler.modList.keySet().toString().toLowerCase().contains("xray")){
            if(!this.isPotionActive(Potion.blindness)){
                ChatMessageComponent text2 = new ChatMessageComponent();
                text2.addText("<???> Using Xray mod? How pathetic.");
                text2.setColor(EnumChatFormatting.RED);
                MinecraftServer.getServer().getConfigurationManager().sendChatMsg(text2);
            }
            this.addPotionEffect(new PotionEffect(Potion.blindness.id, 100));
            if(this.rand.nextInt(40) == 0){
                this.worldObj.playSoundEffect(this.posX,this.posY,this.posZ,"mob.wither.death",2.0F,0.905F);
            }
            if(this.worldObj.getWorldTime() % 100 == 99){
                Entity lightningbolt = new EntityLightningBolt(this.worldObj, this.posX, this.posY, this.posZ);
                this.worldObj.addWeatherEffect(lightningbolt);
            }
            if(this.worldObj.getWorldTime() % 400 == 399){
                this.attackEntityFrom(DamageSource.outOfWorld, 200f);
            }
        }
    }
    @Inject(method = "onUpdate", at = @At("TAIL"))
    private void onUpdateHookTail(CallbackInfo ci){
        if(this.heartCrackLength > 0){
            this.heartCrackLength--;
        }
        this.addonStuff();


        if(this.worldObj.isRemote && this.ticksExisted % 2 == 0){
            float fear = this.nightmareMode$getFear();
            float brightness = this.worldObj.getLightBrightness((int) ( this.posX + 0.5f), (int) this.posY, (int) (this.posZ + 0.5f));
            float lightModifier = Math.max(1 - Math.min(brightness * 2, 1), 0.5f); // 0 - 1 float clamped to 0.5f - 1.0f

            if(NMUtils.getIsBloodMoon()){
                this.nightmareMode$setFear(Math.max(0.5f, fear));
            }
            else if(this.dimension == 0){
                if(this.posY < 24){
                    this.nightmareMode$setFear(Math.max(0.25f * lightModifier, fear));
                } else if (this.posY < 48){
                    this.nightmareMode$setFear(Math.max(0.2f * lightModifier, fear));
                } else if(this.posY < 60){
                    this.nightmareMode$setFear(Math.max(0.1f * lightModifier, fear));
                }
            }
            if(this.getGloomLevel() > 0){
                this.nightmareMode$setFear(Math.min(fear + 0.05f, 0.8f));
            }
            if(!this.worldObj.isDaytime()){
                this.nightmareMode$setFear(Math.min(fear + 0.01f, 0.1f));
            }

            // unused. entity giving the player fear is more convenient, since there's very few entities that actually do this. until there are more, this will be unused
//            if (this.ticksExisted % 6 == 0) {
//                Entity closestFear = this.worldObj.findNearestEntityWithinAABB(FearSource.class, this.boundingBox.expand(8,6, 8), this);
//                if(closestFear instanceof FearSource){
//                    double maxFear = ((FearSource) closestFear).getFearForThisEntity(this.posX,this.posY,this.posZ);
//                    System.out.println(maxFear);
//                    if(maxFear > 0){
//                        this.nightmareMode$setFear((float) Math.max(this.nightmareMode$getFear(), Math.min(maxFear,1.0f)));
//                    }
//                }
//            }

            float h;
            float m;
            if((h = this.getHealth()) < (m = this.getMaxHealth() / 2)){
                this.nightmareMode$setFear(Math.max(0.07f * (m - h), fear));
            }
        }

        // manage underworld events
        if(this.dimension == UNDERWORLD_DIMENSION && devMode){
            if(this.ticksExisted % 10 == 0){
                // recalculate drain amount every 10 ticks
                drainAmount = this.getSanityDrain();
            }
            this.setData(SANITY, this.getData(SANITY) + drainAmount);

            // sanity damage
            if(this.getSanity() > CRITICAL_SANITY * 1.1d && this.ticksExisted % 20 == 0){
                this.damageEntity(NMDamageSource.insanity, 1);
                if(this.getSanity() >= MAX_SANITY){
                    this.damageEntity(NMDamageSource.insanity, 1);
                }
            }

        }




    }

    @Unique private int awakeFatigueTicks;
    @Unique private boolean fatigueSlowdownApplied;

    @Inject(method = "writeEntityToNBT", at = @At("TAIL"))
    private void saveFatigueEffect(NBTTagCompound tag, CallbackInfo ci) {
        tag.setBoolean("nmFatigueSlowdown", this.fatigueSlowdownApplied);
    }

    @Inject(method = "readEntityFromNBT", at = @At("TAIL"))
    private void loadFatigueEffect(NBTTagCompound tag, CallbackInfo ci) {
        this.fatigueSlowdownApplied = tag.hasKey("nmFatigueSlowdown")
                ? tag.getBoolean("nmFatigueSlowdown") : this.getData(FATIGUE) >= 75;
    }

    @Inject(method = "onUpdate", at = @At("TAIL"))
    private void manageFatigue(CallbackInfo ci) {
        if (this.worldObj.isRemote || !this.isEntityAlive() || disableFatigue) {
            return;
        }
        if (this.dimension == -1) {
            PotionEffect slowdown = this.getActivePotionEffect(Potion.moveSlowdown);
            if (this.fatigueSlowdownApplied && slowdown != null
                    && slowdown.getDuration() <= 60 && slowdown.getAmplifier() <= 1) {
                this.removePotionEffect(Potion.moveSlowdown.id);
            }
            this.fatigueSlowdownApplied = false;
            return;
        }

        int fatigue = this.getData(FATIGUE);
        if (this.isPlayerSleeping()) {
            this.awakeFatigueTicks = 0;
            if (this.ticksExisted % 8 == 0 && fatigue > 0) {
                this.setData(FATIGUE, --fatigue);
            }
        } else {
            int interval = 1200 + NMUtils.getWorldProgress() * 150;
            if (this.worldObj.getWorldTime() < 72000L) {
                interval *= 2;
            }
            if (++this.awakeFatigueTicks >= interval) {
                this.awakeFatigueTicks = 0;
                if (fatigue < 100) {
                    fatigue++;
                    this.setData(FATIGUE, fatigue);
                    if (fatigue == 60) {
                        ((EntityPlayer)(Object)this).sendChatToPlayer(ChatMessageComponent.createFromText("I feel tired"));
                    }
                }
            }
        }

        if (fatigue >= 75) {
            int amplifier = fatigue >= 95 ? 1 : 0;
            PotionEffect slowdown = this.getActivePotionEffect(Potion.moveSlowdown);
            if (slowdown == null || slowdown.getAmplifier() < amplifier || slowdown.getDuration() <= 40) {
                this.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 60, amplifier));
            }
            this.fatigueSlowdownApplied = true;
        }
    }

    @Unique private int getSanity(){
        return this.getData(SANITY).intValue();
    }
    @Unique private WorldServer getWorldServer(){
        return this.worldObj instanceof WorldServer ? (WorldServer) this.worldObj : null;
        // gets the WorldServer instance for this entity, used for blue moon / dimension checking
    }

    @Unique private double drainAmount;

    @Unique
    public double getSanityDrain() {
        return NMSanityUtils.getSanityDrainPerTick((EntityPlayer)(Object)this);
    }



    @Inject(method = "onUpdate", at = @At("TAIL"))
    private void manageLeavingGameDuringBloodWitherFight(CallbackInfo ci){
        if(this.ticksExisted % 100 == 0){
            getInstance().setCanLeaveGame(!EntityBloodWither.isBossActive());
        }
    }
    @Inject(method = "onDeath", at = @At("HEAD"))
    private void manageBloodWitherDeath(DamageSource par1DamageSource, CallbackInfo ci){
        getInstance().setCanLeaveGame(true);
        EntityBloodWither.setBossActive(false);
    }

    @Inject(method = "onUpdate", at = @At("TAIL"))
    private void onUpdateHook(CallbackInfo ci){
//        MonoInvertPostProcessor.INSTANCE.setEnabled(this.isSneaking());

        // tracks achievements
        if(this.isPlayerFullyAsleep()){
            this.ticksSleeping ++;
        } else{
            this.ticksSleeping = 0;
        }
        if(NMAchievements.isWearingNoArmor(this)){
            this.noArmorTicks ++;
        } else{
            this.noArmorTicks = 0;
        }
        if(this.ticksExisted % 80 != 0) return;
        EntityPlayer thisObj = (EntityPlayer)(Object)this;

        AchievementEventDispatcher.triggerEvent(NMAchievementEvents.PlayerSleepEvent.class, thisObj, this.ticksSleeping);
        if (this.posY < 16 && this.dimension == 0) {
            AchievementEventDispatcher.triggerEvent(NMAchievementEvents.ArmorLessEvent.class, thisObj, this.noArmorTicks);
        }

        if (this.getPlayerOnSkybase()) {
            skybaseTicks = Math.min(skybaseTicks + 2, 12);
            if(skybaseTicks == 12) {
                AchievementEventDispatcher.triggerEvent(NMAchievementEvents.SkybaseScoreEvent.class, thisObj);
            }
        } else{
            skybaseTicks = Math.max(0,--skybaseTicks);
        }
    }

    @Unique private int skybaseTicks = 0;
    @Unique
    private boolean getPlayerOnSkybase() {
        World world = this.worldObj;
        int px = MathHelper.floor_double(this.posX);
        int pz = MathHelper.floor_double(this.posZ);
        int py = MathHelper.floor_double(this.posY);

        int[][] offsets = {
                {5, 0},
                {-5, 0},
                {0, 5},
                {0, -5}
        };

        int totalHeight = 0;

        for (int[] offset : offsets) {
            int x = px + offset[0] + randOffset(world.rand);
            int z = pz + offset[1] + randOffset(world.rand);
            int height = Math.max(world.getPrecipitationHeight(x, z), 63);

            totalHeight += height;
        }

        int avgHeight = totalHeight / 4;

        return py >= avgHeight + 8;
    }
    @Unique
    private static int randOffset(Random r){return r.nextInt(3) - 1;}

    @Override
    public void nightmareMode$incrementHealth(int amount) {
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setAttribute(this.getMaxHealth() - 1);
        if(this.getHealth() > this.getMaxHealth()){
            this.setHealth(this.getMaxHealth());
        }
        if (this.getMaxHealth() % 2 == 0) {
            this.nightmareMode$setHeartCrack(2);
            NMUtils.playUISound(NightmareModeAddon.NM_CRACK.sound(), 1.0f, 1.0f);
        }
    }

    @Override
    public boolean nightmareMode$getHeartCrack() {
        return this.heartCrackLength >= 1;
    }

    @Override
    public void nightmareMode$setHeartCrack(int heartCrackLength) {
        if(!this.worldObj.isRemote){
            sendHeartCrackingToPlayer((EntityPlayerMP) (Object) this, heartCrackLength);
        }
        this.heartCrackLength = heartCrackLength;
    }

    @Inject(method = "onUpdate", at = @At("TAIL"))
    private void manageHighPoisonInvincibilityFrames(CallbackInfo ci){
        if(this.isPotionActive(Potion.poison) && this.getActivePotionEffect(Potion.poison).getAmplifier() >= 128){
            this.hurtResistantTime = 0;
        }
    }

    @Inject(method = "onUpdate", at = @At("TAIL"))
    private void corrodeWetCarbonIronArmor(CallbackInfo ci) {
        if (this.worldObj.isRemote || !this.isEntityAlive()) return;

        int x = MathHelper.floor_double(this.posX);
        int y = MathHelper.floor_double(this.posY + this.getEyeHeight());
        int z = MathHelper.floor_double(this.posZ);
        boolean wet = this.isInWater() || this.worldObj.isRainingAtPos(x, y, z);
        if (!wet) {
            this.carbonArmorWetTicks = Math.max(0, this.carbonArmorWetTicks - 4);
            return;
        }

        if (++this.carbonArmorWetTicks < 200) return;
        this.carbonArmorWetTicks = 0;
        EntityPlayer player = (EntityPlayer)(Object)this;
        Item[] carbonPieces = {
                NMItems.carbonIronBoots,
                NMItems.carbonIronLeggings,
                NMItems.carbonIronChestplate,
                NMItems.carbonIronHelmet
        };
        for (int slot = 0; slot < carbonPieces.length; ++slot) {
            ItemStack stack = this.getCurrentArmor(slot);
            if (stack != null && stack.itemID == carbonPieces[slot].itemID
                    && !ItemCarbonIronArmor.isWaxed(stack)) {
                stack.damageItem(1, player);
            }
        }
    }



    @Unique private static final Collection<StatusEffect> collection = List.of(
            BTWPlayerStatuses.PECKISH,
            BTWPlayerStatuses.STARVING,
            BTWPlayerStatuses.EMACIATED,
            BTWPlayerStatuses.HUNGRY,
            BTWPlayerStatuses.HURT,
            BTWPlayerStatuses.INJURED,
            BTWPlayerStatuses.STARVING,
            BTWPlayerStatuses.WOUNDED,
            BTWPlayerStatuses.DYING,
            BTWPlayerStatuses.CRIPPLED,
            BTWPlayerStatuses.FAMISHED
    );

    @Inject(method = "getAllActiveStatusEffects", at = @At("TAIL"), locals = LocalCapture.CAPTURE_FAILHARD)
    private void niteAndNoHitEffectManager(CallbackInfoReturnable<ArrayList<StatusEffect>> cir, ArrayList activeEffects){
        if (nite || noHit) {
            activeEffects.removeAll(collection);
        }
    }

    @Inject(method = "dismountEntity", at = @At("TAIL"))
    private void manageHorseDismount(Entity riddenEntity, CallbackInfo ci){
        if(riddenEntity instanceof EntityHorse horse && !horse.isTame()) {
            ((EntityAnimalInvoker)horse).invokeOnNearbyPlayerStartles((EntityPlayer)(Object)this);
            // that's a lot of casting
        }
    }


    @Inject(method = "onLivingUpdate", at = @At("TAIL"))
    private void updateJourneyThirst(CallbackInfo ci) {
        com.itlesports.nightmaremode.expansion.CobaltField.tick((EntityPlayer)(Object)this);
        com.itlesports.nightmaremode.expansion.ExpeditionInfusions.tick((EntityPlayer)(Object)this);
        EntityPlayer player = (EntityPlayer)(Object)this;
        com.itlesports.nightmaremode.util.JourneyThirst.tick(player);
        com.itlesports.nightmaremode.util.JourneyTemperature.tick((EntityPlayer)(Object)this);
    }

    @Inject(method = "onLivingUpdate", at = @At("TAIL"))
    private void manageRunningFromPlayer(CallbackInfo ci){
        if (this.worldObj.getDifficultyParameter(NMDifficultyParam.ShouldMobsBeBuffed.class) && !this.worldObj.isRemote && this.ticksExisted % 10 == 0) {
            double range = NMUtils.getIsEclipse() ? 3 : 5;

            List list = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.expand(range, range, range));

            for (Object tempEntity : list) {
                if (!(tempEntity instanceof EntityAnimal tempAnimal)) continue;
                if(tempAnimal == this.ridingEntity) continue;
                if (tempAnimal.isSprinting() || tempAnimal instanceof EntityWolf) continue;
                if (NMUtils.getIsMobEclipsed(tempAnimal)) {
                    if(tempAnimal instanceof EntityChicken) continue;
                    if(tempAnimal instanceof EntityPig) continue;
                    if(tempAnimal instanceof EntitySheep) continue;
                }
                boolean isNotSneaking = !this.isSneaking();
                boolean shouldHorseStayClose = tempAnimal instanceof EntityHorse horse
                        && ((this.getHeldItem() != null
                        && this.getHeldItem().itemID == BTWItems.wheat.itemID)
                        || horse.getInLove() > 0
                        || horse.isTame()
                );
                if(shouldHorseStayClose) continue;
                boolean isHoldingItemToRunFrom = this.getHeldItem() != null && itemsToRunFrom.contains(this.getHeldItem().itemID);
                boolean shouldRun = (isNotSneaking || isHoldingItemToRunFrom) && !tempAnimal.getLeashed();

                if (!shouldRun) continue;
                ((EntityAnimalInvoker) tempAnimal).invokeOnNearbyPlayerStartles((EntityPlayer)(Object)this);
                break;
            }
        }
    }



    @Inject(method = "onUpdate", at = @At("TAIL"))
    private void slowIfInWeb(CallbackInfo ci){
        if(this.isInWeb) {
            addWebPotion(Potion.moveSlowdown, 3);
            addWebPotion(Potion.weakness, 0);
        }
    }

    @Unique private void addWebPotion(Potion potion, int amplifier) {
        if(!this.isPotionActive(potion)){
            this.addPotionEffect(new PotionEffect(potion.id,10,amplifier));
        }
    }
    @Unique private double deepCaveOxygenDrainProgress;

    @Inject(method = "onUpdate", at = @At("TAIL"))
    private void manageDeepCaveOxygenLoss(CallbackInfo ci) {
        if (this.worldObj.isRemote) {
            this.deepCaveOxygenDrainProgress = 0.0D;
            return;
        }
        com.itlesports.nightmaremode.block.tileEntities.ExpeditionAirPumpTileEntity.refillWornTankInField((EntityPlayer)(Object)this);
        if (!this.shouldLoseOxygenInDeepCave()) {
            this.deepCaveOxygenDrainProgress = 0.0D;
            return;
        }

        this.deepCaveOxygenDrainProgress += 1.0D / this.getDeepCaveOxygenDrainInterval();
        if (this.deepCaveOxygenDrainProgress < 1.0D) return;
        this.deepCaveOxygenDrainProgress -= 1.0D;

        if (this.consumeDivingTankAir()) return;

        this.setAir(this.getAir() - 1);
        if (this.getAir() <= -20) {
            this.setAir(0);
            this.attackEntityFrom(DamageSource.drown, 2.0F);
        }
    }

    @Inject(method = "decreaseAirSupply", at = @At("HEAD"), cancellable = true)
    private void breatheFromDivingTankUnderwater(int currentAir, CallbackInfoReturnable<Integer> cir) {
        ItemStack tank = ArmorSetHelper.getSealedDivingTank(this);
        if (DivingTankAttachment.getAir(tank) > 0) {
            if (!this.worldObj.isRemote && this.rand.nextFloat() < this.getSunOxygenDrainMultiplier()) DivingTankAttachment.consumeAir(tank);
            cir.setReturnValue(currentAir);
            return;
        }
        float earlyReduction = this.getEarlyOxygenGearReduction();
        if (earlyReduction > 0.0F && this.rand.nextFloat() < earlyReduction) cir.setReturnValue(currentAir);
    }

    @Unique
    private boolean consumeDivingTankAir() {
        // surface air does not need a sealed mask; underwater breathing still does.
        ItemStack tank = ArmorSetHelper.getDivingTank(this);
        if (DivingTankAttachment.getAir(tank) <= 0) return false;
        if (!this.worldObj.isRemote) {
            if (this.rand.nextFloat() < this.getSunOxygenDrainMultiplier()) DivingTankAttachment.consumeAir(tank);
        }
        return true;
    }

    @Inject(method = "recoverAirSupply", at = @At(value = "HEAD"), cancellable = true)
    private void preventAirRecoveryInDeepCaves(CallbackInfo ci) {
        if (this.shouldLoseOxygenInDeepCave() || this.shouldLoseOxygenAtAltitude()) {
            ci.cancel();
        }
    }

    @Unique
    private boolean shouldLoseOxygenInDeepCave() {
        return com.itlesports.nightmaremode.util.NMOxygenRules.isDeepCave((EntityPlayer)(Object)this);
    }

    @Unique
    private double getDeepCaveOxygenDrainInterval() {
        double y = this.dimension == 1 ? 24.0D : Math.max(24.0D, this.boundingBox.minY);
        double depthRatio = Math.max(0.0D, Math.min(1.0D, (54.0D - y) / 30.0D));
        int baseInterval = Math.max(3, (int)Math.round(8.0D - depthRatio * 5.0D));
        float cap = this.getEarlyOxygenGearReduction() > 0.0F ? 0.95F
                : ArmorSetHelper.isWearingCompleteNickelWorkSet(this) ? 0.9F : 0.8F;
        float reduction = Math.min(this.getOxygenGearReduction(), cap);
        return Math.max(1, (int)Math.ceil(baseInterval / ((1.0F - reduction) * this.getSunOxygenDrainMultiplier()))) / (1.0D + depthRatio * 0.25D);
    }

    @Unique
    private float getOxygenGearReduction() {
        float reduction = this.nightmareMode$getSkillData().oxygenLossReduction;
        ItemStack mask = this.getCurrentArmor(3);
        if (ArmorSetHelper.isIntact(mask) && mask.getItem() instanceof ItemOxygenGear
                && mask.getItem() != NMItems.sunVisor) {
            reduction += ((ItemOxygenGear)mask.getItem()).getOxygenDrainReduction();
        }
        if (DivingMaskAttachment.hasAttachment(mask) && DivingMaskAttachment.isActive(mask)) {
            reduction += NMItems.divingMask.getOxygenDrainReduction();
        }
        ItemStack tank = this.getCurrentArmor(2);
        if (ArmorSetHelper.isIntact(tank) && tank.getItem() instanceof ItemOxygenGear
                && tank.getItem() != NMItems.sunReservoir) {
            reduction += ((ItemOxygenGear)tank.getItem()).getOxygenDrainReduction();
        }
        if (DivingTankAttachment.hasAttachment(tank) && DivingTankAttachment.getGear(tank) != null) {
            reduction += DivingTankAttachment.getGear(tank).getOxygenDrainReduction();
        }
        return reduction;
    }

    @Unique
    private float getEarlyOxygenGearReduction() {
        float reduction = 0.0F;
        ItemStack mask = this.getCurrentArmor(3);
        ItemStack tank = this.getCurrentArmor(2);
        if (ArmorSetHelper.isIntact(mask) && mask.getItem() == NMItems.oxygenMask) reduction += NMItems.oxygenMask.getOxygenDrainReduction();
        if (DivingMaskAttachment.isActive(mask)) reduction += NMItems.divingMask.getOxygenDrainReduction();
        if (ArmorSetHelper.isIntact(tank) && tank.getItem() == NMItems.oxygenTank) reduction += NMItems.oxygenTank.getOxygenDrainReduction();
        return 1.0F - (1.0F - Math.min(0.95F, reduction)) * this.getSunOxygenDrainMultiplier();
    }

    @Unique
    private float getSunOxygenDrainMultiplier() {
        float remaining = 1.0F;
        ItemStack mask = this.getCurrentArmor(3);
        ItemStack tank = this.getCurrentArmor(2);
        if (ArmorSetHelper.isIntact(mask) && mask.getItem() == NMItems.sunVisor) remaining *= 1.0F - NMItems.sunVisor.getOxygenDrainReduction();
        if (ArmorSetHelper.isIntact(tank) && tank.getItem() == NMItems.sunReservoir) remaining *= 1.0F - NMItems.sunReservoir.getOxygenDrainReduction();
        return remaining;
    }

    @Inject(method = "getValidatedRespawnCoordinates", at = @At("RETURN"), cancellable = true)
    private void rejectHighBoundSpawn(World world, ChunkCoordinates spawn, CallbackInfoReturnable<BeaconStatus> cir) {
        if (world.provider.dimensionId == 0 && cir.getReturnValue() == BeaconStatus.VALID
                && spawn.posY + 0.1D > NMFields.SOLAR_RADIATION_HEIGHT) {
            cir.setReturnValue(BeaconStatus.INVALID);
        }
    }


    @Override
    protected float applyArmorCalculations(DamageSource damageSource, float damageAmount) {
        damageAmount *= com.itlesports.nightmaremode.item.JourneyAlloys.damageMultiplier(this, damageSource);
        int azurePieces = ArmorSetHelper.getPieceCount(this, NMItems.azureHelmet, NMItems.azureChestplate,
                NMItems.azureLeggings, NMItems.azureBoots);
        int prismaticPieces = ArmorSetHelper.getPieceCount(this, NMItems.prismaticHelmet, NMItems.prismaticChestplate,
                NMItems.prismaticLeggings, NMItems.prismaticBoots, NMItems.refinedPrismaHelmet,
                NMItems.refinedPrismaChestplate, NMItems.refinedPrismaLeggings, NMItems.refinedPrismaBoots);
        int quartzPieces = ArmorSetHelper.getPieceCount(this, NMItems.quartzglassHelmet, NMItems.quartzglassChestplate,
                NMItems.quartzglassLeggings, NMItems.quartzglassBoots);
        Entity attacker = damageSource.getSourceOfDamage();
        boolean projectile = attacker instanceof EntityArrow || attacker instanceof EntityFireball;
        if (damageSource == DamageSource.magic) {
            damageAmount *= 1.0F - 0.06F * azurePieces - 0.04F * quartzPieces;
            if (ArmorSetHelper.isWearingCompleteDarkSet(this)) damageAmount *= 0.65F;
        }
        if (projectile) damageAmount *= 1.0F - 0.09F * prismaticPieces;
        if (damageSource.isExplosion()) {
            if (ArmorSetHelper.isWearingCompleteBlackglassSet(this)) damageAmount *= 0.45F;
            if (ArmorSetHelper.isWearingCompleteRefinedPrismaSet(this)) damageAmount *= 0.80F;
        }
        if (damageSource == DamageSource.fall) {
            if (com.itlesports.nightmaremode.expansion.ExpeditionInfusions.lightStep((EntityPlayer)(Object)this)) {
                damageAmount *= 0.8F;
            }
            ItemStack boots = this.getCurrentArmor(0);
            if (boots != null && boots.itemID == NMItems.sunBoots.itemID && ArmorSetHelper.isIntact(boots)) {
                damageAmount *= 0.6F;
            } else if (ArmorSetHelper.isWearingCompleteNickelWorkSet(this)) {
                damageAmount *= 0.85F;
            }
            if (ArmorSetHelper.isWearingCompleteQuicksilverSet(this)) damageAmount *= 0.45F;
            if (ArmorSetHelper.isWearingCompleteAnchorSet(this)) damageAmount *= 0.35F;
        }
        if(damageSource.getSourceOfDamage() instanceof IFlowerMob){
            return (damageAmount / 2) + super.applyArmorCalculations(damageSource, damageAmount);
        }
        return super.applyArmorCalculations(damageSource, damageAmount);
    }

    @Inject(method = "onUpdate", at = @At("TAIL"))
    private void manageSeaOfDeath(CallbackInfo ci){
        if(bloodmare){
            if (this.isInWater()) {
                this.ticksInWater = Math.min(this.ticksInWater + 1, 30);
                if(this.ticksInWater == 30){
                    this.attackEntityFrom(DamageSource.drown, 1f);
                    this.ticksInWater = 0;
                }
            } else{
                this.ticksInWater = Math.max(this.ticksInWater - 1, 0);
            }
        }
//        if(this.ticksExisted % 100 == 0){
//            for(Object ac : TAB_GETTING_STARTED.achievementList){
//                AchievementHandler.triggerAchievement(((EntityPlayer)(Object)this), (Achievement) ac);
//            }
//            for(Object ac : TAB_IRON_AGE.achievementList){
//                AchievementHandler.triggerAchievement(((EntityPlayer)(Object)this), (Achievement) ac);
//            }
//            for(Object ac : TAB_AUTOMATION.achievementList){
//                AchievementHandler.triggerAchievement(((EntityPlayer)(Object)this), (Achievement) ac);
//            }
//            for(Object ac : TAB_END_GAME.achievementList){
//                AchievementHandler.triggerAchievement(((EntityPlayer)(Object)this), (Achievement) ac);
//            }
//            for(Object ac : TAB_EXTRAS.achievementList){
//                AchievementHandler.triggerAchievement(((EntityPlayer)(Object)this), (Achievement) ac);
//            }
//        }
    }

    @Inject(method = "onUpdate", at = @At("TAIL"))
    private void manageOuterOverworldHazards(CallbackInfo ci) {
        if (this.worldObj.isRemote) return;
        int outerColdExposure = this.getData(NightmareMode.OUTER_COLD_EXPOSURE);
        if (this.dimension != 0 || !this.isEntityAlive() || this.capabilities.disableDamage) {
            this.setData(NightmareMode.OUTER_COLD_EXPOSURE, Math.max(0, outerColdExposure - 4));
            return;
        }
        OverworldTierHelper.Region region = OverworldTierHelper.getRegion(this.worldObj, this.posX, this.posZ);

        if (region == OverworldTierHelper.Region.CRUEL_DESERT && this.worldObj.isDaytime()
                && !ArmorSetHelper.isProtectedFromDesertHeat(this) && this.ticksExisted % 20 == 0) {
            this.setFire(3);
        }

        if (!this.worldObj.isRemote && region == OverworldTierHelper.Region.LOST_OCEAN
                && this.isInWater() && this.ticksExisted % 20 == 0) {
            this.attackEntityFrom(DamageSource.magic, 1.0F);
        }

        if (region == OverworldTierHelper.Region.FROZEN_WASTES
                && !com.itlesports.nightmaremode.util.JourneyTemperature.insulated(this)) {
            int x = MathHelper.floor_double(this.posX);
            int y = MathHelper.floor_double(this.posY + this.getEyeHeight());
            int z = MathHelper.floor_double(this.posZ);
            if (this.isNearOuterHeatSource(x, y, z, false)) {
                outerColdExposure = Math.max(0, outerColdExposure - 20);
            } else if (this.worldObj.canBlockSeeTheSky(x, y, z)) {
                int reinforcedPieces = ArmorSetHelper.getReinforcedIronPieceCount(this);
                if (this.ticksExisted % 8 >= reinforcedPieces) {
                    outerColdExposure = Math.min(1200, outerColdExposure + 1);
                }
            } else {
                outerColdExposure = Math.max(0, outerColdExposure - 2);
            }
            if (outerColdExposure >= 600 && this.ticksExisted % 40 == 0) {
                this.attackEntityFrom(DamageSource.generic, 1.0F);
            }
        } else {
            outerColdExposure = Math.max(0, outerColdExposure - 8);
        }

        this.setData(NightmareMode.OUTER_COLD_EXPOSURE, outerColdExposure);
        this.spawnOuterFlyingMobs(region);
    }

    @Inject(method = "onUpdate", at = @At("TAIL"))
    private void manageCoresteelTemperature(CallbackInfo ci) {
        if (this.worldObj.isRemote || !this.isEntityAlive()) return;
        int x = MathHelper.floor_double(this.posX);
        int y = MathHelper.floor_double(this.posY);
        int z = MathHelper.floor_double(this.posZ);
        boolean snowContact = this.worldObj.getBlockId(x, y, z) == Block.snow.blockID
                || this.worldObj.getBlockId(x, y - 1, z) == Block.blockSnow.blockID;
        boolean lowerBodyInWater = this.isInWater();
        boolean fullySubmerged = lowerBodyInWater && this.isInsideOfMaterial(Material.water);
        if (fullySubmerged) {
            ArmorSetHelper.coolCoresteel(this, 24);
        } else if (lowerBodyInWater) {
            ArmorSetHelper.coolCoresteel(this, 12);
        } else if (this.isWet() || snowContact) {
            ArmorSetHelper.coolCoresteel(this, 4);
        } else if (this.dimension != -1 && !this.isBurning() && !this.handleLavaMovement()
                && !this.isNearOuterHeatSource(x, y, z, true)) {
            ArmorSetHelper.coolCoresteel(this, 1);
        }
        if (ArmorSetHelper.isWearingCompleteDeadzoneSet(this)) this.extinguish();
    }

    @Inject(method = "onUpdate", at = @At("TAIL"))
    private void manageDeferredArmorEffects(CallbackInfo ci) {
        if (this.worldObj.isRemote || !this.isEntityAlive()) return;

        if (ArmorSetHelper.isWearingCompleteGlassSet(this)) {
            this.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 30, 0));
        }
        if (ArmorSetHelper.isWearingCompleteQuicksilverSet(this)) {
            this.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 30, 1));
        }

        if (!ArmorSetHelper.isWearingCompleteSignalSet(this)) return;
        if (this.isInWater()) {
            ArmorSetHelper.drainSignalCharge(this, 20);
            return;
        }

        int x = MathHelper.floor_double(this.posX);
        int y = MathHelper.floor_double(this.boundingBox.minY - 0.1D);
        int z = MathHelper.floor_double(this.posZ);
        boolean powered = this.worldObj.isBlockGettingPowered(x, y, z)
                || this.worldObj.isBlockGettingPowered(x, y - 1, z);
        if (powered && this.ticksExisted % 10 == 0) {
            ArmorSetHelper.addSignalCharge(this, 40);
            this.foodStats.addExhaustion(0.01F);
        }
        int railId = this.worldObj.getBlockId(x, y + 1, z);
        if (railId == Block.railPowered.blockID && (this.worldObj.getBlockMetadata(x, y + 1, z) & 8) != 0
                && ArmorSetHelper.getSignalCharge(this) >= 40) {
            ArmorSetHelper.drainSignalCharge(this, 2);
            this.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 80, 1));
        }
    }

    @Inject(method = "onUpdate", at = @At("TAIL"))
    private void manageHighAltitudeHazards(CallbackInfo ci) {
        if (this.worldObj.isRemote || !this.isEntityAlive() || this.capabilities.disableDamage || this.dimension != 0) {
            this.outerSolarExposure = Math.max(0, this.outerSolarExposure - 8);
            return;
        }

        if (this.shouldLoseOxygenAtAltitude()) {
            int interval = Math.max(2, 20 - MathHelper.floor_double((this.boundingBox.minY - 120.0D) / 5.0D));
            interval = Math.max(1, (int)Math.ceil(interval / (1.0F - this.getEarlyOxygenGearReduction())));
            if (this.ticksExisted % interval == 0 && !this.consumeDivingTankAir()) {
                this.setAir(this.getAir() - 1);
                if (this.getAir() <= -20) {
                    this.setAir(0);
                    this.attackEntityFrom(DamageSource.drown, 2.0F);
                }
            }
        }

        boolean exposed = this.posY > NMFields.SOLAR_RADIATION_HEIGHT;
        if (!exposed || ArmorSetHelper.hasSuppliedSunSet(this)) {
            this.outerSolarExposure = Math.max(0, this.outerSolarExposure - 12);
            return;
        }

        boolean day = this.worldObj.isDaytime();
        boolean rain = this.worldObj.isRaining();
        this.outerSolarExposure = Math.min(800, this.outerSolarExposure + (day ? rain ? 1 : 3 : 1));
        if (this.outerSolarExposure >= 100 && this.ticksExisted % 8 == 0) {
            this.applySolarRadiationEffects();
            float damage = 1.0F + (float) (this.outerSolarExposure - 100) / 20;
            this.attackEntityFrom(DamageSource.magic, damage);
        }
    }

    @Unique
    private void applySolarRadiationEffects() {
        int slowness = this.outerSolarExposure >= 500 ? 2 : this.outerSolarExposure >= 250 ? 1 : 0;
        this.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 200, slowness));

        if (this.outerSolarExposure >= 300 && !this.isPotionActive(Potion.blindness)) {
            this.addPotionEffect(new PotionEffect(Potion.blindness.id, 200,
                    this.outerSolarExposure >= 600 ? 1 : 0));
        }
        if (this.outerSolarExposure >= 400 && !this.isPotionActive(Potion.wither)) {
            this.addPotionEffect(new PotionEffect(Potion.wither.id, 120,
                    this.outerSolarExposure >= 650 ? 2 : 1));
        }
    }

    @Unique
    private boolean shouldLoseOxygenAtAltitude() {
        return com.itlesports.nightmaremode.util.NMOxygenRules.isHighAltitude((EntityPlayer)(Object)this);
    }

    @Inject(method = "writeEntityToNBT", at = @At("TAIL"))
    private void saveOuterSolarExposure(NBTTagCompound tag, CallbackInfo ci) {
        tag.setInteger("nmOuterSolarExposure", this.outerSolarExposure);
    }

    @Inject(method = "readEntityFromNBT", at = @At("TAIL"))
    private void loadOuterSolarExposure(NBTTagCompound tag, CallbackInfo ci) {
        if (!tag.getCompoundTag("Data").hasKey("nmOuterColdExposure") && tag.hasKey("nmOuterColdExposure")) {
            this.setData(NightmareMode.OUTER_COLD_EXPOSURE,
                    MathHelper.clamp_int(tag.getInteger("nmOuterColdExposure"), 0, 1200));
        }
        this.outerSolarExposure = tag.getInteger("nmOuterSolarExposure");
    }

    @Unique
    private boolean isNearOuterHeatSource(int centerX, int centerY, int centerZ, boolean coresteel) {
        for (int x = centerX - 4; x <= centerX + 4; ++x) {
            for (int y = centerY - 2; y <= centerY + 2; ++y) {
                for (int z = centerZ - 4; z <= centerZ + 4; ++z) {
                    if (!this.worldObj.blockExists(x, y, z)) continue;
                    if (com.itlesports.nightmaremode.util.JourneyTemperature.isHeatSource(this.worldObj, x, y, z, coresteel)) return true;
                }
            }
        }
        return false;
    }

    @Unique
    private void spawnOuterFlyingMobs(OverworldTierHelper.Region region) {
        if (!this.worldObj.getGameRules().getGameRuleBooleanValue("doMobSpawning")) return;
        EntityPlayer self = (EntityPlayer)(Object)this;
        if (region == OverworldTierHelper.Region.GREAT_VOID && (this.ticksExisted + this.entityId) % 80 == 0) {
            AxisAlignedBB area = this.boundingBox.expand(128.0D, 64.0D, 128.0D);
            int nearby = this.worldObj.getEntitiesWithinAABB(EntityAngelSquid.class, area).size()
                    + this.worldObj.getEntitiesWithinAABB(EntityAngelGhast.class, area).size()
                    + this.worldObj.getEntitiesWithinAABB(EntityAngelDragon.class, area).size();
            if (nearby < 7) {
                int roll = this.rand.nextInt(8);
                EntityLiving entity;
                if (roll < 2 && this.worldObj.getEntitiesWithinAABB(EntityAngelDragon.class, area).isEmpty()) {
                    entity = new EntityAngelDragon(this.worldObj);
                } else if (roll < 5) {
                    entity = new EntityAngelSquid(this.worldObj);
                } else {
                    entity = new EntityAngelGhast(this.worldObj);
                }
                this.placeOuterFlyingMob(entity, self, 52.0D, 80.0D);
            }
        } else if (region == OverworldTierHelper.Region.LOST_OCEAN
                && (this.ticksExisted + this.entityId) % 900 == 0) {
            AxisAlignedBB area = this.boundingBox.expand(128.0D, 56.0D, 128.0D);
            if (this.worldObj.getEntitiesWithinAABB(EntityAcidGhast.class, area).size() < 2) {
                this.placeOuterFlyingMob(new EntityAcidGhast(this.worldObj), self, 64.0D, 92.0D);
            }
        }
    }

    @Unique
    private void placeOuterFlyingMob(EntityLiving entity, EntityPlayer player, double minimumRange, double maximumRange) {
        double angle = this.rand.nextDouble() * Math.PI * 2.0D;
        double range = minimumRange + this.rand.nextDouble() * (maximumRange - minimumRange);
        double x = player.posX + Math.cos(angle) * range;
        double y = Math.max(10.0D, Math.min(118.0D, player.posY + this.rand.nextInt(25) - 8));
        if (entity instanceof EntityAcidGhast) y = Math.max(104.0D, y);
        double z = player.posZ + Math.sin(angle) * range;
        entity.setLocationAndAngles(x, y, z, this.rand.nextFloat() * 360.0F, 0.0F);
        this.worldObj.spawnEntityInWorld(entity);
    }


    @Inject(method = "addHarvestBlockExhaustion", at = @At("HEAD"))
    private void manageBlockBrokenAchievements(int iBlockID, int iBlockI, int iBlockJ, int iBlockK, int iBlockMetadata, CallbackInfo ci){
        EntityPlayer self = (EntityPlayer)(Object)this;
        AchievementEventDispatcher.triggerEvent(NMAchievementEvents.BlockBrokenEvent.class, self, new NMAchievementEvents.BlockBrokenEvent.BlockBrokenData(iBlockID, iBlockMetadata));
    }

    @Unique
    private static final List<Integer> itemsToRunFrom = new ArrayList<>(Arrays.asList(
            Item.axeStone.itemID,
            Item.swordIron.itemID,
            Item.axeIron.itemID,
            Item.swordDiamond.itemID,
            Item.axeDiamond.itemID,
            22580, // bone club
            22568, // wood club
            541, // steel axe
            511, // steel sword
            510, // battleaxe
            NMItems.bloodSword.itemID,
            NMItems.bloodAxe.itemID
            // BTWItems crashes when attempted to be loaded here
    ));
}
