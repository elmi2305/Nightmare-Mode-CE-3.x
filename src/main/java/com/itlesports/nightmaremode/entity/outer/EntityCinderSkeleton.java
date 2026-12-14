package com.itlesports.nightmaremode.entity.outer;

import net.minecraft.src.*;

/** Close-range fire variant. A coal-black fist keeps the native AI in melee without carrying exclusive ore. */
public final class EntityCinderSkeleton extends EntitySkeleton {
    public EntityCinderSkeleton(World world) {
        super(world);
        this.isImmuneToFire = true;
    }

    @Override
    public EntityLivingData onSpawnWithEgg(EntityLivingData data) {
        data = super.onSpawnWithEgg(data);
        this.setSkeletonType(0);
        this.setCurrentItemOrArmor(0, new ItemStack(Item.coal));
        this.setEquipmentDropChance(0, 0.0F);
        this.isImmuneToFire = true;
        return data;
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        boolean hit = super.attackEntityAsMob(target);
        if (hit && !this.worldObj.isRemote) target.setFire(3);
        return hit;
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.isImmuneToFire = true;
    }
}
