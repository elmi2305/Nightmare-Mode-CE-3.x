package com.itlesports.nightmaremode.mixin.entity;

import com.itlesports.nightmaremode.world.BalanceProfile;

import btw.block.BTWBlocks;
import btw.community.nightmaremode.NightmareMode;
import btw.entity.attribute.BTWAttributes;
import btw.entity.mob.JungleSpiderEntity;
import btw.entity.mob.behavior.ZombieBreakBarricadeBehavior;
import btw.entity.mob.behavior.ZombieBreakBarricadeBehaviorHostile;
import btw.item.BTWItems;
import com.itlesports.nightmaremode.AITasks.EntityAILunge;
import com.itlesports.nightmaremode.entity.variants.*;
import com.itlesports.nightmaremode.util.elements.NMDifficultyParam;
import com.itlesports.nightmaremode.util.NMUtils;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.util.elements.NMEvents;
import com.itlesports.nightmaremode.util.interfaces.EntityZombieExt;
import com.itlesports.nightmaremode.util.interfaces.ZombieSkeletonExt;
import net.minecraft.src.*;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

import static com.itlesports.nightmaremode.util.NMFields.HARDMODE;
import static com.itlesports.nightmaremode.util.NMFields.POSTWITHER;

@Mixin(EntityZombie.class)
public abstract class EntityZombieMixin extends EntityMob implements EntityZombieExt {

    @Shadow public abstract boolean isVillager();
    @Shadow public abstract boolean isChild();
    @Shadow public abstract void setChild(boolean par1);

    public EntityZombieMixin(World par1World) {
        super(par1World);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void seekAnimalCarcasses(World world, CallbackInfo ci) {
        if (BalanceProfile.isCombatEasy() && !((Object)this instanceof EntityBloodZombie)) {
            this.tasks.removeAllTasksOfClass(ZombieBreakBarricadeBehaviorHostile.class);
            this.tasks.removeAllTasksOfClass(ZombieBreakBarricadeBehavior.class);
            this.getNavigator().setBreakDoors(false);
        }
        this.tasks.addTask(4, new com.itlesports.nightmaremode.AITasks.EntityAIHarvestCarcass((EntityZombie)(Object)this));
    }

    @Inject(method = "onUpdate", at = @At("HEAD"), cancellable = true)
    private void tickZombieCarcass(CallbackInfo ci) {
        if ((Object)this instanceof com.itlesports.nightmaremode.util.interfaces.CarcassAnimal carcass && carcass.nm$isCarcass()) {
            carcass.nm$tickCarcass();
            ci.cancel();
        }
    }



    @ModifyVariable(method = "setChild", at = @At("HEAD"), argsOnly = true)
    private boolean preventEasyBabyZombies(boolean child) {
        return !BalanceProfile.isCombatEasy() && child;
    }

    @Unique private int lungedAgo;

    @Override
    public int nightmareMode$getLungedAgo() {
        return lungedAgo;
    }

    @Override
    public void nightmareMode$setLungedAgo(int lungedAgo) {
        this.lungedAgo = lungedAgo;
    }

    @Unique private int timeSpentBreaking;

    @Override
    public int nightmareMode$getTimeSpentBreaking() {
        return this.timeSpentBreaking;
    }

    @Override
    public void nightmareMode$setTimeSpentBreaking(int timeSpentBreaking) {
        this.timeSpentBreaking = timeSpentBreaking;
    }

    @Inject(method = "onSpawnWithEgg", at = @At("TAIL"))
    private void setBaby(EntityLivingData data, CallbackInfoReturnable<EntityLivingData> cir){
        EntityZombie thisObj =(EntityZombie)(Object)this;

        boolean willBeBaby = !BalanceProfile.isCombatEasy() && this.rand.nextInt(32) == 0 && !(thisObj instanceof EntityCinderPigman || thisObj instanceof EntityDeadzonePigman);
        if ((willBeBaby || this.isChild()) && !this.worldObj.isRemote) {
            this.setChild(true);
            this.clearBabyEquipment();
            this.setSize(this.width, 1.0f);
            return;
        }

        if(NMEvents.SimpleEvent.SPIDER_RAIN.isActive()){
            if(this.rand.nextInt(3) != 0){
                EntitySpider spider = NMUtils.getSpiderToInitialize(this.worldObj,this);
                this.setDead();
                this.worldObj.spawnEntityInWorld(spider);
            }
        }
        else if(NMEvents.SimpleEvent.HELL.isActive()){
            if(NMUtils.initializeAndSummonHellMob(this.worldObj,this)){
                this.setDead();
            }
        }
    }


    @Unique public boolean onKilledBySun(DamageSource source) {
        if (!this.worldObj.isRemote) {
            final int SKULL_SLOT = 4;

            double niteMultiplier = NMUtils.getNiteMultiplier();
            float witherSkeletonChanceModifier = this.worldObj.getDifficultyParameter(NMDifficultyParam.ShouldMobsBeBuffed.class)
                    ? 0f
                    : (float) (0.2f * niteMultiplier);

            boolean isEclipse = NMUtils.getIsMobEclipsed(this);
            int progress = NMUtils.getWorldProgress();

            if (this.rand.nextInt((this.worldObj.getDifficultyParameter(NMDifficultyParam.ShouldMobsBeBuffed.class)
                    ? 2
                    : 6)) < 2 - niteMultiplier) {
                EntitySkeleton skeleton = new EntitySkeleton(this.worldObj);
                ((ZombieSkeletonExt) skeleton).nm$setZombieRemains(true);
                skeleton.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rotationYaw, this.rotationPitch);

                copyZombieEquipment(skeleton, true);
                skeleton.getEntityAttribute(SharedMonsterAttributes.followRange).setAttribute(30d);

                if (this.getAttackTarget() != null) {
                    skeleton.setAttackTarget(this.getAttackTarget());
                    skeleton.entityToAttack = this.getEntityToAttack();
                }

                // Set random equipment
                if (skeleton.getCurrentItemOrArmor(SKULL_SLOT) == null && this.worldObj.getDifficultyParameter(NMDifficultyParam.ShouldMobsBeBuffed.class)) {
                    if (rand.nextInt(Math.max((int) (25 / niteMultiplier), 1)) == 0) {
                        skeleton.setCurrentItemOrArmor(0, new ItemStack(BTWItems.boneClub));
                    }
                }

                // Set random skull equipment
                if (skeleton.getCurrentItemOrArmor(SKULL_SLOT) == null) {
                    if (rand.nextInt(Math.max((int) (10 / niteMultiplier), 1)) == 0) {
                        ItemStack var2 = new ItemStack(Item.skull, 1, 2);
                        skeleton.setCurrentItemOrArmor(SKULL_SLOT, var2);
                    }
                }

                // Set skeleton type based on progress and areMobsEvolved
                if (progress >= 1 || NightmareMode.evolvedMobs && rand.nextFloat() <= (0.3 - witherSkeletonChanceModifier)) {
                    skeleton.setSkeletonType(1);
                }

                // Set random skeleton type for eclipse
                if (isEclipse) {
                    skeleton.setSkeletonType(this.rand.nextInt(5));
                }

                finalizeZombieSkeleton(skeleton);
                this.worldObj.spawnEntityInWorld(skeleton);
                dropZombieTransformationLoot(source);
                this.setDead();
                return true;
            }
        }
        return false;
    }


    @Unique private boolean canEntitySeeSun(){
        if(this.worldObj.isDaytime() && !this.worldObj.isRainingAtPos((int)this.posX, (int)this.posY, (int)this.posZ) && !this.isChild() && !this.inWater){
            boolean canSeeSky = this.worldObj.canBlockSeeTheSky(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY + (double) this.getEyeHeight() + 0.5f), MathHelper.floor_double(this.posZ));
            return this.worldObj.getDifficultyParameter(NMDifficultyParam.ShouldMobsBeBuffed.class) ? canSeeSky : canSeeSky && this.rand.nextBoolean();
        }
        return false;
    }

    @Inject(method = "attackEntityFrom", at = @At("HEAD"), cancellable = true)
    private void transformIntoSkeletonOnFireDeath(DamageSource par1DamageSource, float par2, CallbackInfoReturnable<Boolean> cir){
        if (!this.isEntityInvulnerable() && !this.isVillager() && this.getHealth() <= par2) {
            if (canEntitySeeSun()) {
                boolean shouldBurn =
                        !isCrystalHead(this) &&
                                !this.isImmuneToFire &&
                                this.getCurrentItemOrArmor(4) == null &&
                                !this.isInWater();

                if (shouldBurn) {
                    if (this.onKilledBySun(par1DamageSource)) {
                        cir.setReturnValue(true);
                    }
                }
            } else if(NMUtils.getIsMobEclipsed(this) && !this.worldObj.isRemote && this.isValidForEventLoot){
                summonSilverfish(this);
            } else if((par1DamageSource == DamageSource.drown || par1DamageSource == DamageSource.lava)
                    && !this.worldObj.isRemote && this.rand.nextInt(4) == 0){
                this.transformToVariant(par1DamageSource);
                cir.setReturnValue(true);
            }
        }
    }
    @Unique private void transformToVariant(DamageSource source){
        EntitySkeleton skeleton;
        if (source == DamageSource.lava) {
            skeleton = new EntitySkeletonMelted(this.worldObj);
            for (int i = 0; i < 10; i++) {
                double offsetX = (this.rand.nextDouble() - 0.5D) * 2.5D;
                double offsetY = this.rand.nextDouble() * this.height * 1.5D;
                double offsetZ = (this.rand.nextDouble() - 0.5D) * 2.5D;

                this.worldObj.playAuxSFX(2278, (int) (this.posX + offsetX), (int) (this.posY + offsetY), (int) (this.posZ + offsetZ), 0);
            }
        } else{
            skeleton = new EntitySkeletonDrowned(this.worldObj);
        }

        ((ZombieSkeletonExt) skeleton).nm$setZombieRemains(true);
        skeleton.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rotationYaw, this.rotationPitch);
        copyZombieEquipment(skeleton, true);
        finalizeZombieSkeleton(skeleton);
        skeleton.getEntityAttribute(SharedMonsterAttributes.followRange).setAttribute(30d);

        if (this.hasAttackTarget()) {
            skeleton.setAttackTarget(this.getAttackTarget());
            skeleton.entityToAttack = this.getEntityToAttack();
        }
        if (!this.worldObj.isRemote) {
            this.worldObj.spawnEntityInWorld(skeleton);
        }
        dropZombieTransformationLoot(source);
        this.setDead();
    }

    @Unique private void dropZombieTransformationLoot(DamageSource source) {
        if (this.worldObj.isRemote) return;
        if (source.getEntity() instanceof EntityPlayer player) {
            this.attackingPlayer = player;
            this.recentlyHit = 100;
        }
        int experience = !this.isChild() ? this.getExperiencePoints(this.attackingPlayer) : 0;
        this.entityLivingOnDeath(source);
        if (experience <= 0) return;
        if (this.recentlyHit > 0 && this.worldObj.getGameRules().getGameRuleBooleanValue("doMobLoot")) {
            while (experience > 0) {
                int split = EntityXPOrb.getXPSplit(experience);
                this.worldObj.spawnEntityInWorld(new EntityXPOrb(this.worldObj, this.posX, this.posY, this.posZ, split));
                experience -= split;
            }
        } else {
            this.worldObj.spawnEntityInWorld(new EntityXPOrb(this.worldObj, this.posX, this.posY, this.posZ, experience, true));
        }
    }

    @Unique private void copyZombieEquipment(EntitySkeleton skeleton, boolean suppressDrops) {
        for (int i = 0; i < 5; i++) {
            ItemStack equipment = this.getCurrentItemOrArmor(i);
            if (i == 0 && equipment != null && equipment.itemID == Item.bow.itemID) {
                equipment = null;
            }
            skeleton.setCurrentItemOrArmor(i, equipment == null ? null : equipment.copy());
            skeleton.setEquipmentDropChance(i, suppressDrops ? -1f : this.equipmentDropChances[i]);
        }
    }

    @Unique private void finalizeZombieSkeleton(EntitySkeleton skeleton) {
        ItemStack held = skeleton.getHeldItem();
        if (held != null && held.itemID == Item.bow.itemID) {
            skeleton.setCurrentItemOrArmor(0, null);
        }
        skeleton.setHealth(Math.max(1f, skeleton.getMaxHealth() * 0.5f));
        skeleton.setCombatTask();
    }

    @Unique private static void summonSilverfish(EntityMob zombie){
        if (!(zombie instanceof EntityPigZombie) && !(zombie instanceof EntityShadowZombie)) {
            int i = zombie.rand.nextInt(5)+1;
            while(i > 0){
                if(i >= 2 && zombie.rand.nextBoolean()){
                    JungleSpiderEntity spider = new JungleSpiderEntity(zombie.worldObj);
                    spider.copyLocationAndAnglesFrom(zombie);
                    zombie.worldObj.spawnEntityInWorld(spider);
                    i -= 2;
                } else{
                    EntitySilverfish fish = new EntitySilverfish(zombie.worldObj);
                    fish.setLocationAndAngles(zombie.posX,zombie.posY,zombie.posZ, zombie.rand.nextFloat()*90, zombie.rotationPitch);
                    fish.copyLocationAndAnglesFrom(zombie);
                    zombie.worldObj.spawnEntityInWorld(fish);
                    i--;
                }
            }
            zombie.onDeath(DamageSource.generic);
            zombie.setDead();
        }
    }

    @Inject(method = "checkForLooseFood", at = @At("HEAD"), cancellable = true)
    private void cancelIfBloodZombie(CallbackInfo ci){
        EntityZombie thisObj =(EntityZombie)(Object)this;
        if(thisObj instanceof EntityBloodZombie) ci.cancel();
    }

    @Inject(method = "attackEntityAsMob", at = @At("HEAD"))
    private void manageEclipseAttack(Entity attackedEntity, CallbackInfoReturnable<Boolean> cir){
        if ((Object) this instanceof com.itlesports.nightmaremode.entity.variants.EntityVoidShade) return;
        if(NMUtils.getIsMobEclipsed(this)
                && (!((Object)this instanceof EntityShadowZombie) || NMUtils.getIsEclipse())){
            if(rand.nextInt(3) == 0 && attackedEntity instanceof EntityLivingBase){
                ((EntityLivingBase) attackedEntity).addPotionEffect(new PotionEffect(Potion.poison.id, 40,0));
            }
        }
    }
    @Unique private boolean isValidForEventLoot = false;
    @Inject(method = "attackEntityFrom", at = @At("HEAD"))
    private void storeLastHit(DamageSource par1DamageSource, float par2, CallbackInfoReturnable<Boolean> cir){
        this.isValidForEventLoot = par1DamageSource.getEntity() instanceof EntityPlayer;
    }

    @Override
    protected void entityLivingDropFewItems(boolean par1, int par2) {
        if (par1 && NMUtils.getIsMobEclipsed(this) && isValidForEventLoot && (NightmareMode.totalEclipse || NMUtils.getWorldProgress() > POSTWITHER)) {
            for(int i = 0; i < (par2 * 2) + 1; i++) {
                if (this.rand.nextInt(8) == 0) {
                    this.dropItem(NMItems.darksunFragment.itemID, 1);
                    if (this.rand.nextBoolean()) {
                        break;
                    }
                }
            }

            int itemID = NMItems.decayedFlesh.itemID;
            int var4 = this.rand.nextInt(3);
            if (par2 > 0) {
                var4 += this.rand.nextInt(par2 + 1);
            }
            for (int var5 = 0; var5 < var4; ++var5) {
                if(this.rand.nextInt(3) == 0) continue;
                this.dropItem(itemID, 1);
            }

        }
        int bloodOrbID = NMUtils.getIsBloodMoon() ? NMItems.bloodOrb.itemID : 0;

        if (bloodOrbID > 0 && par1 && isValidForEventLoot) {
            int dropCount = this.rand.nextInt(2); // 0 - 1
            if(((EntityZombie)(Object)this) instanceof EntityPigZombie){
                dropCount = this.rand.nextInt(6) == 0 ? 1 : 0;
            }

            if (this.isCrystalHead(this)) {
                dropCount += 3;
            } else if(this.getHeldItem() != null && (this.getHeldItem().itemID == Item.axeGold.itemID || this.getHeldItem().itemID == BTWItems.steelSword.itemID)){
                dropCount += 1;
            }

            for (int i = 0; i < dropCount; ++i) {
                this.dropItem(bloodOrbID, 1);
            }
        }
        super.entityLivingDropFewItems(par1, par2);
    }




    @Inject(method = "checkForLooseFood", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/World;playAuxSFX(IIIII)V"))
    private void healZombie(CallbackInfo ci){
        this.heal(4.0F);
        this.addPotionEffect(new PotionEffect(Potion.damageBoost.id,80,0));
        this.addPotionEffect(new PotionEffect(Potion.moveSpeed.id,160,1));
    }



    @Inject(method = "addRandomArmor", at = @At("TAIL"))
    private void manageZombieVariants(CallbackInfo ci) {
        if (this.worldObj != null && !this.isVillager() && !this.isChild()) {
            boolean wasVariantSelected = false;

            int progress = NMUtils.getWorldProgress();
            boolean isBloodMoon = NMUtils.getIsBloodMoon();
            double bloodMoonModifier = !isBloodMoon ? 1 : (NMUtils.isPreHardmodeBloodMoon() ? 0.75 : 0.5);
            boolean isHostile = this.worldObj.getDifficultyParameter(NMDifficultyParam.ShouldMobsBeBuffed.class);
            boolean isEclipse = NMUtils.getIsMobEclipsed(this);

            double niteMultiplier = NMUtils.getNiteMultiplier();

            if (!isEclipse) {
                // NON ECLIPSE
                if (rand.nextInt(Math.max(MathHelper.floor_double((isHostile ? 50 : 100) * bloodMoonModifier * (1 / niteMultiplier)), 2)) == 0) {
                    this.setCurrentItemOrArmor(0, new ItemStack(BTWItems.boneClub));
                    this.equipmentDropChances[0] = -1f;
                    this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setAttribute(Math.floor(3.0 + progress*1.5));
                    // 3.0 -> 4.0 -> 6.0 -> 7.0
                    wasVariantSelected = true;
                } else if (rand.nextInt(Math.max(MathHelper.floor_double((isHostile ? 18 : 20) * bloodMoonModifier * (1 / niteMultiplier)), 2)) == 0) {
                    this.setCurrentItemOrArmor(0, new ItemStack(BTWItems.woodenClub));
                    this.equipmentDropChances[0] = -1f;
                    this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setAttribute(2.0 + progress);
                    // 2.0 -> 3.0 -> 4.0 -> 5.0
                    wasVariantSelected = true;
                }

                if(rand.nextInt(Math.max(MathHelper.floor_double(16 * bloodMoonModifier * (1 / niteMultiplier)), 2)) == 0 && isHostile && this.posY <= 50){
                    this.setCurrentItemOrArmor(0, new ItemStack(Item.pickaxeStone));
                    this.equipmentDropChances[0] = -1f;
                    List<Integer> leatherArmor = getLeatherArmor();
                    for (int i = 1; i <= 4; i++) {
                        if(this.getCurrentItemOrArmor(i) == null){
                            this.setCurrentItemOrArmor(i, new ItemStack(leatherArmor.get(i - 1), 1 ,rand.nextInt(EnumArmorMaterial.CLOTH.getDurability(i - 1))));
                            this.equipmentDropChances[i] = -1f;
                        }
                    }
                    this.getEntityAttribute(SharedMonsterAttributes.followRange).setAttribute(28.0d);
                    this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setAttribute((2.5D + (progress > 0 ? 1.0D : 0.0D)) * niteMultiplier);
                    wasVariantSelected = true;
                }



                if (progress == HARDMODE || NightmareMode.evolvedMobs) {
                    if (rand.nextInt(Math.max(MathHelper.floor_double((isHostile ? 18 : 68) * bloodMoonModifier * (1 / niteMultiplier)), 2)) == 0) {
                        this.setCurrentItemOrArmor(0, new ItemStack(Item.axeGold));
                        this.setCurrentItemOrArmor(4, new ItemStack(Item.helmetGold));
                        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setAttribute(6.0);
                        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setAttribute((isHostile ? 0.34f : 0.29f) * ((niteMultiplier - 1) / 20 + 1));
                        this.getEntityAttribute(SharedMonsterAttributes.followRange).setAttribute(28.0d);
                    this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setAttribute((2.5D + (progress > 0 ? 1.0D : 0.0D)) * niteMultiplier);
                        this.equipmentDropChances[0] = -1f;
                        this.equipmentDropChances[4] = -1f;
                        wasVariantSelected = true;
                    }
                } else if (rand.nextInt((int) Math.max(MathHelper.floor_double ((isHostile ? 22 : 50) * bloodMoonModifier) * (1 / niteMultiplier), 2)) == 0 && (progress > 1 || NightmareMode.evolvedMobs)) {
                    this.setCurrentItemOrArmor(0, new ItemStack(Item.swordDiamond));
                    this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setAttribute(BalanceProfile.isCombatEasy() ? 24.0 : 36.0);
                    this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setAttribute(Math.floor(12.0 + (progress-2)*3) - (isHostile ? 0 : 4));
                    this.equipmentDropChances[0] = -1f;
                    // 12.0 -> 15.0
                    wasVariantSelected = true;
                }

                if(isHostile && (NMUtils.hasEmpoweredBloodMoonMobs() || NightmareMode.evolvedMobs)){
                    if(rand.nextInt((int) Math.max(50 * (1 / niteMultiplier), 2)) == 0){
                        this.setCurrentItemOrArmor(0, new ItemStack(BTWItems.steelSword));
                        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setAttribute(Math.floor(12.0 + (progress-2)*3));
                        this.equipmentDropChances[0] = -1f;
                        wasVariantSelected = true;
                    }
                    float streakModifier = 0.0f;
                    for (int i = 1; i <= 4; i++) {
                        if(this.getCurrentItemOrArmor(i) == null){ // starts at index 1, index 0 is held item
                            if(rand.nextFloat() < 0.07f + streakModifier){
                                streakModifier += 0.01f;
                                streakModifier += (float) (niteMultiplier - 1);
                                List<Integer> diamondArmorID = getDiamondArmor();
                                this.setCurrentItemOrArmor(i, new ItemStack(diamondArmorID.get(i - 1), 1, 0));
                                this.equipmentDropChances[i] = -1;
                            }
                        }
                    }
                }
                if(isHostile && !wasVariantSelected && this.getCurrentItemOrArmor(4) == null && this.rand.nextInt(24) == 0){
                    this.setCurrentItemOrArmor(4, new ItemStack(BTWBlocks.carvedPumpkin));
                    this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setAttribute(0.26f);
                    this.getEntityAttribute(BTWAttributes.armor).setAttribute(2f);
                    this.equipmentDropChances[4] = -1f;
                }
            }
            else{
                // ECLIPSE
                if (rand.nextInt((int) Math.max(8 * (1 / niteMultiplier), 2)) == 0) {
                    this.setCurrentItemOrArmor(0, new ItemStack(BTWItems.boneClub));
                    this.equipmentDropChances[0] = -1f;
                    this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setAttribute(Math.floor(3.0 + progress*1.5));
                    // 3.0 -> 4.0 -> 6.0 -> 7.0
                } else if (rand.nextInt((int) Math.max(8 * (1 / niteMultiplier), 2)) == 0) {
                    this.setCurrentItemOrArmor(0, new ItemStack(BTWItems.woodenClub));
                    this.equipmentDropChances[0] = -1f;
                    this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setAttribute(2.0 + progress);
                    // 2.0 -> 3.0 -> 4.0 -> 5.0
                }

                if(rand.nextInt((int) Math.max(8 * (1 / niteMultiplier), 2)) == 0 && isHostile){
                    if (this.posY <= 45) {
                        this.setCurrentItemOrArmor(0, new ItemStack(Item.pickaxeStone));
                        this.equipmentDropChances[0] = -1f;
                        this.getEntityAttribute(SharedMonsterAttributes.followRange).setAttribute(22.0d);
                        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setAttribute((2.5D + (progress > 0 ? 1.0D : 0.0D)) * niteMultiplier);
                    } else{
                        this.setCurrentItemOrArmor(0, new ItemStack(Item.swordStone));
                        this.equipmentDropChances[0] = -1f;
                    }
                }

                if (rand.nextInt((int) Math.max(10 * (1 / niteMultiplier), 2)) == 0) {
                    ItemStack var1 = new ItemStack(Item.axeGold);
                    ItemStack var2 = new ItemStack(Item.helmetGold);
                    this.setCurrentItemOrArmor(0, var1);
                    this.setCurrentItemOrArmor(4, var2);
                    this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setAttribute(6.0);
                    this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setAttribute(0.34f);
                    this.equipmentDropChances[0] = -1f;
                    this.equipmentDropChances[4] = -1f;
                }
            }

            // iron tool zombies have a 99% chance to spawn with a leather helmet
            if(this.getHeldItem() != null && (this.getHeldItem().itemID == Item.swordIron.itemID || this.getHeldItem().itemID == Item.shovelIron.itemID) && this.rand.nextInt(100) != 0 && this.getCurrentItemOrArmor(4) == null){
                this.setCurrentItemOrArmor(4, new ItemStack(Item.helmetLeather));
                this.equipmentDropChances[4] = -1f;
            }
        }
    }
    @Unique private static List<Integer> leatherArmorList = new ArrayList<>(4);

    @Unique private static @NotNull List<Integer> getLeatherArmor() {
        if (leatherArmorList.isEmpty()) {
            leatherArmorList.add(Item.bootsLeather.itemID);
            leatherArmorList.add(Item.legsLeather.itemID);
            leatherArmorList.add(Item.plateLeather.itemID);
            leatherArmorList.add(Item.helmetLeather.itemID);
        }
        return leatherArmorList;
    }

    @Override
    public float knockbackMagnitude() {
        return this.isWeighted() ? 0.2f : super.knockbackMagnitude();
    }

    @Inject(method = "applyEntityAttributes", at = @At("TAIL"))
    private void addAdditionalAttributes(CallbackInfo ci){
        if (this.worldObj != null) {
            int progress = 0;
            boolean isEclipse = NMUtils.getIsMobEclipsed(this);
            boolean isBloodMoon = NMUtils.getIsBloodMoon();

            try {
                progress = NMUtils.getWorldProgress();
            } catch (RuntimeException ignored) {}


            double niteMultiplier = NMUtils.getNiteMultiplier();
            this.getEntityAttribute(SharedMonsterAttributes.followRange).setAttribute(
                    NMUtils.getBalancedMobFollowRange(this.worldObj, 16.0d, progress, isBloodMoon, isEclipse));
            this.getEntityAttribute(BTWAttributes.armor).setAttribute((2.0d + progress * (isBloodMoon ? 1.5 : 1) + (isEclipse ? rand.nextInt(3)+2 : 0)) * niteMultiplier);
            double bloodMoonHealthBonus = isBloodMoon ? (NMUtils.isPreHardmodeBloodMoon() ? 1 : 4) : 0;
            this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setAttribute(BalanceProfile.isCombatEasy() ? 20 + Math.min(progress, 3) * 2 + (isEclipse ? 4 : 0) : (20 + bloodMoonHealthBonus + progress * (isBloodMoon ? 8 : 6) + (isEclipse ? 20 : 0)) * niteMultiplier);
            // 40 -> 46 -> 52 -> 58 eclipse
            // 24 -> 32 -> 40 -> 48 bm
            // 20 -> 26 -> 32 -> 38 normal
            this.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setAttribute(((double) progress / (isBloodMoon ? 5 : 10)) * niteMultiplier);

            this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setAttribute((3.0d + (progress > 0 ? 1 : 0)) * niteMultiplier);

            if(this.isChild()){
                this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setAttribute(0.34f);
            }
        }
    }

    @Inject(method = "addRandomArmor", // changes iron sword damage specifically
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/src/EntityZombie;setCurrentItemOrArmor(ILnet/minecraft/src/ItemStack;)V",
                    ordinal = 0))
    private void setDamageIfIronSword(CallbackInfo ci){
        if (this.worldObj!= null) {
            int worldProgress = NMUtils.getWorldProgress();
            double niteMultiplier = NMUtils.getNiteMultiplier();
            if(NMUtils.getIsBloodMoon()){
                this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setAttribute((Math.floor(4.0 + worldProgress * 2.5)) * niteMultiplier);
                // 4.0 -> 6.0 -> 9.0 -> 11.0
            } else {
                this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setAttribute((Math.floor(4.0 + worldProgress * 1.75)) * niteMultiplier);
                // 4.0 -> 5.0 -> 7.0 -> 9.0
            }
        }
    }
    @Inject(method = "addRandomArmor", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/EntityZombie;entityLivingAddRandomArmor()V", shift = At.Shift.AFTER), cancellable = true)
    private void avoidAddingSwordToBloodZombie(CallbackInfo ci){
        EntityZombie thisObj =(EntityZombie)(Object)this;
        if(thisObj instanceof EntityBloodZombie) {ci.cancel();}
    }

    @Inject(method = "addRandomArmor",
            at = @At("TAIL"))
    private void chanceToSpawnShadowOrCrystal(CallbackInfo ci){
        if (this.worldObj != null) {
            int chance = 60;
            if(this.worldObj.getDifficultyParameter(NMDifficultyParam.ShouldMobsBeBuffed.class)){
                chance = 32;
            }
            if(NMUtils.getIsBloodMoon()){chance /= 2;}
            if(NMUtils.getIsMobEclipsed(this)){chance /= 4;}

            int worldProgress = NMUtils.getWorldProgress();
            double niteMultiplier = NMUtils.getNiteMultiplier();

            if((worldProgress >= 2 || NightmareMode.evolvedMobs) && rand.nextInt((int) Math.max(chance * (1 / niteMultiplier), 4)) == 0){
                summonCrystalHeadAtPos();
            } else if((worldProgress >= 1 || NightmareMode.evolvedMobs) && rand.nextInt((int) Math.max(4 * (1 / niteMultiplier), 2)) == 0){
                summonShadowZombieAtPos((EntityZombie)(Object)this);
            }
        }
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void manageEclipseChance(World world, CallbackInfo ci){
        if ((Object) this instanceof com.itlesports.nightmaremode.entity.variants.EntityVoidShade) return;
        NMUtils.manageEclipseChance(this,12);
    }


    @ModifyConstant(method = "addRandomArmor",constant = @Constant(floatValue = 0.05F))
    private float modifyChanceToHaveIronTool(float constant){
        if (this.worldObj != null) {
            if((EntityZombie)(Object)this instanceof EntityShadowZombie){
                return 0;
            }
            int worldProgress = NMUtils.getWorldProgress();
            if(worldProgress ==3){return 0.3f;}
            else {
                int bloodMoonToolBonus = NMUtils.getIsBloodMoon() ? 2 : 1;
                return (float) ((0.05F + (worldProgress * (0.03 * bloodMoonToolBonus))) * NMUtils.getNiteMultiplier());
            }
        }
        return constant;
        // 0.05f -> 0.08f -> 0.11f -> 0.30f
    }
    @Inject(method = "<init>", at = @At("TAIL"))
    private void addLungeAI(World par1World, CallbackInfo ci){
        //this.targetTasks.addTask(3, new EntityAILunge(this, true));
//                this.tasks.removeAllTasksOfClass(EntityAIAttackOnCollide.class);
//        EntityZombie thisObj =(EntityZombie)(Object)this;
//
//        this.targetEntitySelector = new ZombieSecondaryTargetFilter(thisObj);
//
//        this.tasks.addTask(2, new EntityAIZombieAttack(thisObj, EntityPlayer.class, this.getAIMoveSpeed(), false));
        if(this.isChild()){
            this.tasks.removeAllTasksOfClass(ZombieBreakBarricadeBehaviorHostile.class);
            this.tasks.removeAllTasksOfClass(ZombieBreakBarricadeBehavior.class);
        }
    }

    @Inject(method = "onUpdate" ,at = @At("HEAD"))
    private void onUpdateHook(CallbackInfo ci){
        if(this.lungedAgo > 0){
            this.lungedAgo--;
        }
        if((this.ticksExisted & 3) == 0 && this.timeSpentBreaking > 0){
            this.timeSpentBreaking--;
        }
    }
    @Override
    public boolean canPickUpLoot() {
        return !this.isChild() && super.canPickUpLoot();
    }

    @Unique
    private void clearBabyEquipment() {
        this.setCurrentItemOrArmor(0, null);
        ItemStack helmet = this.getCurrentItemOrArmor(4);
        if (helmet != null && (helmet.itemID == Block.pumpkin.blockID || helmet.itemID == Block.pumpkinLantern.blockID
                || helmet.itemID == BTWBlocks.carvedPumpkin.blockID)) this.setCurrentItemOrArmor(4, null);
    }

    @Inject(method = "onLivingUpdate", at = @At("HEAD"))
    private void updateBabyZombies(CallbackInfo ci){
        if (!this.worldObj.isRemote && this.isChild()) this.clearBabyEquipment();
        if(this.worldObj.isRemote){
            if(this.isChild()){
                this.setSize(this.width, 1.0f);
            }
        }
    }
    @Inject(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/EntityMob;onUpdate()V"))
    private void deleteEndCrystalIfZombieDied(CallbackInfo ci){

        EntityLivingBase target = this.getAttackTarget();
        if(target != null && !(target instanceof EntityPlayer)){
            // specifically if they're targetting an animal or something else that isn't the player
            if((this.ticksExisted & 63) == 0){
                EntityPlayer p;
                if((p = this.worldObj.getClosestVulnerablePlayerToEntity(this, 20)) != null){
                    this.setAttackTarget(p);
                }
            }
        }

        if (this.worldObj != null) {
            if(isCrystalHead(this)){
                if(this.getHealth() <= 0.5f){
                    this.riddenByEntity.setDead();
                }
            }
        }
    }

    @Unique
    private void summonCrystalHeadAtPos(){
        EntityZombie crystalhead = new EntityZombie(this.worldObj);
        Entity crystal = new EntityEnderCrystal(this.worldObj);
        crystal.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rotationYaw, this.rotationPitch);
        crystalhead.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rotationYaw, this.rotationPitch);

        if (!this.worldObj.isRemote) {
            this.worldObj.spawnEntityInWorld(crystal);
        }
        for (int i = 0; i < 5; i++) {
            crystalhead.setEquipmentDropChance(i,-1f);
        }
        if (!this.worldObj.isRemote) {
            this.worldObj.spawnEntityInWorld(crystalhead);
        }
        crystal.mountEntity(crystalhead);

        ItemStack var1 = new ItemStack(Item.skull,1,1);
        crystalhead.setCurrentItemOrArmor(4, var1);
        crystalhead.setCurrentItemOrArmor(0, null);
        crystalhead.setCurrentItemOrArmor(1, setItemColor(new ItemStack(BTWItems.woolBoots))); // black
        crystalhead.setCurrentItemOrArmor(2, setItemColor(new ItemStack(BTWItems.woolLeggings))); // black
        crystalhead.setCurrentItemOrArmor(3, setItemColor(new ItemStack(BTWItems.woolChest))); // black

        crystalhead.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setAttribute(0.35f);
        EntityPlayer nearestPlayer = this.worldObj.getClosestVulnerablePlayerToEntity(crystalhead, 100);
        if (nearestPlayer != null) {
            crystalhead.setAttackTarget(nearestPlayer);
            crystalhead.getMoveHelper().setMoveTo(nearestPlayer.posX,nearestPlayer.posY,nearestPlayer.posZ, 1.2f);
        }
        this.setDead();
    }




    @Unique
    private void summonShadowZombieAtPos(EntityZombie zombie){
        EntityShadowZombie shadowZombie = new EntityShadowZombie(this.worldObj);
        shadowZombie.setLocationAndAngles(zombie.posX, zombie.posY, zombie.posZ, zombie.rotationYaw, zombie.rotationPitch);

        shadowZombie.setCurrentItemOrArmor(1, null);
        shadowZombie.setCurrentItemOrArmor(2, null);
        shadowZombie.setCurrentItemOrArmor(3, null);
        shadowZombie.setCurrentItemOrArmor(4, null);
        zombie.setDead();
        zombie.worldObj.spawnEntityInWorld(shadowZombie);
    }

    @Unique
    private ItemStack setItemColor(ItemStack item){
        NBTTagCompound var3 = item.getTagCompound();
        if (var3 == null) {
            var3 = new NBTTagCompound();
            item.setTagCompound(var3);
        }
        NBTTagCompound var4 = var3.getCompoundTag("display");
        if (!var3.hasKey("display")) {
            var3.setCompoundTag("display", var4);
        }

        var4.setInteger("color", 1052688);
        item.setTagCompound(var3);
        return item;
    }

    @Unique
    public boolean isCrystalHead(Entity par1Entity){
        return par1Entity.riddenByEntity instanceof EntityEnderCrystal;
    }

    @Unique private static List<Integer> ARMOR_DIAMOND = new ArrayList<>(4);
    @Unique private static @NotNull List<Integer> getDiamondArmor() {
        if (ARMOR_DIAMOND.isEmpty()) {
            ARMOR_DIAMOND.add(Item.bootsDiamond.itemID);
            ARMOR_DIAMOND.add(Item.legsDiamond.itemID);
            ARMOR_DIAMOND.add(Item.plateDiamond.itemID);
            ARMOR_DIAMOND.add(Item.helmetDiamond.itemID);
        }
        return ARMOR_DIAMOND;
    }



    @Unique private boolean isWearingAnyDiamondArmor(EntityMob mob){
        for(int i = 1; i < 5; i++){
            ItemStack armorStack = mob.getCurrentItemOrArmor(i);
            if(armorStack != null && getDiamondArmor().contains(armorStack.itemID)){
                return true;
            }
        }
        return false;
    }

    @org.spongepowered.asm.mixin.Unique private com.itlesports.nightmaremode.util.EasyCombatStats easyLoadedStats;

    @Inject(method = "readEntityFromNBT", at = @At("HEAD"))
    private void captureEasyDefaults(NBTTagCompound tag, CallbackInfo ci) {
        this.easyLoadedStats = com.itlesports.nightmaremode.util.EasyCombatStats.beforeLoad(this);
    }

    @Inject(method = "readEntityFromNBT", at = @At("TAIL"))
    private void restoreEasyDefaults(NBTTagCompound tag, CallbackInfo ci) {
        com.itlesports.nightmaremode.util.EasyCombatStats.afterLoad(this, this.easyLoadedStats);
        this.easyLoadedStats = null;
    }
}
