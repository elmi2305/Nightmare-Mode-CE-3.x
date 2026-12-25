package com.itlesports.nightmaremode.entity;

import api.entity.EntityWithCustomPacket;
import com.itlesports.nightmaremode.item.items.christmas.ItemSnowglobe;
import com.itlesports.nightmaremode.util.NMFields;
import net.minecraft.src.*;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;

public class EntitySnowglobe extends EntityThrowable implements EntityWithCustomPacket {
    private static final int DW_VARIANT = 16;

    public EntitySnowglobe(World world) {
        super(world);
    }

    public EntitySnowglobe(World world, EntityLivingBase thrower, int variant) {
        super(world, thrower);
        this.setVariant(variant);
    }

    public EntitySnowglobe(World world, double x, double y, double z, int variant) {
        super(world, x, y, z);
        this.setVariant(variant);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DW_VARIANT, (byte) 0);
    }

    public int getVariant() {
        return this.dataWatcher.getWatchableObjectByte(DW_VARIANT) & 0xFF;
    }

    public void setVariant(int variant) {
        this.dataWatcher.updateObject(DW_VARIANT, (byte) MathHelper.clamp_int(variant, 0, ItemSnowglobe.VARIANTS.length - 1));
    }

    @Override
    protected void onImpact(MovingObjectPosition mop) {
        if (!this.worldObj.isRemote) {
            this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "random.glass", 1.0F, 1.15F);
            EntitySnowglobeCloud cloud = new EntitySnowglobeCloud(this.worldObj, this.posX, this.posY, this.posZ, 4.5D, this.getVariant());
            this.worldObj.spawnEntityInWorld(cloud);
            this.setDead();
        } else {
            for (int i = 0; i < 12; i++) {
                this.worldObj.spawnParticle("snowballpoof", this.posX, this.posY, this.posZ,
                        (this.rand.nextDouble() - 0.5D) * 0.25D,
                        this.rand.nextDouble() * 0.2D,
                        (this.rand.nextDouble() - 0.5D) * 0.25D);
            }
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setByte("GlobeVariant", (byte) this.getVariant());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        this.setVariant(nbt.getByte("GlobeVariant"));
    }

    @Override
    public Packet getSpawnPacketForThisEntity() {
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        DataOutputStream dataStream = new DataOutputStream(byteStream);
        try {
            dataStream.writeInt(NMFields.PACKET_SNOWGLOBE);
            dataStream.writeInt(this.entityId);
            dataStream.writeDouble(this.posX);
            dataStream.writeDouble(this.posY);
            dataStream.writeDouble(this.posZ);
            dataStream.writeDouble(this.motionX);
            dataStream.writeDouble(this.motionY);
            dataStream.writeDouble(this.motionZ);
            dataStream.writeByte(this.getVariant());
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
