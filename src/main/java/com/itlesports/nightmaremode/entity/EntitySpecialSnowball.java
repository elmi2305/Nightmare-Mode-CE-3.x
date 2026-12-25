package com.itlesports.nightmaremode.entity;

import api.entity.EntityWithCustomPacket;
import com.itlesports.nightmaremode.util.NMFields;
import net.minecraft.src.*;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;

public class EntitySpecialSnowball extends EntityThrowable implements EntityWithCustomPacket {
    public static final int TYPE_SUPER = 0;
    public static final int TYPE_TELEPORT = 1;
    public static final int TYPE_FROSTBITE = 2;
    private static final int DW_TYPE = 16;

    public EntitySpecialSnowball(World world) {
        super(world);
    }

    public EntitySpecialSnowball(World world, EntityLivingBase thrower, int type) {
        super(world, thrower);
        this.setSnowballType(type);
    }

    public EntitySpecialSnowball(World world, double x, double y, double z, int type) {
        super(world, x, y, z);
        this.setSnowballType(type);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DW_TYPE, (byte) 0);
    }

    public int getSnowballType() {
        return this.dataWatcher.getWatchableObjectByte(DW_TYPE) & 0xFF;
    }

    public void setSnowballType(int type) {
        this.dataWatcher.updateObject(DW_TYPE, (byte) type);
    }

    @Override
    protected void onImpact(MovingObjectPosition mop) {
        int type = this.getSnowballType();
        EntityLivingBase thrower = this.getThrower();

        if (!this.worldObj.isRemote) {
            if (type == TYPE_SUPER) {
                if (mop.entityHit instanceof EntityLivingBase hitEntity && thrower != null && hitEntity != thrower) {
                    hitEntity.attackEntityFrom(DamageSource.causeThrownDamage(this, thrower), 0.5F);
                    double dx = thrower.posX - hitEntity.posX;
                    double dy = thrower.posY - hitEntity.posY;
                    double dz = thrower.posZ - hitEntity.posZ;
                    Vec3 vec = Vec3.createVectorHelper(dx, dy, dz).normalize();
                    // pulls mobs a LOT harder than a regular snowball
                    hitEntity.motionX = vec.xCoord * 2.15D;
                    hitEntity.motionZ = vec.zCoord * 2.15D;
                    hitEntity.motionY = Math.min(1.25D, Math.max(0.55D, vec.yCoord * 0.75D + 0.55D));
                    hitEntity.isAirBorne = true;
                    hitEntity.onGround = false;
                    hitEntity.velocityChanged = true;
                }
            } else if (type == TYPE_TELEPORT) {
                if (thrower != null) {
                    if (mop.entityHit instanceof EntityLivingBase target && target != thrower) {
                        double tx = target.posX;
                        double ty = target.posY;
                        double tz = target.posZ;
                        double px = thrower.posX;
                        double py = thrower.posY;
                        double pz = thrower.posZ;

                        target.setPositionAndUpdate(px, py, pz);
                        if (thrower instanceof EntityPlayerMP mp) {
                            mp.setPositionAndUpdate(tx, ty, tz);
                        } else {
                            thrower.setPositionAndUpdate(tx, ty, tz);
                        }
                        this.worldObj.playSoundEffect(tx, ty, tz, "mob.endermen.portal", 1.0F, 1.2F);
                        this.worldObj.playSoundEffect(px, py, pz, "mob.endermen.portal", 1.0F, 1.2F);
                    } else {
                        // acts as an ender pearl when thrown at a block
                        if (thrower instanceof EntityPlayerMP mp) {
                            if (!mp.playerNetServerHandler.connectionClosed && mp.worldObj == this.worldObj) {
                                if (mp.isRiding()) {
                                    mp.mountEntity(null);
                                }
                                mp.setPositionAndUpdate(this.posX, this.posY, this.posZ);
                                mp.fallDistance = 0.0F;
                                mp.attackEntityFrom(DamageSource.fall, 4.0F);
                            }
                        } else {
                            thrower.setPositionAndUpdate(this.posX, this.posY, this.posZ);
                            thrower.fallDistance = 0.0F;
                        }
                        this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "mob.endermen.portal", 1.0F, 1.1F);
                    }
                }
            } else if (type == TYPE_FROSTBITE) {
                if (mop.entityHit instanceof EntityLivingBase hitEntity && hitEntity != thrower) {
                    hitEntity.attackEntityFrom(DamageSource.causeThrownDamage(this, thrower), 3.0F);
                    hitEntity.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 90, 3));
                }
            }
            this.setDead();
        } else {
            for (int i = 0; i < 8; i++) {
                this.worldObj.spawnParticle(type == TYPE_TELEPORT ? "portal" : "snowballpoof",
                        this.posX, this.posY, this.posZ, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setByte("SnowballType", (byte) this.getSnowballType());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        this.setSnowballType(nbt.getByte("SnowballType"));
    }

    @Override
    public Packet getSpawnPacketForThisEntity() {
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        DataOutputStream dataStream = new DataOutputStream(byteStream);
        try {
            dataStream.writeInt(NMFields.PACKET_SPECIAL_SNOWBALL);
            dataStream.writeInt(this.entityId);
            dataStream.writeDouble(this.posX);
            dataStream.writeDouble(this.posY);
            dataStream.writeDouble(this.posZ);
            dataStream.writeDouble(this.motionX);
            dataStream.writeDouble(this.motionY);
            dataStream.writeDouble(this.motionZ);
            dataStream.writeByte(this.getSnowballType());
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
