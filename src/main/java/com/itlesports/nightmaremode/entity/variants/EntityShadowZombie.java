package com.itlesports.nightmaremode.entity.variants;

import com.itlesports.nightmaremode.world.BalanceProfile;

import api.world.WorldUtils;
import api.world.difficulty.DifficultyParam;
import btw.community.nightmaremode.NightmareMode;
import btw.entity.attribute.BTWAttributes;
import btw.entity.mob.behavior.ZombieBreakBarricadeBehavior;
import btw.entity.mob.behavior.ZombieSecondaryAttackBehavior;
import com.itlesports.nightmaremode.AITasks.EntityAILunge;
import com.itlesports.nightmaremode.AITasks.EntityAIShadowTeleport;
import com.itlesports.nightmaremode.util.elements.NMDifficultyParam;
import com.itlesports.nightmaremode.util.NMUtils;
import com.itlesports.nightmaremode.item.NMItems;
import net.minecraft.src.*;

import static com.itlesports.nightmaremode.util.NMFields.POSTWITHER;

public class EntityShadowZombie extends EntityZombie {
    public EntityShadowZombie(World par1World) {
        super(par1World);
        this.isImmuneToFire = true;
        this.tasks.removeAllTasksOfClass(ZombieBreakBarricadeBehavior.class);
        this.tasks.removeAllTasksOfClass(ZombieSecondaryAttackBehavior.class);
        this.targetTasks.removeAllTasksOfClass(EntityAILunge.class);

        if (usesShadowAbilities()) {
            this.targetTasks.addTask(2, new EntityAIShadowTeleport(this, false, false));
            NMUtils.manageEclipseChance(this,2);
        }

    }


    protected boolean usesShadowAbilities() { return true; }

    @Override
    protected float getSoundPitch() {
        return 0.8f + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2f;
    }


    @Override
    public boolean attackEntityFrom(DamageSource par1DamageSource, float par2) {
        if (!usesShadowAbilities()) return super.attackEntityFrom(par1DamageSource, par2);
        if (this.worldObj.getDifficultyParameter(DifficultyParam.CanCreepersBreachWalls.class) && par1DamageSource.isExplosion()) {
            par2 /= 2.0f;
        }
        if (par1DamageSource == DamageSource.inWall){return false;}
        else if (par1DamageSource == DamageSource.fall){return false;}
        else if (par1DamageSource == DamageSource.onFire){return false;}
        else if (par1DamageSource == DamageSource.inFire){return false;}
        else if (par1DamageSource == DamageSource.lava){return false;}
        else if (!BalanceProfile.isCombatEasy() && par1DamageSource instanceof EntityDamageSourceIndirect && par1DamageSource.getSourceOfDamage() instanceof EntityArrow arrow && arrow.shootingEntity instanceof EntityPlayer target
                && this.getDistanceSqToEntity(target) <= 64.0D){
            arrow.setDead();
            if (!this.worldObj.isRemote && target.worldObj == this.worldObj) this.teleportToTarget(target);
            return false;
        } else if (!this.worldObj.isRemote && NMUtils.getIsMobEclipsed(this)
                && par1DamageSource.getSourceOfDamage() instanceof EntityPlayer target && target.worldObj == this.worldObj) {
            this.teleportBehindTarget(target);
        }
        return super.attackEntityFrom(par1DamageSource, par2);
    }

    @Override
    protected void dropFewItems(boolean bKilledByPlayer, int lootingLevel) {

        int bloodOrbID = NMUtils.getIsBloodMoon() ? NMItems.bloodOrb.itemID : 0;
        if (bloodOrbID > 0 && bKilledByPlayer) {
            int dropCount = this.rand.nextInt(3); // 0 - 2
            for (int i = 0; i < dropCount; ++i) {
                this.dropItem(bloodOrbID, 1);
            }
        }
        if (bKilledByPlayer && NMUtils.getIsMobEclipsed(this) && (NightmareMode.totalEclipse || NMUtils.getWorldProgress() > POSTWITHER) && !(this.dimension == -1 && NMUtils.getWorldProgress() <= POSTWITHER)) {
            for(int i = 0; i < (lootingLevel * 2) + 1; i++) {
                if (this.rand.nextInt(8) == 0) {
                    this.dropItem(NMItems.darksunFragment.itemID, 1);
                    if (this.rand.nextBoolean()) {
                        break;
                    }
                }
            }

            int itemID = NMItems.charredFlesh.itemID;

            int var4 = this.rand.nextInt(3);
            if (lootingLevel > 0) {
                var4 += this.rand.nextInt(lootingLevel + 1);
            }
            for (int var5 = 0; var5 < var4; ++var5) {
                if(this.rand.nextInt(3) == 0) continue;
                this.dropItem(itemID, 1);
            }
        }
    }

    private void explore() {
        if (BalanceProfile.isCombatEasy()) return;
        double targetX = this.posX + (this.rand.nextBoolean() ? 1 : -1) * (this.rand.nextInt(4) + 2);
        double targetZ = this.posZ + (this.rand.nextBoolean() ? 1 : -1) * (this.rand.nextInt(4) + 2);
        double targetY = this.worldObj.getPrecipitationHeight((int) targetX, (int) targetZ);

        if (this.getDistanceSq(targetX, targetY, targetZ) > 64.0D) return;

        boolean isWood = this.worldObj.getBlockMaterial((int) targetX, (int) targetY, (int) targetZ) == Material.wood;
        int verticalRange = isWood ? 20 : 12;

        if (Math.abs(targetY - this.posY) >= verticalRange) return;

        double heightAbove = Math.max(targetY - this.posY, 0);
        int chance = (int) Math.max(30 - Math.min(heightAbove * 2, 24), 2);
        if (isWood) chance = Math.max(chance - 16, 2);

        if (this.rand.nextInt(chance) == 0) {
            this.setPositionAndUpdate(targetX, targetY, targetZ);
            this.getNavigator().clearPathEntity();
        }
    }

    @Override
    public boolean getCanSpawnHere() {
        if(this.dimension == -1){
            return false;
        }

        return super.getCanSpawnHere();
    }

    public void onLivingUpdate() {
        if(usesShadowAbilities() && !this.worldObj.isRemote && this.posY > 50 && this.ticksExisted % 200 == 199 && !this.hasAttackTarget()){
            this.explore();
        }
        super.onLivingUpdate();
    }

    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setAttribute(0.26d);
        this.getEntityAttribute(BTWAttributes.armor).setAttribute(4.0 * NMUtils.getNiteMultiplier());
        double followDistance = BalanceProfile.isCombatEasy() ? 40.0D : 24.0D;
        if (this.worldObj != null) {
            int progress = NMUtils.getWorldProgress();
            if(NMUtils.getIsBloodMoon()){
                this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setAttribute((28.0 + progress * 8));
                // 28 -> 36 -> 44 -> 52
                this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setAttribute(4.0 + progress * 2);
                this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setAttribute(0.29d);

            } else {
                this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setAttribute(26 + progress * (this.worldObj.getDifficultyParameter(NMDifficultyParam.ShouldMobsBeBuffed.class) ? 5 : 2));
                // 26 -> 31 -> 36 -> 41
                // relaxed: 24 + 26
                this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setAttribute(4.0 + progress * (this.worldObj.getDifficultyParameter(NMDifficultyParam.ShouldMobsBeBuffed.class) ? 2 : 1));
                // 4 -> 6 -> 8 -> 10
                // relaxed: 4 -> 5 -> 6 -> 7
            }
        }

        if (BalanceProfile.isCombatEasy()) {
            this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setAttribute(24 + Math.min(3, NMUtils.getWorldProgress()) * 2);
            this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setAttribute(3.0D);
        }
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setAttribute(followDistance);
        this.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setAttribute(BalanceProfile.isCombatEasy() ? 0 : 10 * NMUtils.getNiteMultiplier());
    }
    @Override
    public void knockBack(Entity par1Entity, float par2, double par3, double par5) {
        if (BalanceProfile.isCombatEasy()) super.knockBack(par1Entity, par2, par3, par5);
    }

    @Override
    public float knockbackMagnitude() {
        return BalanceProfile.isCombatEasy() ? super.knockbackMagnitude() : 0;
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        if (!BalanceProfile.isCombatEasy()) {
            this.getEntityAttribute(SharedMonsterAttributes.followRange).setAttribute(24.0D);
        }
    }

    @Override
    protected void addRandomArmor() {
        if(NMUtils.getIsMobEclipsed(this)){
            if (this.rand.nextFloat() < 0.05f) {
                int iHeldType = this.rand.nextInt(3);
                if (iHeldType == 0) {
                    this.setCurrentItemOrArmor(0, new ItemStack(Item.swordIron));
                } else {
                    this.setCurrentItemOrArmor(0, new ItemStack(Item.shovelIron));
                }
                this.equipmentDropChances[0] = 1f;
            }
        }
    }
    private void teleportBehindTarget(EntityPlayer targetPlayer) {
        if (BalanceProfile.isCombatEasy() || this.getDistanceSqToEntity(targetPlayer) > 64.0D) return;
        // get player's facing direction (yaw) and calculate the opposite direction
        boolean coin = this.rand.nextBoolean();
        float yaw;
        if(coin) {
            yaw = targetPlayer.rotationYaw;
        }
        else {
            yaw = targetPlayer.rotationYaw + 180;
        }
        double radians = Math.toRadians(yaw);

        // random distance between 5 and 10 blocks
        double distance = 5 + this.rand.nextInt(6);

        // recalculate the position behind the player
        int xOffset = (int) (-Math.sin(radians) * distance);
        int zOffset = (int) (Math.cos(radians) * distance);

        int targetX = MathHelper.floor_double(targetPlayer.posX + xOffset);
        int targetY = MathHelper.floor_double(targetPlayer.posY);
        int targetZ = MathHelper.floor_double(targetPlayer.posZ + zOffset);

        // ensure the teleport location is valid
        if (this.getDistanceSq(targetX, targetY, targetZ) <= 64.0D
                && this.worldObj.getBlockId(targetX, targetY, targetZ) == 0 &&
                this.worldObj.getBlockId(targetX, targetY - 1, targetZ) != 0 &&
                this.worldObj.getBlockId(targetX, targetY + 1, targetZ) == 0) {
            this.setPositionAndUpdate(targetX, targetY, targetZ);
            this.playSound("mob.endermen.portal", 2.0F, 1.0F);
        }
    }

    private void teleportToTarget(EntityPlayer targetPlayer){
        if (BalanceProfile.isCombatEasy() || this.getDistanceSqToEntity(targetPlayer) > 64.0D) return;
        int distance = 3 + this.rand.nextInt(2);
        int xOffset = (this.rand.nextBoolean() ? -1 : 1) * (this.rand.nextInt(3)+1) + distance;
        int zOffset = (this.rand.nextBoolean() ? -1 : 1) * (this.rand.nextInt(3)+1) + distance;

        int targetX = MathHelper.floor_double(targetPlayer.posX + xOffset);
        int targetY = MathHelper.floor_double(targetPlayer.posY);
        int targetZ = MathHelper.floor_double(targetPlayer.posZ + zOffset);

        if(this.getDistanceSq(targetX, targetY, targetZ) <= 64.0D
                && this.worldObj.getBlockId(targetX, targetY, targetZ) == 0 && this.worldObj.getBlockId(targetX, targetY-1, targetZ) != 0 && this.worldObj.getBlockId(targetX, targetY+1, targetZ) == 0){
            this.setPositionAndUpdate(targetX,targetY, targetZ);
            this.playSound("mob.endermen.portal",2.0F,1.0F);
        }
    }

    @Override
    public boolean attackEntityAsMob(Entity attackedEntity) {
        if(usesShadowAbilities() && NMUtils.getIsEclipse() && attackedEntity instanceof EntityPlayer){
            ((EntityPlayer)attackedEntity).addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 60, 1));
            ((EntityPlayer)attackedEntity).addPotionEffect(new PotionEffect(Potion.weakness.id, 60, 0));
            ((EntityPlayer)attackedEntity).addPotionEffect(new PotionEffect(Potion.blindness.id, 60, 0));
        }
        return super.attackEntityAsMob(attackedEntity);
    }
}
