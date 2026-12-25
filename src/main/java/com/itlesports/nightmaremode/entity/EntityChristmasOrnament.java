package com.itlesports.nightmaremode.entity;

import api.entity.EntityWithCustomPacket;
import com.itlesports.nightmaremode.util.NMChristmasUtils;
import com.itlesports.nightmaremode.util.NMFields;
import net.minecraft.src.*;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.List;

public class EntityChristmasOrnament extends EntityThrowable implements EntityWithCustomPacket {
    public static final int TYPE_FROST = 0;
    public static final int TYPE_POP = 1;
    private static final int DW_TYPE = 16;

    public EntityChristmasOrnament(World world) {
        super(world);
    }

    public EntityChristmasOrnament(World world, EntityLivingBase thrower, int type) {
        super(world, thrower);
        this.setOrnamentType(type);
    }

    public EntityChristmasOrnament(World world, double x, double y, double z, int type) {
        super(world, x, y, z);
        this.setOrnamentType(type);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DW_TYPE, (byte) 0);
    }

    public int getOrnamentType() {
        return this.dataWatcher.getWatchableObjectByte(DW_TYPE) & 0xFF;
    }

    public void setOrnamentType(int type) {
        this.dataWatcher.updateObject(DW_TYPE, (byte) type);
    }

    @Override
    protected void onImpact(MovingObjectPosition mop) {
        int type = this.getOrnamentType();
        if (!this.worldObj.isRemote) {
            this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "random.glass", 1.0F, 1.1F);
            AxisAlignedBB box = this.boundingBox.expand(2.6D, 2.0D, 2.6D);
            List<EntityLivingBase> nearby = this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, box);
            for (EntityLivingBase living : nearby) {
                if (living == this.getThrower()) continue;
                if (type == TYPE_FROST) {
                    living.attackEntityFrom(DamageSource.causeThrownDamage(this, this.getThrower()), 4.0F);
                    living.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 110, 2));
                } else {
                    living.attackEntityFrom(DamageSource.causeThrownDamage(this, this.getThrower()), 5.5F);
                    double dx = living.posX - this.posX;
                    double dz = living.posZ - this.posZ;
                    double dist = Math.max(0.25D, Math.sqrt(dx * dx + dz * dz));
                    living.motionX += (dx / dist) * 0.65D;
                    living.motionY += 0.35D;
                    living.motionZ += (dz / dist) * 0.65D;
                    living.velocityChanged = true;
                }
            }
            if (type == TYPE_POP) {
                NMChristmasUtils.spawnPresentFireworkBurst(this.worldObj, this.posX, this.posY, this.posZ, 0x2E9E3C, 0xE63939);
            }
            this.setDead();
        } else {
            for (int i = 0; i < 10; i++) {
                this.worldObj.spawnParticle(type == TYPE_FROST ? "snowballpoof" : "fireworksSpark",
                        this.posX, this.posY, this.posZ,
                        (this.rand.nextDouble() - 0.5D) * 0.25D,
                        this.rand.nextDouble() * 0.25D,
                        (this.rand.nextDouble() - 0.5D) * 0.25D);
            }
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setByte("OrnamentType", (byte) this.getOrnamentType());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        this.setOrnamentType(nbt.getByte("OrnamentType"));
    }

    @Override
    public Packet getSpawnPacketForThisEntity() {
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        DataOutputStream dataStream = new DataOutputStream(byteStream);
        try {
            dataStream.writeInt(NMFields.PACKET_ORNAMENT);
            dataStream.writeInt(this.entityId);
            dataStream.writeDouble(this.posX);
            dataStream.writeDouble(this.posY);
            dataStream.writeDouble(this.posZ);
            dataStream.writeDouble(this.motionX);
            dataStream.writeDouble(this.motionY);
            dataStream.writeDouble(this.motionZ);
            dataStream.writeByte(this.getOrnamentType());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new Packet250CustomPayload("btw|SE", byteStream.toByteArray());
    }

    @Override
    public int getTrackerViewDistance() {
        return 64;
    }

    @Override
    public int getTrackerUpdateFrequency() {
        return 10;
    }

    @Override
    public boolean getTrackMotion() {
        return true;
    }

    @Override
    public boolean shouldServerTreatAsOversized() {
        return false;
    }
}
