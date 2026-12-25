package com.itlesports.nightmaremode.entity;

import net.minecraft.src.*;

public class EntitySuperHorse extends EntityHorse {
    public EntitySuperHorse(World world) {
        super(world);
        this.setHorseType(0);
        this.setHorseTamed(true);
        this.setHorseSaddled(true);
        this.setGrowingAge(0);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setAttribute(60.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setAttribute(0.38D);
    }

    @Override
    public double getHorseJumpStrength() {
        return 1.05D;
    }

    @Override
    public void onLivingUpdate() {
        // permanently tamed, permanently saddled, never hungry / needs no food!
        if (!this.worldObj.isRemote) {
            if (!this.isTame()) {
                this.setHorseTamed(true);
            }
            if (!this.isHorseSaddled()) {
                this.setHorseSaddled(true);
            }
            this.hungerCountdown = 24000;
            this.setHungerLevel(0);
        }
        super.onLivingUpdate();
    }

    @Override
    public boolean canDespawn() {
        return false;
    }
}
