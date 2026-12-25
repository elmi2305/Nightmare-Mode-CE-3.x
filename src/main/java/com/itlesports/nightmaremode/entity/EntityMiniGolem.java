package com.itlesports.nightmaremode.entity;

import net.minecraft.src.*;

public class EntityMiniGolem extends EntityIronGolem {
    private int lifeTicks = 1200; // 60 seconds bodyguard

    public EntityMiniGolem(World world) {
        super(world);
        this.setSize(0.75F, 1.45F);
        this.setPlayerCreated(true);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setAttribute(60.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setAttribute(0.32D);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!this.worldObj.isRemote && --this.lifeTicks <= 0) {
            this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "step.snow", 1.0F, 1.2F);
            this.setDead();
        }
    }

    @Override
    protected void dropFewItems(boolean killedByPlayer, int looting) {
        // temporary pocket bodyguard drops nothing
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setInteger("MiniLife", this.lifeTicks);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        this.lifeTicks = nbt.hasKey("MiniLife") ? nbt.getInteger("MiniLife") : 1200;
    }
}
