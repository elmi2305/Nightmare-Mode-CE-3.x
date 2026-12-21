package com.itlesports.nightmaremode.mixin.entity;

import com.itlesports.nightmaremode.world.BalanceProfile;

import api.achievement.AchievementEventDispatcher;
import btw.community.nightmaremode.NightmareMode;
import com.itlesports.nightmaremode.util.NMUtils;
import com.itlesports.nightmaremode.util.MeleeKnockback;
import com.itlesports.nightmaremode.achievements.NMAchievementEvents;
import com.itlesports.nightmaremode.block.NMBlocks;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.item.items.ItemScythe;
import com.itlesports.nightmaremode.item.items.template.ItemKnife;
import com.itlesports.nightmaremode.skill.SkillHandler;
import com.itlesports.nightmaremode.util.CarcassHarvesting;
import com.itlesports.nightmaremode.util.ArmorSetHelper;
import com.itlesports.nightmaremode.util.interfaces.CarcassAnimal;
import com.itlesports.nightmaremode.util.interfaces.PhaseTransitEntity;
import com.itlesports.nightmaremode.item.items.ItemLateGameMaterial;
import com.itlesports.nightmaremode.entity.creepers.EntityVoidCreeper;
import com.itlesports.nightmaremode.entity.outer.*;
import com.itlesports.nightmaremode.entity.variants.EntityBlackWidowSpider;
import com.itlesports.nightmaremode.entity.variants.EntityFireSpider;
import com.itlesports.nightmaremode.entity.variants.EntityShadowZombie;
import com.itlesports.nightmaremode.world.JourneyProfile;
import net.minecraft.src.*;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Objects;
import java.util.UUID;
import com.itlesports.nightmaremode.worldgen.OverworldTierHelper;
import com.itlesports.nightmaremode.agriculture.ChunkPollutionManager;

@Mixin(EntityLivingBase.class)
public abstract class EntityLivingBaseMixin extends Entity implements CarcassAnimal, com.itlesports.nightmaremode.util.interfaces.EasyMobLoot {
    @Unique private int deathKnifeTier;
    @Unique private int harvestKnifeTier = -1;
    @Unique private boolean deathLootReady;
    @Unique private final java.util.Set<Integer> easyDeathDrops = new java.util.HashSet<>();

    @Override public void nm$setHarvestKnifeTier(int tier) { this.harvestKnifeTier = tier; }
    @Override public void nm$recordDeathDrop(int itemId) { this.easyDeathDrops.add(itemId); }
    @Override public int nm$getDeathLootMultiplier() {
        if (!this.deathLootReady && this.getHealth() > 0.0F && this.harvestKnifeTier < 0) return 1;
        return com.itlesports.nightmaremode.util.EasyBalance.hostileMultiplier(this.harvestKnifeTier >= 0 ? this.harvestKnifeTier : this.deathKnifeTier);
    }

    @Inject(method = "onDeath", at = @At("HEAD"))
    private void rememberDeathKnife(DamageSource source, CallbackInfo ci) {
        com.itlesports.nightmaremode.block.tileEntities.EventCondenserTileEntity.onHostileKilled((EntityLivingBase)(Object)this);
        if (com.itlesports.nightmaremode.block.blocks.BlockBloodSaw.enderSawBonusKill
                && !this.worldObj.isRemote && this.worldObj.rand.nextFloat() < 0.5F) {
            this.dropFewItems(true, 1);
        }
        ItemKnife knife = source.getEntity() instanceof EntityPlayer player ? ItemKnife.fromStack(player.getHeldItem()) : null;
        // animal knife bonuses are applied by completeHarvest instead of a second multiplier.
        if (knife == null && !((Object)this instanceof EntityAnimal)
                && source.getEntity() instanceof EntityPlayer player
                && player.getHeldItem() != null && player.getHeldItem().getItem() instanceof ItemScythe scythe) {
            knife = scythe.getHarvestKnife();
        }
        this.deathKnifeTier = knife == null ? 0 : knife.getHarvestTier();
    }

    @Inject(method = "entityLivingOnDeath", at = @At("HEAD"))
    private void resetEasyDeathDropTracking(DamageSource source, CallbackInfo ci) {
        this.deathLootReady = true;
        this.easyDeathDrops.clear();
    }

    @Inject(method = "entityLivingOnDeath", at = @At("TAIL"))
    private void guaranteeEasyRareMaterials(DamageSource source, CallbackInfo ci) {
        if (this.worldObj.isRemote || !com.itlesports.nightmaremode.world.BalanceProfile.isEasy()
                || !this.worldObj.getGameRules().getGameRuleBooleanValue("doMobLoot")) return;
        EntityLivingBase self = (EntityLivingBase)(Object)this;
        int itemId = self instanceof EntityBlaze ? Item.blazeRod.itemID : self instanceof EntityGhast ? Item.ghastTear.itemID
                : self instanceof EntitySpider ? Item.spiderEye.itemID : self instanceof EntityEnderman ? Item.enderPearl.itemID : -1;
        if (itemId >= 0 && !this.easyDeathDrops.contains(itemId)) this.dropItem(itemId, 1);
    }
    @Unique private static final UUID OUTER_HEALTH = UUID.fromString("8b95d877-fb98-4d76-82be-60a542a6f101");
    @Unique private static final UUID OUTER_SPEED = UUID.fromString("8b95d877-fb98-4d76-82be-60a542a6f102");
    @Unique private static final UUID OUTER_DAMAGE = UUID.fromString("8b95d877-fb98-4d76-82be-60a542a6f103");
    @Unique private static final UUID OUTER_FOLLOW = UUID.fromString("8b95d877-fb98-4d76-82be-60a542a6f104");
    @Unique private static final UUID OUTER_KNOCKBACK = UUID.fromString("8b95d877-fb98-4d76-82be-60a542a6f105");
    @Unique private static final int CARCASS_WATCHER_ID = 27;
    @Unique private static final int HARVESTER_WATCHER_ID = 28;
    @Unique private static final int HARVEST_PROGRESS_WATCHER_ID = 29;
    @Unique private static final int CARCASS_LIFETIME = 2400;

    @Unique private int lastTimeWasSnowballed;
    @Unique private EntityPlayer lastSnowBaller;
    @Unique private int carcassAge;
    @Unique private int harvestTicks;
    @Unique private int harvestRequiredTicks;
    @Unique private int harvestTier;
    @Unique private int harvestToolItemId = -1;
    @Unique private int lastHarvestHeartbeat;
    @Unique private double harvestStartX;
    @Unique private double harvestStartY;
    @Unique private double harvestStartZ;
    @Unique private double carcassX;
    @Unique private double carcassY;
    @Unique private double carcassZ;
    @Unique private boolean carcassPositionInitialized;
    @Unique private DamageSource carcassDamageSource;
    @Unique private boolean scytheDeathLocationSaved;
    @Unique private double scytheDeathX;
    @Unique private double scytheDeathY;
    @Unique private double scytheDeathZ;

    @Inject(method = "getArmSwingAnimationEnd", at = @At("RETURN"), cancellable = true)
    private void shortenGraphiteSwing(CallbackInfoReturnable<Integer> cir) {
        if ((Object)this instanceof EntityPlayer player
                && com.itlesports.nightmaremode.item.JourneyAlloys.GRAPHITE.ownsTool(player.getHeldItem())) {
            int ticks = cir.getReturnValue();
            if (ticks > 2) cir.setReturnValue(ticks - Math.max(1, ticks / 3));
        }
    }

    @Shadow public abstract boolean isEntityAlive();
    @Shadow public abstract BaseAttributeMap getAttributeMap();
    @Shadow public abstract AttributeInstance getEntityAttribute(Attribute attribute);

    @Inject(method = "applyEntityAttributes", at = @At("TAIL"))
    private void registerInsulationAttribute(CallbackInfo ci) {
        if (this.getAttributeMap().getAttributeInstance(com.itlesports.nightmaremode.util.JourneyTemperature.INSULATION) == null) {
            this.getAttributeMap().func_111150_b(com.itlesports.nightmaremode.util.JourneyTemperature.INSULATION);
        }
    }
    @Shadow public abstract float getHealth();
    @Shadow public abstract float getMaxHealth();
    @Shadow public abstract void setHealth(float health);

    @Shadow public abstract void addPotionEffect(PotionEffect par1PotionEffect);
    @Shadow protected EntityPlayer attackingPlayer;
    @Shadow protected abstract String getDeathSound();
    @Shadow protected abstract float getSoundVolume();
    @Shadow protected abstract int getExperiencePoints(EntityPlayer player);
    @Shadow protected abstract String getHurtSound();

    public EntityLivingBaseMixin(World par1World) {
        super(par1World);
    }

    @ModifyVariable(method = "addPotionEffect", at = @At("HEAD"), argsOnly = true)
    private PotionEffect adjustAdvancedArmorPotionDuration(PotionEffect effect) {
        if (effect == null || effect.getDuration() <= 1 || !((Object)this instanceof EntityPlayer player)) return effect;
        Potion potion = Potion.potionTypes[effect.getPotionID()];
        if (potion != null && potion.isBadEffect() && ArmorSetHelper.isWearingCompleteAzureSet(player)) {
            return new PotionEffect(effect.getPotionID(), Math.max(1, effect.getDuration() / 2),
                    effect.getAmplifier(), effect.getIsAmbient());
        }
        if (potion != null && !potion.isBadEffect() && ArmorSetHelper.isWearingCompleteDarkSet(player)) {
            return new PotionEffect(effect.getPotionID(), Math.min(Integer.MAX_VALUE / 2, effect.getDuration() * 2),
                    effect.getAmplifier(), effect.getIsAmbient());
        }
        return effect;
    }

    @Shadow protected abstract void dropFewItems(boolean killedByPlayer, int lootingModifier);

    @Redirect(method = "entityLivingOnDeath", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/src/EntityLivingBase;dropFewItems(ZI)V"))
    private void harvestAnimalsWithScythe(EntityLivingBase entity, boolean killedByPlayer, int lootingModifier, DamageSource source) {
        if (entity instanceof EntityAnimal && source.getEntity() instanceof EntityPlayer player
                && player.getHeldItem() != null && player.getHeldItem().getItem() instanceof ItemScythe scythe) {
            CarcassHarvesting.completeHarvest(entity, player, scythe.getHarvestKnife().getHarvestTier(), source);
        } else {
            this.dropFewItems(killedByPlayer, this.applySkillMobLootChance(lootingModifier));
        }
    }

    @Unique
    private int applySkillMobLootChance(int lootingModifier) {
        if (this.attackingPlayer != null
                && this.rand.nextFloat() < SkillHandler.getPlayerData(this.attackingPlayer).mobLootChanceBonus
                        + SkillHandler.getWorldData(this.worldObj).globalMobLootChanceBonus) {
            return lootingModifier + 1;
        }
        return lootingModifier;
    }

    @Redirect(method = "onDeathUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/EntityLivingBase;isChild()Z"))
    private boolean babyZombiesInMvDropTheirItems(EntityLivingBase e){
        if(NightmareMode.moreVariants){
            if(e instanceof EntityZombie) return false; // baby zombies drop items like adult zombies do
        }
        return e.isChild();
    }
    @Inject(method = "<init>", at = @At("TAIL"))
    private void increaseStepHeightSlightlyForAsphalt(World par1World, CallbackInfo ci){
        this.stepHeight = 0.6f;
    }
    @ModifyConstant(method = "getEyeHeight", constant = @Constant(floatValue = 0.85f))
    private float modifyWitherSkeletonSight(float constant){
        EntityLivingBase thisObj = (EntityLivingBase)(Object)this;
        if(this.worldObj == null) return constant;
        if(thisObj instanceof EntitySkeleton skeleton && skeleton.getSkeletonType().id() == 1){
            return 0.6f;
        }
        return constant;
    }
    @ModifyConstant(method = "moveEntityWithHeading", constant = @Constant(doubleValue = 0.2))
    private double modifyLadderClimbRateBasedOnLadder(double constant){
        int blockX = MathHelper.floor_double(this.posX);
        int blockY = MathHelper.floor_double(this.boundingBox.minY);
        int blockZ = MathHelper.floor_double(this.posZ);

        int blockID = this.worldObj.getBlockId(blockX, blockY, blockZ);
        if(blockID == NMBlocks.stoneLadder.blockID){
            return NMBlocks.stoneLadder.getSpeedModifier();
        } else if (blockID == NMBlocks.ironLadder.blockID){
            return NMBlocks.ironLadder.getSpeedModifier();
        }
        return constant;
    }

    @Redirect(method = "updatePotionEffects", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/World;spawnParticle(Ljava/lang/String;DDDDDD)V"))
    private void removePotionParticlesConfig(World world, String s, double d, double par2, double par4, double par6, double par8, double par10){
        if(NightmareMode.potionParticles){
            world.spawnParticle(s,d,par2,par4,par6,par8,par10);
        }
    }

    @Inject(method = "onDeath", at = @At("HEAD"), cancellable = true)
    private void manageBloodMoonKills(DamageSource source, CallbackInfo ci){
        if (!this.worldObj.isRemote && source.getEntity() instanceof EntityPlayer player
                && player.getHeldItem() != null && player.getHeldItem().getItem() instanceof ItemScythe) {
            this.scytheDeathLocationSaved = true;
            this.scytheDeathX = this.posX;
            this.scytheDeathY = this.posY;
            this.scytheDeathZ = this.posZ;
        }
        if(source.getEntity() instanceof EntityPlayer player && Objects.equals(source.damageType, "player")){
            if(NMUtils.isWearingFullBloodArmor(player)){
                int chance = NMUtils.getIsBloodMoon() ? 2 : 3;
                if(this.rand.nextInt(chance) == 0){
                    PotionEffect activeStrengthPotion = player.getActivePotionEffect(Potion.damageBoost);
                    if(activeStrengthPotion != null && activeStrengthPotion.getAmplifier() == 0){

                        if(rand.nextInt(5) == 0 && activeStrengthPotion.getDuration() <= 100){
                            this.addPotion(player,Potion.damageBoost.id, 1);
                        }

                        this.addPotion(player,Potion.regeneration.id, 0);
                    } else {
                        this.addPotion(player, Potion.damageBoost.id, 0);
                    }
                }
                player.heal(rand.nextInt(2)+1);
            }
            if(NMUtils.isHoldingBloodSword(player)){
                player.getHeldItem().setItemDamage(Math.max(player.getHeldItem().getItemDamage() - this.rand.nextInt(4) - 1, 0));
                this.mendTools(player);
                if (this.rand.nextInt(24) == 0) {
                    this.dropItem(NMItems.bloodOrb.itemID,1);
                }
                this.increaseArmorDurabilityRandomly(player);
            }
        }
        EntityLivingBase thisObj = (EntityLivingBase)(Object)this;
        if (NMUtils.canBecomeCarcass(thisObj) && NMUtils.isDamageSourceAllowedToCreateCarcass(thisObj, source)) {
            if (!this.worldObj.isRemote && source.getEntity() instanceof EntityPlayer player) {
                SkillHandler.incrementMobKill(player, thisObj);
            }
            this.nm$becomeCarcass(source);
            ci.cancel();
        }
    }

    @Inject(method = "onDeath", at = @At("HEAD"))
    private void dropOuterOverworldMaterials(DamageSource source, CallbackInfo ci) {
        if (this.worldObj.isRemote) return;
        EntityLivingBase entity = (EntityLivingBase)(Object)this;
        OverworldTierHelper.Region current = this.dimension == 0
                ? OverworldTierHelper.getRegion(this.worldObj, this.posX, this.posZ) : OverworldTierHelper.Region.INNER;
        if (entity instanceof EntityAngelSquid || entity instanceof EntityAngelGhast || entity instanceof EntityAngelDragon) {
            if (entity instanceof EntityAngelSquid) this.dropLateMaterial(ItemLateGameMaterial.LUMINOUS_INK_SAC, 1, 2);
            else if (entity instanceof EntityAngelGhast) this.dropLateMaterial(ItemLateGameMaterial.HALO_TEAR, 1, 1);
            else if (entity instanceof EntityAngelDragon) this.dropLateMaterial(ItemLateGameMaterial.ANGEL_BREATH, 2, 3);
            else return;
            this.entityDropItem(new ItemStack(NMItems.aetherChunk, 1 + this.rand.nextInt(3)), 0.0F);
            return;
        }
        boolean deadzoneOrigin = current == OverworldTierHelper.Region.DEADZONE
                || entity instanceof PhaseTransitEntity transit
                && transit.nightmareMode$getPhaseOrigin() == OverworldTierHelper.Region.DEADZONE.ordinal();
        int material = -1;
        if (entity instanceof EntityShadowZombie) material = ItemLateGameMaterial.SHADOW_DUST;
        else if (entity instanceof EntityEnderSkeleton) material = ItemLateGameMaterial.ENDER_BONE;
        else if (entity instanceof EntityWitherSkeletonOuter) material = ItemLateGameMaterial.VERTEBRAE;
        else if (entity instanceof EntityBlackWidowSpider) material = ItemLateGameMaterial.BLACKWIDOW_GLAND;
        else if (entity instanceof EntityVoidCreeper) material = ItemLateGameMaterial.VOID_POWDER;
        else if (deadzoneOrigin && entity.getClass() == EntityEnderman.class) material = ItemLateGameMaterial.DISPLACED_PEARL;
        else if (deadzoneOrigin && entity.getClass() == EntityGhast.class) material = ItemLateGameMaterial.DEADZONE_TEAR;
        else if (entity instanceof EntityFireSpider) material = ItemLateGameMaterial.CHARRED_STRING;
        else if (entity instanceof EntityInfernoSkeleton) material = ItemLateGameMaterial.CINDER_BONE;
        else if (entity instanceof EntityMummyZombie) material = ItemLateGameMaterial.DESICCATED_FLESH;
        else if (entity instanceof EntityAcidGhast) material = ItemLateGameMaterial.CAUSTIC_TEAR;
        else if (entity instanceof EntityAcidSquid) material = ItemLateGameMaterial.ACID_INK_SAC;
        else if (entity instanceof EntityIceSkeletonOuter) material = ItemLateGameMaterial.FROZEN_BONE;
        else if (entity instanceof EntityIceZombie) material = ItemLateGameMaterial.FROZEN_FLESH;
        if (entity instanceof EntityIceGolem) this.dropLateMaterial(ItemLateGameMaterial.CRYOLITE_CHUNK, 2, 5);
        else if (material >= 0) this.dropLateMaterial(material, 1, 2);
    }

    @Unique
    private void dropLateMaterial(int metadata, int minimum, int randomExtra) {
        this.entityDropItem(new ItemStack(NMItems.lateGameMaterial, minimum + this.rand.nextInt(randomExtra + 1), metadata), 0.0F);
    }

    @Inject(method = "entityInit", at = @At("TAIL"))
    private void addCarcassWatchers(CallbackInfo ci) {
        if (NMUtils.canBecomeCarcass((EntityLivingBase)(Object)this)) {
            this.dataWatcher.addObject(CARCASS_WATCHER_ID, (byte)0);
            this.dataWatcher.addObject(HARVESTER_WATCHER_ID, -1);
            this.dataWatcher.addObject(HARVEST_PROGRESS_WATCHER_ID, 0);
        }
    }

    @Inject(method = "onUpdate", at = @At("TAIL"))
    private void tickAnimalCarcass(CallbackInfo ci) {
        this.nm$tickCarcass();
    }

    @Inject(method = "onUpdate", at = @At("TAIL"))
    private void applyOuterDistanceScaling(CallbackInfo ci) {
        if ((Object)this instanceof EntityPlayer || this.worldObj == null || this.worldObj.isRemote
                || this.worldObj.provider.dimensionId != 0 || !this.isEntityAlive()
                || (this.ticksExisted + this.entityId) % 100 != 0) return;

        double progress = OverworldTierHelper.getMobScalingProgress(this.worldObj, this.posX, this.posZ);
        float oldMax = this.getMaxHealth();
        float healthRatio = oldMax <= 0.0F ? 1.0F : this.getHealth() / oldMax;

        applyMultiplicativeModifier(SharedMonsterAttributes.maxHealth, OUTER_HEALTH,
                BalanceProfile.isCombatEasy() && !((Object)this instanceof IBossDisplayData) ? 1.0D : 1.0D + progress * 2.5D, Double.MAX_VALUE);
        applyMultiplicativeModifier(SharedMonsterAttributes.movementSpeed, OUTER_SPEED,
                1.0D + 0.75D * (1.0D - Math.exp(-3.0D * progress)), 0.6D);
        applyMultiplicativeModifier(SharedMonsterAttributes.attackDamage, OUTER_DAMAGE,
                1.0D + 0.75D * (1.0D - Math.exp(-4.0D * progress)), Double.MAX_VALUE);
        applyMultiplicativeModifier(SharedMonsterAttributes.followRange, OUTER_FOLLOW,
                1.0D + progress * 1.5D, 48.0D);
        applyAdditiveModifier(SharedMonsterAttributes.knockbackResistance, OUTER_KNOCKBACK,
                Math.min(0.45D, progress * 0.45D));

        if (Math.abs(this.getMaxHealth() - oldMax) > 0.01F) {
            this.setHealth(Math.min(this.getMaxHealth(), Math.max(1.0F, this.getMaxHealth() * healthRatio)));
        }
    }

    @Inject(method = "getTotalArmorValue", at = @At("RETURN"), cancellable = true)
    private void addOuterDistanceArmor(CallbackInfoReturnable<Integer> cir) {
        if ((Object)this instanceof EntityPlayer || this.worldObj == null || this.worldObj.provider.dimensionId != 0) return;
        int bonus = (int)Math.floor(OverworldTierHelper.getMobScalingProgress(this.worldObj, this.posX, this.posZ) * 10.0D);
        if (bonus > 0) cir.setReturnValue(Math.min(20, cir.getReturnValue() + bonus));
    }

    @Unique
    private void applyMultiplicativeModifier(Attribute attribute, UUID id, double multiplier, double hardCap) {
        AttributeInstance instance = this.getEntityAttribute(attribute);
        if (instance == null) return;
        AttributeModifier existing = instance.getModifier(id);
        if (existing != null) instance.removeModifier(existing);
        if (multiplier <= 1.0D) return;
        double current = instance.getAttributeValue();
        if (current <= 0.0D) return;
        double desired = Math.min(hardCap, current * multiplier);
        double amount = desired / current - 1.0D;
        if (Math.abs(amount) > 0.000001D) {
            instance.applyModifier(new AttributeModifier(id, "outer distance scaling", amount, 2).setSaved(false));
        }
    }

    @Unique
    private void applyAdditiveModifier(Attribute attribute, UUID id, double amount) {
        AttributeInstance instance = this.getEntityAttribute(attribute);
        if (instance == null) return;
        AttributeModifier existing = instance.getModifier(id);
        if (existing != null) instance.removeModifier(existing);
        if (amount > 0.0D) instance.applyModifier(new AttributeModifier(id, "outer distance scaling", amount, 0).setSaved(false));
    }

    @Inject(method = "moveEntityWithHeading", at = @At("HEAD"), cancellable = true)
    private void preventCarcassMovement(float strafe, float forward, CallbackInfo ci) {
        if (this.nm$isCarcass()) {
            this.motionX = 0.0D;
            this.motionY = 0.0D;
            this.motionZ = 0.0D;
            ci.cancel();
        }
    }

    @Inject(method = "writeEntityToNBT", at = @At("TAIL"))
    private void writeCarcassData(NBTTagCompound tag, CallbackInfo ci) {
        this.nm$writeCarcassToNBT(tag);
    }

    @Inject(method = "readEntityFromNBT", at = @At("TAIL"))
    private void readCarcassData(NBTTagCompound tag, CallbackInfo ci) {
        this.nm$readCarcassFromNBT(tag);
    }

    @Inject(method = "handleHealthUpdate", at = @At("HEAD"), cancellable = true)
    private void handleCarcassPoof(byte state, CallbackInfo ci) {
        if (state == 3 && this.nm$isCarcass()) {
            ci.cancel();
        } else if (state == 30 && this.nm$isCarcass()) {
            this.nm$spawnCarcassPoof();
            ci.cancel();
        }
    }

    @Inject(method = "attackEntityFrom", at = @At("HEAD"), cancellable = true)
    private void preventCarcassDamage(DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        if (this.nm$isCarcass()) {
            cir.setReturnValue(false);
        }
    }

    @Redirect(method = "attackEntityFrom", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/EntityLivingBase;knockBack(Lnet/minecraft/src/Entity;FDD)V"))
    private void suppressWeaponKnockback(EntityLivingBase target, Entity attacker, float damage, double x, double z) {
        if (!MeleeKnockback.isPreventedBy(attacker)) {
            target.knockBack(attacker, damage, x, z);
        }
    }

    @ModifyConstant(method = "attackEntityFrom", constant = @Constant(floatValue = 1.0F))
    private float allowMinimumDamageKnockback(float threshold) {
        return 0.0F;
    }

    @Redirect(method = "knockBack", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/EntityLivingBase;knockbackMagnitude()F"))
    private float scaleDamageKnockback(EntityLivingBase target, Entity attacker, float damage, double x, double z) {
        return target.knockbackMagnitude() * MeleeKnockback.getScale(damage, attacker);
    }

    @Inject(method = "isEntityAlive", at = @At("HEAD"), cancellable = true)
    private void reportCarcassAsDead(CallbackInfoReturnable<Boolean> cir) {
        if (this.nm$isCarcass()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "canBeCollidedWith", at = @At("HEAD"), cancellable = true)
    private void preventProjectileCollisionWithCarcass(CallbackInfoReturnable<Boolean> cir) {
        if (this.nm$isCarcass()) {
            cir.setReturnValue(false);
        }
    }

    @Override
    public boolean nm$isCarcass() {
        EntityLivingBase self = (EntityLivingBase)(Object)this;
        return NMUtils.canBecomeCarcass(self)
                && this.dataWatcher.getWatchableObjectByte(CARCASS_WATCHER_ID) != 0;
    }

    @Redirect(method = "onDeathUpdate", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/src/World;spawnEntityInWorld(Lnet/minecraft/src/Entity;)Z"))
    private boolean spawnExperienceAtScytheDeathLocation(World world, Entity entity) {
        if (this.scytheDeathLocationSaved && entity instanceof EntityXPOrb) {
            entity.setPosition(this.scytheDeathX, this.scytheDeathY, this.scytheDeathZ);
        }
        return world.spawnEntityInWorld(entity);
    }

    @Override
    public boolean isBurning() {
        return !this.nm$isCarcass() && super.isBurning();
    }

    @Override
    public int nm$getHarvesterId() {
        return this.nm$isCarcass() ? this.dataWatcher.getWatchableObjectInt(HARVESTER_WATCHER_ID) : -1;
    }

    @Override
    public int nm$getHarvestProgress() {
        return this.nm$isCarcass() ? this.dataWatcher.getWatchableObjectInt(HARVEST_PROGRESS_WATCHER_ID) : 0;
    }

    @Override
    public void nm$becomeCarcass(DamageSource source) {
        EntityLivingBase self = (EntityLivingBase)(Object)this;
        if (this.nm$isCarcass() || !NMUtils.canBecomeCarcass(self)) {
            return;
        }

        // Dismount before changing any carcass state. In particular, a headcrab
        // may cause this transition from inside its own damage update.
        if (this.riddenByEntity != null) {
            this.riddenByEntity.mountEntity(null);
        }
        if (this.ridingEntity != null) {
            this.mountEntity(null);
        }

        self.setHealth(1.0F);
        this.dataWatcher.updateObject(CARCASS_WATCHER_ID, (byte)1);
        this.extinguish();
        this.dataWatcher.updateObject(HARVESTER_WATCHER_ID, -1);
        this.dataWatcher.updateObject(HARVEST_PROGRESS_WATCHER_ID, 0);
        this.carcassDamageSource = source;
        this.carcassAge = 0;
        self.deathTime = 20;
        this.carcassX = this.posX;
        this.carcassY = this.posY;
        this.carcassZ = this.posZ;
        this.carcassPositionInitialized = true;
        this.motionX = 0.0D;
        this.motionY = 0.0D;
        this.motionZ = 0.0D;
        self.limbSwing = 0.0F;
        self.limbSwingAmount = 0.0F;
        self.prevLimbSwingAmount = 0.0F;

        if (!this.worldObj.isRemote) {
            String deathSound = this.getDeathSound();
            if (deathSound != null) {
                this.worldObj.playSoundAtEntity(this, deathSound, this.getSoundVolume(), 1.45F);
            }
        }
    }

    @Override
    public void nm$continueHarvest(EntityPlayer player) {
        if (this.worldObj.isRemote || !this.nm$isCarcass() || player == null
                || player.getDistanceSqToEntity(this) > 25.0D) {
            return;
        }

        int harvesterId = this.nm$getHarvesterId();
        if (harvesterId == -1) {
            ItemStack held = player.getHeldItem();
            if (!CarcassHarvesting.isValidTool(held)) {
                return;
            }

            this.harvestTier = CarcassHarvesting.getHarvestTier(held);
            this.harvestRequiredTicks = CarcassHarvesting.getProcessingTicks(player, held);
            this.harvestToolItemId = held == null ? -1 : held.itemID;
            this.harvestTicks = 0;
            this.harvestStartX = player.posX;
            this.harvestStartY = player.posY;
            this.harvestStartZ = player.posZ;
            this.dataWatcher.updateObject(HARVESTER_WATCHER_ID, player.entityId);
            this.dataWatcher.updateObject(HARVEST_PROGRESS_WATCHER_ID, 0);
        } else if (harvesterId != player.entityId) {
            return;
        }

        this.lastHarvestHeartbeat = this.carcassAge;
    }

    @Override
    public void nm$cancelHarvest(EntityPlayer player) {
        if (!this.worldObj.isRemote && player != null && this.nm$getHarvesterId() == player.entityId) {
            this.nm$resetHarvest();
        }
    }

    @Override
    public void nm$tickCarcass() {
        if (!this.nm$isCarcass()) {
            return;
        }

        this.extinguish();

        EntityLivingBase self = (EntityLivingBase)(Object)this;
        if (!this.carcassPositionInitialized) {
            this.carcassX = this.posX;
            this.carcassY = this.posY;
            this.carcassZ = this.posZ;
            this.carcassPositionInitialized = true;
        }

        self.deathTime = 20;
        this.motionX = 0.0D;
        this.motionZ = 0.0D;
        self.limbSwing = 0.0F;
        self.limbSwingAmount = 0.0F;
        self.prevLimbSwingAmount = 0.0F;
        this.setPosition(this.carcassX, this.posY, this.carcassZ);
        this.nm$applyCarcassGravity();
        this.carcassY = this.posY;

        if (this.worldObj.isRemote) {
            return;
        }

        ++this.carcassAge;
        if (this.carcassAge % 40 == 0 && !(self instanceof EntityGhast)) {
            String deathSound = this.getHurtSound();
            if (deathSound != null) {
                this.worldObj.playSoundAtEntity(this, deathSound, this.getSoundVolume(), 1.6F + this.rand.nextFloat() * 0.2F);
            }
        }

        if (this.carcassAge >= CARCASS_LIFETIME) {
            ChunkPollutionManager.pollute(this.worldObj, MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ), 15.0F);
            this.nm$spawnCarcassPoof();
            this.setDead();
            return;
        }

        int harvesterId = this.nm$getHarvesterId();
        if (harvesterId == -1) {
            return;
        }

        Entity entity = this.worldObj.getEntityByID(harvesterId);
        if (!(entity instanceof EntityPlayer player)
                || this.carcassAge - this.lastHarvestHeartbeat > 10
                || player.getDistanceSqToEntity(this) > 25.0D
                || this.nm$playerMoved(player)
                || !this.nm$isHoldingStartedTool(player)) {
            this.nm$resetHarvest();
            return;
        }

        ++this.harvestTicks;
        int progress = Math.min(1000, this.harvestTicks * 1000 / this.harvestRequiredTicks);
        if (progress != this.nm$getHarvestProgress()) {
            this.dataWatcher.updateObject(HARVEST_PROGRESS_WATCHER_ID, progress);
        }

        if (this.harvestTicks >= this.harvestRequiredTicks) {
            DamageSource source = this.carcassDamageSource == null ? DamageSource.generic : this.carcassDamageSource;
            CarcassHarvesting.completeHarvest(self, player, this.harvestTier, source);
            int experience = Math.max(1, this.getExperiencePoints(player));
            while (experience > 0) {
                int orbValue = EntityXPOrb.getXPSplit(experience);
                this.worldObj.spawnEntityInWorld(new EntityXPOrb(this.worldObj, this.posX, this.posY, this.posZ, orbValue));
                experience -= orbValue;
            }
            this.nm$spawnCarcassPoof();
            this.setDead();
        }
    }

    @Override
    public void nm$writeCarcassToNBT(NBTTagCompound tag) {
        if (!NMUtils.canBecomeCarcass((EntityLivingBase)(Object)this)) {
            return;
        }
        tag.setBoolean("nmCarcass", this.nm$isCarcass());
        tag.setInteger("nmCarcassAge", this.carcassAge);
    }

    @Override
    public void nm$readCarcassFromNBT(NBTTagCompound tag) {
        EntityLivingBase self = (EntityLivingBase)(Object)this;
        if (!NMUtils.canBecomeCarcass(self) || !tag.getBoolean("nmCarcass")) {
            return;
        }
        this.dataWatcher.updateObject(CARCASS_WATCHER_ID, (byte)1);
        this.dataWatcher.updateObject(HARVESTER_WATCHER_ID, -1);
        this.dataWatcher.updateObject(HARVEST_PROGRESS_WATCHER_ID, 0);
        this.carcassAge = tag.getInteger("nmCarcassAge");
        this.extinguish();
        this.carcassDamageSource = DamageSource.generic;
        self.deathTime = 20;
        self.setHealth(1.0F);
        this.carcassX = this.posX;
        this.carcassY = this.posY;
        this.carcassZ = this.posZ;
        this.carcassPositionInitialized = true;
    }

    @Override
    public void nm$spawnCarcassPoof() {
        if (!this.worldObj.isRemote) {
            this.worldObj.setEntityState(this, (byte)30);
            return;
        }
        for (int i = 0; i < 20; ++i) {
            double x = this.posX + (this.rand.nextDouble() - 0.5D) * this.width;
            double y = this.posY + this.rand.nextDouble() * this.height;
            double z = this.posZ + (this.rand.nextDouble() - 0.5D) * this.width;
            this.worldObj.spawnParticle("explode", x, y, z, 0.0D, 0.03D, 0.0D);
        }
    }

    @Unique
    private void nm$applyCarcassGravity() {
        if (this.onGround) {
            this.motionY = -0.08D;
        } else {
            this.motionY -= 0.08D;
        }
        this.moveEntity(0.0D, this.motionY, 0.0D);
        if (this.onGround) {
            this.motionY = 0.0D;
        } else {
            this.motionY *= 0.98D;
        }
    }

    @Unique
    private boolean nm$playerMoved(EntityPlayer player) {
        double x = player.posX - this.harvestStartX;
        double y = player.posY - this.harvestStartY;
        double z = player.posZ - this.harvestStartZ;
        return x * x + y * y + z * z > 0.0025D;
    }

    @Unique
    private boolean nm$isHoldingStartedTool(EntityPlayer player) {
        ItemStack held = player.getHeldItem();
        if (this.harvestToolItemId == -1) {
            return held == null;
        }
        ItemKnife knife = ItemKnife.fromStack(held);
        return held != null && held.itemID == this.harvestToolItemId
                && knife != null && knife.getHarvestTier() == this.harvestTier;
    }

    @Unique
    private void nm$resetHarvest() {
        this.harvestTicks = 0;
        this.harvestRequiredTicks = 0;
        this.harvestTier = ItemKnife.TIER_FISTS;
        this.harvestToolItemId = -1;
        this.dataWatcher.updateObject(HARVESTER_WATCHER_ID, -1);
        this.dataWatcher.updateObject(HARVEST_PROGRESS_WATCHER_ID, 0);
    }

    @Unique private void increaseArmorDurabilityRandomly(EntityLivingBase player){
        int j = rand.nextInt(5);
        for (int a = 0; a < 2; a++) {
            int i = rand.nextInt(4) + 1;
            if(player.getCurrentItemOrArmor(i) == null) continue;
            player.getCurrentItemOrArmor(i).setItemDamage(Math.max(player.getCurrentItemOrArmor(i).getItemDamage() - j,0));
        }
    }


    @Unique private void addPotion(EntityLivingBase entity, int potionID, int amp){
        entity.addPotionEffect(new PotionEffect(potionID, 100, amp));
    }
    @Unique private void mendTools(EntityPlayer player){
        for(ItemStack stack : player.inventory.mainInventory){
            if (stack == null) continue;
            if (stack.getMaxStackSize() != 1) continue;
            if(NMUtils.bloodTools.contains(stack.itemID)){
                if(rand.nextInt(4) == 0) continue;
                this.increaseDurabilityIfPossible(stack);
            }
        }
    }

    @Unique private void increaseDurabilityIfPossible(ItemStack stack){
        int i = rand.nextInt(4) + 1;
        stack.setItemDamage(Math.max(stack.getItemDamage() - i,0));
    }



}
