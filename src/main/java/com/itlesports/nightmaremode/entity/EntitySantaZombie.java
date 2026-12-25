package com.itlesports.nightmaremode.entity;

import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.util.NMUtils;
import net.minecraft.src.*;

public class EntitySantaZombie extends EntityZombie {
    private static final double LOCAL_RANGE = 24.0D;
    private int nextPursuitTick;
    private boolean initializedDayStats = false;

    public EntitySantaZombie(World world) {
        super(world);
        this.setSize(0.9F, 2.75F);
        this.isImmuneToFire = true;
        this.experienceValue = 60;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setAttribute(0.36D);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setAttribute(LOCAL_RANGE);
        this.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setAttribute(0.65D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setAttribute(9.0D);
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setAttribute(20.0D);
    }

    public void scaleForDay(int dayCount) {
        double hp = Math.min(200.0D, Math.max(20.0D, 10.0D * (dayCount / 5.0D)));
        double dmg = Math.min(18.0D, 8.0D + (dayCount / 10.0D) * 1.5D);
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setAttribute(hp);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setAttribute(dmg);
        this.setHealth((float) hp);
        this.initializedDayStats = true;
    }

    @Override
    protected void addRandomArmor() {
        // santa zombie never spawns with random tools or armor
    }

    @Override
    public boolean canDespawn() {
        return false;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!this.worldObj.isRemote) {
            if (!this.initializedDayStats) {
                this.scaleForDay(Math.max(10, NMUtils.getDayCountFromWorld(this.worldObj)));
            }
            if (this.ticksExisted >= this.nextPursuitTick) this.pursuePlayer();
        }
    }

    private void pursuePlayer() {
        this.nextPursuitTick = this.ticksExisted + 15;
        EntityPlayer target = this.worldObj.getClosestVulnerablePlayerToEntity(this, 512.0D);
        if (target == null || !target.isEntityAlive() || target.capabilities.isCreativeMode) return;
        if (this.getDistanceSqToEntity(target) <= LOCAL_RANGE * LOCAL_RANGE) {
            if (this.getAttackTarget() != target) this.setAttackTarget(target);
            return;
        }

        // distant players are bearings only. never hand a cross-map target to melee ai
        if (this.getAttackTarget() instanceof EntityPlayer) this.setAttackTarget(null);
        if (!this.getNavigator().noPath()) return;
        double dx = target.posX - this.posX;
        double dz = target.posZ - this.posZ;
        double distance = Math.sqrt(dx * dx + dz * dz);
        if (distance < 1.0D) return;
        double step = Math.min(1.0D, 14.0D / distance);
        double x = this.posX + dx * step;
        double z = this.posZ + dz * step;
        if (!this.worldObj.blockExists(MathHelper.floor_double(x), 0, MathHelper.floor_double(z))
                || !this.getNavigator().tryMoveToXYZ(x, this.posY, z, 1.15D)) {
            this.nextPursuitTick = this.ticksExisted + 60;
        }
    }

    @Override
    public boolean attackEntityAsMob(Entity entity) {
        boolean hit = super.attackEntityAsMob(entity);
        if (hit && entity instanceof EntityLivingBase living) {
            // heavy boss knockback + chill
            living.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 60, 0));
            double dx = living.posX - this.posX;
            double dz = living.posZ - this.posZ;
            double dist = Math.max(0.2D, Math.sqrt(dx * dx + dz * dz));
            living.motionX += (dx / dist) * 0.55D;
            living.motionY += 0.25D;
            living.motionZ += (dz / dist) * 0.55D;
            living.velocityChanged = true;
        }
        return hit;
    }

    @Override
    protected void dropFewItems(boolean killedByPlayer, int looting) {
        if (!this.worldObj.isRemote) {
            int starTier = this.rand.nextInt(4) == 0 ? 5 : 4; // guaranteed Legendary or Mythical Star Topper
            this.entityDropItem(new ItemStack(NMItems.starTopper, 1, starTier), 0.3F);
            this.entityDropItem(new ItemStack(NMItems.candyCane, 3 + this.rand.nextInt(4)), 0.2F);
            this.entityDropItem(new ItemStack(NMItems.lumpOfCoal, 2 + this.rand.nextInt(3)), 0.2F);
        }
    }

    @Override
    protected float getSoundPitch() {
        return 0.55F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.1F;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setBoolean("SantaInit", this.initializedDayStats);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        this.initializedDayStats = nbt.getBoolean("SantaInit");
        // older bosses saved a 256-block path search radius
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setAttribute(LOCAL_RANGE);
    }
}
