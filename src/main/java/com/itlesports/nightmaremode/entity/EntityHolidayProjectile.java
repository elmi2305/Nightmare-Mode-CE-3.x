package com.itlesports.nightmaremode.entity;

import api.entity.EntityWithCustomPacket;
import com.itlesports.nightmaremode.util.NMFields;
import net.minecraft.src.*;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;

public class EntityHolidayProjectile extends EntityThrowable implements EntityWithCustomPacket {
    public static final int TYPE_COAL = 0;
    public static final int TYPE_ICICLE = 1;
    private static final int DW_TYPE = 16;

    public EntityHolidayProjectile(World world) {
        super(world);
    }

    public EntityHolidayProjectile(World world, EntityLivingBase thrower, int type) {
        super(world, thrower);
        this.setProjType(type);
    }

    public EntityHolidayProjectile(World world, double x, double y, double z, int type) {
        super(world, x, y, z);
        this.setProjType(type);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DW_TYPE, (byte) 0);
    }

    public int getProjType() {
        return this.dataWatcher.getWatchableObjectByte(DW_TYPE) & 0xFF;
    }

    public void setProjType(int type) {
        this.dataWatcher.updateObject(DW_TYPE, (byte) type);
    }

    @Override
    protected void onImpact(MovingObjectPosition mop) {
        int type = this.getProjType();
        if (!this.worldObj.isRemote) {
            if (mop.entityHit instanceof EntityLivingBase target && target != this.getThrower()) {
                if (type == TYPE_COAL) {
                    target.attackEntityFrom(DamageSource.causeThrownDamage(this, this.getThrower()), 2.5F);
                    double mag = Math.max(0.1D, Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ));
                    target.motionX += (this.motionX / mag) * 1.45D;
                    target.motionZ += (this.motionZ / mag) * 1.45D;
                    target.motionY = Math.max(target.motionY, 0.45D);
                    target.isAirBorne = true;
                    target.velocityChanged = true;
                    this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "step.stone", 1.0F, 0.85F);
                } else if (type == TYPE_ICICLE) {
                    boolean hotTarget = target.isBurning() || target.isImmuneToFire() || target instanceof EntityBlaze || target instanceof EntityMagmaCube || target instanceof EntityGhast || target instanceof EntityPigZombie;
                    float dmg = hotTarget ? 9.0F : 4.5F;
                    target.attackEntityFrom(DamageSource.causeThrownDamage(this, this.getThrower()), dmg);
                    target.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 60, 1));
                    this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "random.glass", 0.9F, 1.4F);
                }
            }
            this.setDead();
        } else {
            for (int i = 0; i < 6; i++) {
                this.worldObj.spawnParticle(type == TYPE_COAL ? "smoke" : "snowballpoof",
                        this.posX, this.posY, this.posZ, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setByte("ProjType", (byte) this.getProjType());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        this.setProjType(nbt.getByte("ProjType"));
    }

    @Override
    public Packet getSpawnPacketForThisEntity() {
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        DataOutputStream dataStream = new DataOutputStream(byteStream);
        try {
            dataStream.writeInt(NMFields.PACKET_HOLIDAY_PROJ);
            dataStream.writeInt(this.entityId);
            dataStream.writeDouble(this.posX);
            dataStream.writeDouble(this.posY);
            dataStream.writeDouble(this.posZ);
            dataStream.writeDouble(this.motionX);
            dataStream.writeDouble(this.motionY);
            dataStream.writeDouble(this.motionZ);
            dataStream.writeByte(this.getProjType());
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
