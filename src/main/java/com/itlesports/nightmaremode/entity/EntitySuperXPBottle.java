package com.itlesports.nightmaremode.entity;

import api.entity.EntityWithCustomPacket;
import com.itlesports.nightmaremode.util.NMFields;
import net.minecraft.src.*;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;

public class EntitySuperXPBottle extends EntityThrowable implements EntityWithCustomPacket {
    public EntitySuperXPBottle(World world) {
        super(world);
    }

    public EntitySuperXPBottle(World world, EntityLivingBase thrower) {
        super(world, thrower);
    }

    public EntitySuperXPBottle(World world, double x, double y, double z) {
        super(world, x, y, z);
    }

    @Override
    protected float getGravityVelocity() {
        return 0.07F;
    }

    @Override
    protected void onImpact(MovingObjectPosition mop) {
        if (!this.worldObj.isRemote) {
            this.worldObj.playAuxSFX(2002, (int) Math.round(this.posX), (int) Math.round(this.posY), (int) Math.round(this.posZ), 0);
            int orbCount = 34 + this.rand.nextInt(14); // 34..47 XP orbs!
            for (int i = 0; i < orbCount; i++) {
                int value = 7 + this.rand.nextInt(8);
                EntityXPOrb orb = new EntityXPOrb(this.worldObj, this.posX, this.posY + 0.25D, this.posZ, value);
                orb.motionX = (this.rand.nextDouble() - 0.5D) * 0.45D;
                orb.motionY = 0.2D + this.rand.nextDouble() * 0.35D;
                orb.motionZ = (this.rand.nextDouble() - 0.5D) * 0.45D;
                this.worldObj.spawnEntityInWorld(orb);
            }
            this.setDead();
        }
    }

    @Override
    public Packet getSpawnPacketForThisEntity() {
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        DataOutputStream dataStream = new DataOutputStream(byteStream);
        try {
            dataStream.writeInt(NMFields.PACKET_SUPER_XP);
            dataStream.writeInt(this.entityId);
            dataStream.writeDouble(this.posX);
            dataStream.writeDouble(this.posY);
            dataStream.writeDouble(this.posZ);
            dataStream.writeDouble(this.motionX);
            dataStream.writeDouble(this.motionY);
            dataStream.writeDouble(this.motionZ);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new Packet250CustomPayload("btw|SE", byteStream.toByteArray());
    }

    @Override
    public int getTrackerViewDistance() { return 64; }

    @Override
    public int getTrackerUpdateFrequency() { return 10; }

    @Override
    public boolean getTrackMotion() { return true; }

    @Override
    public boolean shouldServerTreatAsOversized() { return false; }
}
