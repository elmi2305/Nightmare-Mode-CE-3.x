package com.itlesports.nightmaremode.entity;

import api.entity.EntityWithCustomPacket;
import com.itlesports.nightmaremode.util.NMFields;
import net.minecraft.src.*;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;

public class EntityGrapplingHook extends EntityThrowable implements EntityWithCustomPacket {
    private static final int DW_HOOKED = 16;
    private static final int DW_OWNER_ID = 17;
    private int lifeTicks = 0;

    public EntityGrapplingHook(World world) {
        super(world);
        this.ignoreFrustumCheck = true;
    }

    public EntityGrapplingHook(World world, EntityPlayer thrower) {
        super(world, thrower);
        this.ignoreFrustumCheck = true;
        this.setOwnerId(thrower.entityId);
        // faster launch velocity for snappy grappling
        this.motionX *= 1.65D;
        this.motionY *= 1.65D;
        this.motionZ *= 1.65D;
    }

    public EntityGrapplingHook(World world, double x, double y, double z, int ownerId) {
        super(world, x, y, z);
        this.ignoreFrustumCheck = true;
        this.setOwnerId(ownerId);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DW_HOOKED, (byte) 0);
        this.dataWatcher.addObject(DW_OWNER_ID, -1);
    }

    public boolean isHooked() {
        return this.dataWatcher.getWatchableObjectByte(DW_HOOKED) == 1;
    }

    public void setHooked(boolean hooked) {
        this.dataWatcher.updateObject(DW_HOOKED, (byte) (hooked ? 1 : 0));
    }

    public int getOwnerId() {
        return this.dataWatcher.getWatchableObjectInt(DW_OWNER_ID);
    }

    public void setOwnerId(int ownerId) {
        this.dataWatcher.updateObject(DW_OWNER_ID, ownerId);
    }

    public EntityPlayer getOwnerPlayer() {
        int id = this.getOwnerId();
        if (id >= 0 && this.worldObj != null) {
            Entity e = this.worldObj.getEntityByID(id);
            if (e instanceof EntityPlayer p) return p;
        }
        EntityLivingBase t = this.getThrower();
        return t instanceof EntityPlayer p ? p : null;
    }

    @Override
    protected float getGravityVelocity() {
        return this.isHooked() ? 0.0F : 0.025F;
    }

    @Override
    public void onUpdate() {
        this.lifeTicks++;
        EntityPlayer owner = this.getOwnerPlayer();

        if (!this.worldObj.isRemote) {
            if (owner == null || owner.isDead || owner.dimension != this.dimension || this.lifeTicks > 260) {
                this.setDead();
                return;
            }
            if (this.getDistanceSqToEntity(owner) > 48.0D * 48.0D) {
                this.setDead();
                return;
            }
            if (owner.isSneaking() && this.isHooked()) {
                this.setDead();
                return;
            }
        }

        if (this.isHooked()) {
            this.motionX = 0.0D;
            this.motionY = 0.0D;
            this.motionZ = 0.0D;
            this.prevPosX = this.posX;
            this.prevPosY = this.posY;
            this.prevPosZ = this.posZ;

            if (owner != null) {
                double dx = this.posX - owner.posX;
                double dy = this.posY - (owner.posY - owner.yOffset + 0.5D);
                double dz = this.posZ - owner.posZ;
                double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (dist < 1.8D) {
                    if (!this.worldObj.isRemote) {
                        this.setDead();
                    }
                    return;
                }
                double pull = Math.min(0.32D, 0.14D + dist * 0.012D);
                owner.motionX = owner.motionX * 0.82D + (dx / dist) * pull;
                owner.motionY = owner.motionY * 0.82D + (dy / dist) * pull + 0.065D;
                owner.motionZ = owner.motionZ * 0.82D + (dz / dist) * pull;
                owner.fallDistance = 0.0F;
                owner.isAirBorne = true;
                owner.onGround = false;
                owner.velocityChanged = true;
            }
            return;
        }

        super.onUpdate();
    }

    @Override
    protected void onImpact(MovingObjectPosition mop) {
        if (this.isHooked()) return;
        if (mop.entityHit != null && mop.entityHit == this.getOwnerPlayer()) return;

        if (!this.worldObj.isRemote) {
            this.setHooked(true);
            this.motionX = 0.0D;
            this.motionY = 0.0D;
            this.motionZ = 0.0D;
            this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "step.stone", 1.0F, 1.4F);
        }
    }

    @Override
    public Packet getSpawnPacketForThisEntity() {
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        DataOutputStream dataStream = new DataOutputStream(byteStream);
        try {
            dataStream.writeInt(NMFields.PACKET_GRAPPLING_HOOK);
            dataStream.writeInt(this.entityId);
            dataStream.writeDouble(this.posX);
            dataStream.writeDouble(this.posY);
            dataStream.writeDouble(this.posZ);
            dataStream.writeDouble(this.motionX);
            dataStream.writeDouble(this.motionY);
            dataStream.writeDouble(this.motionZ);
            dataStream.writeInt(this.getOwnerId());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new Packet250CustomPayload("btw|SE", byteStream.toByteArray());
    }

    @Override
    public int getTrackerViewDistance() { return 80; }

    @Override
    public int getTrackerUpdateFrequency() { return 2; }

    @Override
    public boolean getTrackMotion() { return true; }

    @Override
    public boolean shouldServerTreatAsOversized() { return false; }
}
