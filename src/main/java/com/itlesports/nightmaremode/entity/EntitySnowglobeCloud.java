package com.itlesports.nightmaremode.entity;

import api.entity.EntityWithCustomPacket;
import com.itlesports.nightmaremode.item.items.christmas.ItemSnowglobe;
import com.itlesports.nightmaremode.util.NMFields;
import net.minecraft.src.*;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.List;

public class EntitySnowglobeCloud extends EntityLivingBase implements EntityWithCustomPacket {
    private int lifeTimer = 220;
    private double radius = 4.5D;
    private int variant = 0;

    public EntitySnowglobeCloud(World world) {
        super(world);
        this.setSize(0.0F, 0.0F);
        this.noClip = true;
        this.isImmuneToFire = true;
        this.renderDistanceWeight = 0.0D;
        this.setInvisible(true);
    }

    public EntitySnowglobeCloud(World world, double x, double y, double z, double rad, int variant) {
        this(world);
        this.radius = rad;
        this.variant = MathHelper.clamp_int(variant, 0, ItemSnowglobe.VARIANTS.length - 1);
        this.setPosition(x, y + 0.6D, z);
    }

    public EntitySnowglobeCloud(World world, double rad, int variant) {
        this(world);
        this.radius = rad;
        this.variant = MathHelper.clamp_int(variant, 0, ItemSnowglobe.VARIANTS.length - 1);
    }

    @Override
    protected float getSoundVolume() {
        return 0.0F;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return false;
    }

    @Override
    public void knockBack(Entity entity, float strength, double dx, double dz) {}

    @Override
    public float knockbackMagnitude() {
        return 0.0F;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        this.motionX = this.motionY = this.motionZ = 0.0D;

        if (--this.lifeTimer <= 0) {
            this.setDead();
            return;
        }

        if (this.worldObj.isRemote) {
            this.spawnCloudParticles();
        } else {
            this.applyCloudEffect();
        }
    }

    private void spawnCloudParticles() {
        int rgb = ItemSnowglobe.COLORS[this.variant];
        double rCol = Math.max(0.01D, ((rgb >> 16) & 0xFF) / 255.0D);
        double gCol = ((rgb >> 8) & 0xFF) / 255.0D;
        double bCol = (rgb & 0xFF) / 255.0D;

        int count = MathHelper.floor_double(4.2D * this.radius);
        for (int i = 0; i < count; i++) {
            double u = this.rand.nextDouble();
            double v = this.rand.nextDouble();
            double w = this.rand.nextDouble();
            double theta = 2.0D * Math.PI * u;
            double phi = Math.acos(2.0D * v - 1.0D);
            double r = this.radius * Math.cbrt(w);
            double sinPhi = Math.sin(phi);

            double px = this.posX + r * sinPhi * Math.cos(theta);
            double py = this.posY + r * sinPhi * Math.sin(theta) * 0.65D;
            double pz = this.posZ + r * Math.cos(phi);

            this.worldObj.spawnParticle("reddust", px, py, pz, rCol, gCol, bCol);
            if (this.rand.nextInt(4) == 0) {
                this.worldObj.spawnParticle("snowshovel", px, py, pz, 0.0D, 0.03D, 0.0D);
            }
        }
    }

    private void applyCloudEffect() {
        int potionId = ItemSnowglobe.POTION_IDS[this.variant];
        boolean isNegative = ItemSnowglobe.IS_NEGATIVE[this.variant];

        AxisAlignedBB box = this.boundingBox.expand(this.radius, this.radius * 0.7D, this.radius);
        List<EntityLivingBase> entities = this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, box);

        for (EntityLivingBase living : entities) {
            if (living instanceof EntitySnowglobeCloud) continue;
            if (isNegative && living instanceof EntityPlayer) continue;
            if (!isNegative && !(living instanceof EntityPlayer)) continue;

            if (potionId == Potion.field_76443_y.id) {
                // saturation (amplifier 0)
                if (this.ticksExisted % 20 == 0) {
                    living.addPotionEffect(new PotionEffect(potionId, 20, 0));
                }
            } else {
                if (!living.isPotionActive(potionId)) {
                    living.addPotionEffect(new PotionEffect(potionId, 80, 0));
                }
            }
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        nbt.setInteger("Life", this.lifeTimer);
        nbt.setDouble("Radius", this.radius);
        nbt.setByte("Variant", (byte) this.variant);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        this.lifeTimer = nbt.getInteger("Life");
        this.radius = nbt.hasKey("Radius") ? nbt.getDouble("Radius") : 4.5D;
        this.variant = MathHelper.clamp_int(nbt.getByte("Variant"), 0, ItemSnowglobe.VARIANTS.length - 1);
    }

    @Override
    public ItemStack getHeldItem() { return null; }

    @Override
    public ItemStack getCurrentItemOrArmor(int slot) { return null; }

    @Override
    public void setCurrentItemOrArmor(int slot, ItemStack stack) {}

    @Override
    public ItemStack[] getLastActiveItems() { return new ItemStack[0]; }

    @Override
    public Packet getSpawnPacketForThisEntity() {
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        DataOutputStream dataStream = new DataOutputStream(byteStream);
        try {
            dataStream.writeInt(NMFields.PACKET_SNOWGLOBE_CLOUD);
            dataStream.writeInt(this.entityId);
            dataStream.writeDouble(this.radius);
            dataStream.writeByte(this.variant);
            new Packet24MobSpawn(this).writePacketData(dataStream);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new Packet250CustomPayload("btw|SE", byteStream.toByteArray());
    }

    @Override
    public int getTrackerViewDistance() { return 80; }

    @Override
    public int getTrackerUpdateFrequency() { return 3; }

    @Override
    public boolean getTrackMotion() { return false; }

    @Override
    public boolean shouldServerTreatAsOversized() { return false; }
}
