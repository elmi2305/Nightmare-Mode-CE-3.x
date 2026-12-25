package com.itlesports.nightmaremode.entity;

import net.minecraft.src.*;

public class EntityAngelSquid extends EntitySquid {
    public EntityAngelSquid(World world) {
        super(world);
        this.setSize(0.95F, 0.95F);
        this.isImmuneToFire = false;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setAttribute(30.0D);
    }

    @Override
    public boolean isInWater() {
        // angel squid breathes air freely and never suffocates on land
        return true;
    }

    @Override
    protected void fall(float distance) {
        // flying angel squid takes no fall damage
    }

    @Override
    public boolean canDespawn() {
        return false;
    }

    @Override
    public boolean interact(EntityPlayer player) {
        if (!this.worldObj.isRemote && (this.riddenByEntity == null || this.riddenByEntity == player)) {
            player.mountEntity(this);
            return true;
        }
        return super.interact(player);
    }

    @Override
    public void onLivingUpdate() {
        this.setAir(300);
        if (this.riddenByEntity instanceof EntityPlayer rider) {
            this.rotationYaw = rider.rotationYaw;
            this.prevRotationYaw = this.rotationYaw;
            this.rotationPitch = rider.rotationPitch * 0.5F;
            this.setRotation(this.rotationYaw, this.rotationPitch);
            this.rotationYawHead = this.renderYawOffset = this.rotationYaw;

            // slower, gentle angel-flight controlled by rider movement & look pitch
            float forward = rider.moveForward;
            float strafe = rider.moveStrafing;
            double speed = 0.21D;

            if (Math.abs(forward) > 0.05F || Math.abs(strafe) > 0.05F) {
                Vec3 look = rider.getLookVec();
                double yawRad = Math.toRadians(rider.rotationYaw);
                double rightX = -Math.cos(yawRad);
                double rightZ = -Math.sin(yawRad);

                this.motionX = (look.xCoord * forward + rightX * strafe) * speed;
                this.motionZ = (look.zCoord * forward + rightZ * strafe) * speed;
                this.motionY = look.yCoord * forward * 0.16D + 0.015D;
            } else {
                // gentle hover when idle
                this.motionX *= 0.8D;
                this.motionZ *= 0.8D;
                this.motionY = Math.sin(this.ticksExisted * 0.12D) * 0.025D;
            }

            this.moveEntity(this.motionX, this.motionY, this.motionZ);
            this.fallDistance = 0.0F;
            rider.fallDistance = 0.0F;

            if (this.worldObj.isRemote && this.ticksExisted % 3 == 0) {
                this.worldObj.spawnParticle("snowshovel",
                        this.posX + (this.rand.nextDouble() - 0.5D) * 0.7D,
                        this.posY + 0.2D,
                        this.posZ + (this.rand.nextDouble() - 0.5D) * 0.7D,
                        0.0D, -0.02D, 0.0D);
            }
            return;
        }

        // unmounted: gentle floating hover instead of flopping
        this.motionX *= 0.85D;
        this.motionZ *= 0.85D;
        this.motionY = Math.sin(this.ticksExisted * 0.1D) * 0.02D;
        this.moveEntity(this.motionX, this.motionY, this.motionZ);
        this.fallDistance = 0.0F;
    }

    @Override
    protected void dropFewItems(boolean killedByPlayer, int looting) {
        // pet squid
    }
}
