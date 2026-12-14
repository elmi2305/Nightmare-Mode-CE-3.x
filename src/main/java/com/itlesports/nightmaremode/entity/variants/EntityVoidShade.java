package com.itlesports.nightmaremode.entity.variants;

import com.itlesports.nightmaremode.item.NMItems;
import net.minecraft.src.*;

public final class EntityVoidShade extends EntityShadowZombie {
    private static final byte BLINK_EFFECT = 74;
    private int blinkCooldown;
    private int arrivalDelay;

    public EntityVoidShade(World world) {
        super(world);
    }

    @Override protected boolean usesShadowAbilities() { return false; }
    @Override protected void addRandomArmor() {}

    @Override public EntityLivingData onSpawnWithEgg(EntityLivingData data) {
        return entityLivingOnSpawnWithEgg(data);
    }

    @Override public boolean getCanSpawnHere() {
        return worldObj.provider.dimensionId == 1 && EndIsland.floor(worldObj, posX, boundingBox.minY, posZ)
                && super.getCanSpawnHere();
    }

    @Override public void onLivingUpdate() {
        super.onLivingUpdate();
        if (worldObj.isRemote) {
            if (arrivalDelay > 0 && --arrivalDelay == 0) portalBurst();
        } else if (blinkCooldown > 0) blinkCooldown--;
    }

    @Override public boolean attackEntityFrom(DamageSource source, float amount) {
        if (!super.attackEntityFrom(source, amount)) return false;
        if (!worldObj.isRemote && source.isProjectile() && source.getEntity() instanceof EntityLivingBase shooter
                && shooter != this && shooter.worldObj == worldObj && shooter.isEntityAlive()
                && worldObj.provider.dimensionId == 1 && isEntityAlive() && onGround && blinkCooldown == 0
                && ridingEntity == null && riddenByEntity == null) {
            approach(shooter);
        }
        return true;
    }

    private void approach(EntityLivingBase shooter) {
        int y = MathHelper.floor_double(boundingBox.minY + 0.01);
        if (y <= 0 || y > 253 || Math.abs(boundingBox.minY - y) > 0.02) return;
        ShadePath landing = ShadePath.find(posX, posZ, shooter.posX, shooter.posZ, width * 0.5 + 0.01,
                (x, z) -> worldObj.blockExists(x, y, z) && worldObj.isBlockNormalCube(x, y - 1, z)
                        && worldObj.doesBlockHaveSolidTopSurface(x, y - 1, z)
                        && worldObj.isAirBlock(x, y, z) && worldObj.isAirBlock(x, y + 1, z));
        if (landing == null) return;
        AxisAlignedBB box = boundingBox.getOffsetBoundingBox(landing.x() - posX, y - boundingBox.minY, landing.z() - posZ);
        if (!worldObj.checkNoEntityCollision(box, this) || !worldObj.getCollidingBoundingBoxes(this, box).isEmpty()
                || !worldObj.getEntitiesWithinAABBExcludingEntity(this, box).isEmpty() || worldObj.isAnyLiquid(box)) return;
        blinkCooldown = ShadePath.COOLDOWN;
        worldObj.setEntityState(this, BLINK_EFFECT);
        worldObj.playSoundEffect(posX, posY, posZ, "mob.endermen.portal", 0.7F, 0.85F);
        setPositionAndUpdate(landing.x(), y, landing.z());
        motionX = motionY = motionZ = 0;
        fallDistance = 0;
        getNavigator().clearPathEntity();
        playSound("mob.endermen.portal", 0.85F, 1.1F);
    }

    @Override public void handleHealthUpdate(byte status) {
        if (status != BLINK_EFFECT) {
            super.handleHealthUpdate(status);
            return;
        }
        if (worldObj.isRemote) {
            portalBurst();
            arrivalDelay = 4;
        }
    }

    private void portalBurst() {
        for (int i = 0; i < 24; i++) {
            worldObj.spawnParticle("portal", posX + rand.nextGaussian() * 0.35, posY + rand.nextFloat() * height,
                    posZ + rand.nextGaussian() * 0.35, rand.nextGaussian() * 0.2, 0.15, rand.nextGaussian() * 0.2);
        }
    }

    @Override public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("JourneyShadeCooldown", blinkCooldown);
    }

    @Override public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        blinkCooldown = Math.max(0, Math.min(ShadePath.COOLDOWN, tag.getInteger("JourneyShadeCooldown")));
    }

    @Override protected void dropFewItems(boolean killedByPlayer, int looting) {
        dropItem(NMItems.enderDust.itemID, 1 + rand.nextInt(2));
        if (!killedByPlayer) return;
        if (rand.nextInt(10) < 2 + Math.min(looting, 3)) dropItem(Item.enderPearl.itemID, 1);
        if (rand.nextInt(24) < 1 + Math.min(looting, 3)) dropItem(NMItems.darksunFragment.itemID, 1);
    }
}
