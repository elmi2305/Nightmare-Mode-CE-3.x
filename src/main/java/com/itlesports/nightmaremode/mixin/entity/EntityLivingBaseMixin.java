package com.itlesports.nightmaremode.mixin.entity;

import api.achievement.AchievementEventDispatcher;
import btw.community.nightmaremode.NightmareMode;
import com.itlesports.nightmaremode.util.NMUtils;
import com.itlesports.nightmaremode.achievements.NMAchievementEvents;
import com.itlesports.nightmaremode.block.NMBlocks;
import com.itlesports.nightmaremode.item.NMItems;
import net.minecraft.src.*;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Objects;

@Mixin(EntityLivingBase.class)
public abstract class EntityLivingBaseMixin extends Entity {
    @Unique private int lastTimeWasSnowballed;
    @Unique private EntityPlayer lastSnowBaller;

    @Shadow public abstract boolean isEntityAlive();

    @Shadow public abstract void addPotionEffect(PotionEffect par1PotionEffect);

    public EntityLivingBaseMixin(World par1World) {
        super(par1World);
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

    @Inject(method = "onDeath", at = @At("HEAD"))
    private void manageBloodMoonKills(DamageSource source, CallbackInfo ci){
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



    @Inject(method = "attackEntityFrom", at = @At(value = "FIELD", target = "Lnet/minecraft/src/EntityLivingBase;limbSwingAmount:F", opcode = Opcodes.PUTFIELD))
    private void enemyHitByPlayerAchievements(DamageSource src, float damage, CallbackInfoReturnable<Boolean> cir){
        if (src.getSourceOfDamage() instanceof EntitySnowball sb) {
            EntityPlayer player = sb.getThrower() instanceof EntityPlayer ? (EntityPlayer) sb.getThrower() : null;
            EntityLivingBase thisObj = (EntityLivingBase)(Object)this;
            // only players can get achievements, and the player cannot get it by hitting themselves
            if (player == null || player == thisObj) return;
            AchievementEventDispatcher.triggerEvent(NMAchievementEvents.MobSnowballedByPlayerEvent.class, player, false);
            this.lastTimeWasSnowballed = this.ticksExisted;
            this.lastSnowBaller = player;
        }
    }
    @Inject(method = "attackEntityFrom", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/EntityLivingBase;onDeath(Lnet/minecraft/src/DamageSource;)V"))
    private void manageSnowballFallDamageDeath(DamageSource src, float dmg, CallbackInfoReturnable<Boolean> cir){
        if(src == DamageSource.fall && this.lastTimeWasSnowballed + 60 > this.ticksExisted && this.lastSnowBaller != null){
            AchievementEventDispatcher.triggerEvent(NMAchievementEvents.MobSnowballedByPlayerEvent.class, this.lastSnowBaller, true);
        }
    }

    @org.spongepowered.asm.mixin.injection.ModifyVariable(method = "attackEntityFrom", at = @At("HEAD"), argsOnly = true, index = 2)
    private float nm$applyResistFruitReduction(float dmg) {
        EntityLivingBase self = (EntityLivingBase) (Object) this;
        if (self instanceof EntityPlayer player) {
            int res = player.getData(btw.community.nightmaremode.NightmareMode.FRUIT_RESIST_BONUS);
            if (res > 0) {
                float mult = Math.max(0.4F, 1.0F - res * 0.03F);
                return dmg * mult;
            }
        }
        return dmg;
    }

    @Inject(method = "attackEntityFrom", at = @At("RETURN"))
    private void nm$handleChristmasChestplateEffects(DamageSource src, float dmg, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() || this.worldObj.isRemote) return;
        EntityLivingBase self = (EntityLivingBase) (Object) this;
        if (!(self instanceof EntityPlayer player)) return;
        if (!(src.getEntity() instanceof EntityLivingBase attacker) || attacker == player) return;

        ItemStack chest = player.inventory.armorInventory[2];
        if (chest == null) return;

        if (chest.itemID == com.itlesports.nightmaremode.item.NMItems.snowmanScarf.itemID) {
            EntitySnowman snowman = new EntitySnowman(this.worldObj);
            snowman.setPosition(player.posX, player.posY, player.posZ);
            snowman.setAttackTarget(attacker);
            snowman.setRevengeTarget(attacker);
            this.worldObj.spawnEntityInWorld(snowman);
            this.worldObj.playSoundEffect(player.posX, player.posY, player.posZ, "step.snow", 1.0F, 0.9F);
        } else if (chest.itemID == com.itlesports.nightmaremode.item.NMItems.uglyChristmasSweater.itemID) {
            if (this.rand.nextInt(3) == 0) {
                attacker.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 60, 1));
            }
        }
    }

    @Inject(method = "onDeath", at = @At("TAIL"))
    private void nm$dropChristmasStarTopper(DamageSource src, CallbackInfo ci) {
        if (this.worldObj.isRemote) return;
        EntityLivingBase self = (EntityLivingBase) (Object) this;
        if (!(self instanceof IMob)) return;

        // Blood Elf Shoes: drastically boosts blood orb drops during blood moons + small chance anytime!
        if (src != null && src.getEntity() instanceof EntityPlayer killer) {
            ItemStack boots = killer.inventory.armorInventory[0];
            if (boots != null && boots.itemID == com.itlesports.nightmaremode.item.NMItems.bloodElfShoes.itemID) {
                if (NMUtils.getIsBloodMoon()) {
                    if (this.rand.nextInt(100) < 75) {
                        this.entityDropItem(new ItemStack(com.itlesports.nightmaremode.item.NMItems.bloodOrb, 1 + (this.rand.nextInt(3) == 0 ? 1 : 0)), 0.2F);
                    }
                } else {
                    if (this.rand.nextInt(100) < 5) {
                        this.entityDropItem(new ItemStack(com.itlesports.nightmaremode.item.NMItems.bloodOrb, 1), 0.2F);
                    }
                }
            }
        }

        if (!com.itlesports.nightmaremode.util.NMChristmasUtils.isChristmasActive()) return;

        int roll = this.rand.nextInt(10000);
        int tier = -1;
        if (roll < 5) tier = 5;        // 0.05% mythical
        else if (roll < 23) tier = 4;  // 0.18% legendary
        else if (roll < 73) tier = 3;  // 0.50% epic
        else if (roll < 193) tier = 2; // 1.20% rare
        else if (roll < 443) tier = 1; // 2.50% uncommon
        else if (roll < 943) tier = 0; // 5.00% common

        if (tier >= 0) {
            this.entityDropItem(new ItemStack(com.itlesports.nightmaremode.item.NMItems.starTopper, 1, tier), 0.2F);
        }
    }
}