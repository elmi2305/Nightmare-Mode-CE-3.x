package com.itlesports.nightmaremode.entity.variants;

import com.itlesports.nightmaremode.item.NMItems;
import net.minecraft.src.*;

public final class EntityEnderScuttler extends EntitySpider {
    public EntityEnderScuttler(World world) {
        super(world);
    }

    @Override public boolean getCanSpawnHere() {
        return worldObj.provider.dimensionId == 1 && posX * posX + posZ * posZ >= 1_000_000D
                && EndIsland.floor(worldObj, posX, boundingBox.minY, posZ) && super.getCanSpawnHere();
    }

    @Override public EntityLivingData onSpawnWithEgg(EntityLivingData data) {
        // use the living hook, not the ordinary spider jockey or jungle replacement rolls
        return entityLivingOnSpawnWithEgg(data);
    }

    @Override public boolean hasWeb() { return false; }
    @Override public boolean doesLightAffectAggessiveness() { return false; }
    @Override protected void checkForSpiderSkeletonMounting() {}

    @Override protected void attackEntity(Entity victim, float distance) {
        // bypass the common spider's venom and ranged web logic
        if (distance < 2.0F) entityMobAttackEntity(victim, distance);
    }

    @Override public boolean attackEntityAsMob(Entity target) {
        if (!super.attackEntityAsMob(target)) return false;
        if (!worldObj.isRemote && target instanceof EntityLivingBase living && living.isEntityAlive()
                && !(living instanceof EntityPlayer player && player.capabilities.disableDamage)) {
            living.addPotionEffect(new PotionEffect(Potion.wither.id, 60, 0));
        }
        return true;
    }

    private boolean surface(double x, double y, double z) {
        return EndIsland.stone(worldObj, MathHelper.floor_double(x), MathHelper.floor_double(y), MathHelper.floor_double(z));
    }

    private boolean wall() {
        double y = boundingBox.minY + height * 0.5;
        return surface(boundingBox.minX - 0.06, y, posZ) || surface(boundingBox.maxX + 0.06, y, posZ)
                || surface(posX, y, boundingBox.minZ - 0.06) || surface(posX, y, boundingBox.maxZ + 0.06);
    }

    public boolean onCeiling() {
        return !onGround && surface(posX, boundingBox.maxY + 0.10, posZ);
    }

    @Override public boolean isOnLadder() {
        return isBesideClimbableBlock() && wall();
    }

    @Override public void onLivingUpdate() {
        super.onLivingUpdate();
        if (worldObj.isRemote || !isEntityAlive() || ridingEntity != null) return;
        Entity target = entityToAttack != null ? entityToAttack : getAttackTarget();
        if (onCeiling() && target != null && target.isEntityAlive()) {
            double dx = target.posX - posX, dz = target.posZ - posZ;
            double distance = Math.sqrt(dx * dx + dz * dz);
            if (distance <= 1.5 && target.posY < posY) {
                motionY = -0.25;
                return;
            }
            if (distance > 0.05) {
                double speed = Math.min(0.24, distance);
                motionX = dx * speed / distance;
                motionZ = dz * speed / distance;
            }
            motionY = 0.12;
            fallDistance = 0;
        } else if (isCollidedHorizontally && wall()) {
            motionY = Math.max(motionY, 0.34);
            fallDistance = 0;
        }
    }

    @Override protected void dropFewItems(boolean killedByPlayer, int looting) {
        dropItem(NMItems.enderDust.itemID, 1);
        dropItem(rand.nextBoolean() ? NMItems.spiderSilk.itemID : Item.spiderEye.itemID, 1);
        if (killedByPlayer && rand.nextInt(16) < 1 + Math.min(3, looting)) dropItem(NMItems.enderShell.itemID, 1);
    }
}
