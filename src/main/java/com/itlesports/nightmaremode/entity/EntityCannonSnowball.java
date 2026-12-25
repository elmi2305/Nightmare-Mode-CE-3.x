package com.itlesports.nightmaremode.entity;

import api.entity.EntityWithCustomPacket;
import com.itlesports.nightmaremode.util.NMFields;
import net.minecraft.src.*;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;

public class EntityCannonSnowball extends EntityThrowable implements EntityWithCustomPacket {
    public EntityCannonSnowball(World world) {
        super(world);
        this.setSize(0.5F, 0.5F);
    }

    public EntityCannonSnowball(World world, EntityLivingBase thrower) {
        super(world, thrower);
        this.setSize(0.5F, 0.5F);
        this.motionX *= 1.35D;
        this.motionY *= 1.35D;
        this.motionZ *= 1.35D;
    }

    public EntityCannonSnowball(World world, double x, double y, double z) {
        super(world, x, y, z);
        this.setSize(0.5F, 0.5F);
    }

    @Override
    protected void onImpact(MovingObjectPosition mop) {
        if (!this.worldObj.isRemote) {
            if (mop.entityHit instanceof EntityLivingBase target && target != this.getThrower()) {
                target.attackEntityFrom(DamageSource.causeThrownDamage(this, this.getThrower()), 5.5F);
                // knock enemies BACK away (no snowball pulling!)
                double mag = Math.max(0.1D, Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ));
                target.motionX += (this.motionX / mag) * 1.45D;
                target.motionZ += (this.motionZ / mag) * 1.45D;
                target.motionY = Math.max(target.motionY, 0.42D);
                target.isAirBorne = true;
                target.velocityChanged = true;
            }
            this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "step.snow", 1.0F, 0.75F);
            this.setDead();
        } else {
            for (int i = 0; i < 10; i++) {
                this.worldObj.spawnParticle("snowballpoof", this.posX, this.posY, this.posZ, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    @Override
    public Packet getSpawnPacketForThisEntity() {
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        DataOutputStream dataStream = new DataOutputStream(byteStream);
        try {
            dataStream.writeInt(NMFields.PACKET_CANNON_SNOWBALL);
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
