package com.itlesports.nightmaremode.entity;

import api.entity.EntityWithCustomPacket;
import com.itlesports.nightmaremode.block.NMBlocks;
import com.itlesports.nightmaremode.block.tileEntities.TileEntityChristmasPresent;
import com.itlesports.nightmaremode.util.ChristmasPresentLoot;
import com.itlesports.nightmaremode.util.ChristmasPresentRarity;
import com.itlesports.nightmaremode.util.NMFields;
import net.minecraft.src.*;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;

public class EntityFallingPresent extends Entity implements EntityWithCustomPacket {
    private static final int DW_RARITY = 16;
    private static final int DW_FALL_SPEED = 17;
    private static final float MIN_FALL_SPEED = 0.062F;
    private static final float MAX_SPEED_BONUS = 0.30F;
    private int fallTicks = 0;
    private long expiresAt;

    public EntityFallingPresent(World world) {
        super(world);
        this.setSize(0.5F, 0.5F);
        this.preventEntitySpawning = false;
        this.noClip = true;
        this.ignoreFrustumCheck = true;
        this.renderDistanceWeight = 10.0D;
    }

    public EntityFallingPresent(World world, double x, double y, double z, ChristmasPresentRarity rarity) {
        this(world, x, y, z, rarity, MIN_FALL_SPEED * (1.0F + world.rand.nextFloat() * MAX_SPEED_BONUS));
    }

    public EntityFallingPresent(World world, double x, double y, double z, ChristmasPresentRarity rarity, float fallSpeed) {
        this(world);
        this.setPosition(x, y, z);
        this.setRarity(rarity);
        this.setFallSpeed(fallSpeed);
        this.expiresAt = world.getTotalWorldTime() + this.getRarity().getLifetimeTicks();
    }

    @Override
    protected void entityInit() {
        this.dataWatcher.addObject(DW_RARITY, (byte) 0);
        this.dataWatcher.addObject(DW_FALL_SPEED, MIN_FALL_SPEED);
    }

    public float getFallSpeed() {
        float speed = this.dataWatcher.getWatchableObjectFloat(DW_FALL_SPEED);
        return speed >= MIN_FALL_SPEED ? speed : MIN_FALL_SPEED;
    }

    public void setFallSpeed(float fallSpeed) {
        this.dataWatcher.updateObject(DW_FALL_SPEED, Math.max(MIN_FALL_SPEED, fallSpeed));
    }

    public ChristmasPresentRarity getRarity() {
        return ChristmasPresentRarity.fromId(this.dataWatcher.getWatchableObjectByte(DW_RARITY));
    }

    public void setRarity(ChristmasPresentRarity rarity) {
        this.dataWatcher.updateObject(DW_RARITY, (byte) (rarity != null ? rarity.getId() : 0));
    }

    @Override
    public boolean canBeCollidedWith() {
        return !this.isDead;
    }

    @Override
    public boolean interactFirst(EntityPlayer player) {
        if (!this.worldObj.isRemote && !this.isDead) {
            ChristmasPresentRarity rarity = this.getRarity();
            this.setDead();
            if (this.worldObj.getTotalWorldTime() >= this.expiresAt) return true;
            ChristmasPresentLoot.openPresent(this.worldObj, player, this.posX, this.posY + 0.25D, this.posZ, rarity);
        }
        return true;
    }

    @Override
    public void onUpdate() {
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        this.fallTicks++;

        // slow, smooth floaty descent (randomized between base speed and +30%)
        this.motionX = 0.0D;
        this.motionY = -this.getFallSpeed();
        this.motionZ = 0.0D;
        this.posY += this.motionY;
        this.setPosition(this.posX, this.posY, this.posZ);

        if (this.worldObj.isRemote) {
            this.rotationYaw = (this.rotationYaw + 1.6F) % 360.0F;
            if (this.fallTicks % 2 == 0) {
                double px = this.posX + (this.rand.nextDouble() - 0.5D) * 0.45D;
                double py = this.posY + 0.35D + this.rand.nextDouble() * 0.25D;
                double pz = this.posZ + (this.rand.nextDouble() - 0.5D) * 0.45D;
                this.worldObj.spawnParticle("snowshovel", px, py, pz, 0.0D, 0.02D, 0.0D);
                if (this.fallTicks % 4 == 0) {
                    this.worldObj.spawnParticle("fireworksSpark", px, py, pz,
                            (this.rand.nextDouble() - 0.5D) * 0.03D,
                            0.04D,
                            (this.rand.nextDouble() - 0.5D) * 0.03D);
                }
            }
            return;
        }

        if (this.posY < 1.0D || this.fallTicks > 2400 || this.worldObj.getTotalWorldTime() >= this.expiresAt) {
            this.setDead();
            return;
        }

        int bx = MathHelper.floor_double(this.posX);
        int by = MathHelper.floor_double(this.posY);
        int bz = MathHelper.floor_double(this.posZ);

        int belowY = MathHelper.floor_double(this.posY - 0.08D);
        if (!isPassThrough(this.worldObj, bx, belowY, bz)) {
            int placeY = belowY + 1;
            // overwrite snow layers or other replaceable nonsolid blocks at landing spot
            if (!canOverwriteOnLand(this.worldObj, bx, placeY, bz)) placeY = by;
            if (canOverwriteOnLand(this.worldObj, bx, placeY, bz)
                    && this.worldObj.setBlock(bx, placeY, bz, NMBlocks.christmasPresent.blockID, this.getRarity().getId(), 3)) {
                if (this.worldObj.getBlockTileEntity(bx, placeY, bz) instanceof TileEntityChristmasPresent present) {
                    present.setExpiry(this.expiresAt);
                }
                this.worldObj.playSoundEffect(bx + 0.5D, placeY + 0.5D, bz + 0.5D, "step.snow", 0.7F, 1.15F);
            }
            this.setDead();
        }
    }

    private static boolean isPassThrough(World world, int x, int y, int z) {
        if (y < 0 || y >= 256) return true;
        int id = world.getBlockId(x, y, z);
        if (id == 0) return true;
        Block block = Block.blocksList[id];
        if (block == null) return true;

        if (block == Block.snow
                || block == Block.web
                || block == Block.leaves
                || block == Block.vine
                || block == Block.tallGrass
                || block == Block.deadBush
                || block == Block.plantYellow
                || block == Block.plantRed
                || block == Block.mushroomBrown
                || block == Block.mushroomRed
                || block.getUnlocalizedName().toLowerCase().contains("vinetrap")) {
            return true;
        }
        Material mat = block.blockMaterial;
        if (mat == Material.leaves || mat == Material.vine || mat == Material.plants || mat == Material.web || mat == Material.snow || mat == Material.circuits || mat == Material.fire) {
            return true;
        }
        return block.getCollisionBoundingBoxFromPool(world, x, y, z) == null && !mat.isLiquid();
    }

    private static boolean canOverwriteOnLand(World world, int x, int y, int z) {
        if (y < 1 || y >= 255) return false;
        int id = world.getBlockId(x, y, z);
        if (id == 0) return true;
        Block block = Block.blocksList[id];
        if (block == null) return true;
        if (block == Block.snow || block == Block.tallGrass || block == Block.deadBush || block == Block.vine || block == Block.web || block.getUnlocalizedName().toLowerCase().contains("vinetrap")) {
            return true;
        }
        return block.blockMaterial.isReplaceable();
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound nbt) {
        this.setRarity(ChristmasPresentRarity.fromId(nbt.getByte("Rarity")));
        this.fallTicks = nbt.getInteger("FallTicks");
        this.setFallSpeed(nbt.hasKey("FallSpeed") ? nbt.getFloat("FallSpeed") : MIN_FALL_SPEED);
        this.expiresAt = nbt.hasKey("ExpiresAt") ? nbt.getLong("ExpiresAt")
                : this.worldObj.getTotalWorldTime() + this.getRarity().getLifetimeTicks();
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound nbt) {
        nbt.setByte("Rarity", (byte) this.getRarity().getId());
        nbt.setInteger("FallTicks", this.fallTicks);
        nbt.setFloat("FallSpeed", this.getFallSpeed());
        nbt.setLong("ExpiresAt", this.expiresAt);
    }

    @Override
    public Packet getSpawnPacketForThisEntity() {
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        DataOutputStream dataStream = new DataOutputStream(byteStream);
        try {
            dataStream.writeInt(NMFields.PACKET_FALLING_PRESENT);
            dataStream.writeInt(this.entityId);
            dataStream.writeDouble(this.posX);
            dataStream.writeDouble(this.posY);
            dataStream.writeDouble(this.posZ);
            dataStream.writeByte(this.getRarity().getId());
            dataStream.writeFloat(this.getFallSpeed());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new Packet250CustomPayload("btw|SE", byteStream.toByteArray());
    }

    @Override
    public int getTrackerViewDistance() {
        return 96;
    }

    @Override
    public int getTrackerUpdateFrequency() {
        return 3;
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
