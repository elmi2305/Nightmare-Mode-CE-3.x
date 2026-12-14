package com.itlesports.nightmaremode.entity.outer;

import com.itlesports.nightmaremode.util.JourneyTemperature;
import net.minecraft.src.*;

public final class EntityFrostWalkerZombie extends EntityZombie {
    public EntityFrostWalkerZombie(World world) {
        super(world);
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        boolean hit = super.attackEntityAsMob(target);
        if (hit && !this.worldObj.isRemote && target instanceof EntityLivingBase living
                && !JourneyTemperature.insulated(living)) {
            living.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 80, 0));
        }
        return hit;
    }
}
