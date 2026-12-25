package com.itlesports.nightmaremode.entity;

import api.entity.EntityWithCustomPacket;
import api.block.blocks.CropsBlock;
import com.itlesports.nightmaremode.entity.underworld.EntityBlackHole;
import com.itlesports.nightmaremode.item.items.christmas.ItemJellyBall;
import com.itlesports.nightmaremode.util.NMFields;
import net.minecraft.src.*;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.List;

public class EntityJellyBall extends EntityThrowable implements EntityWithCustomPacket {
    private static final int DW_COLOR = 16;

    public EntityJellyBall(World world) {
        super(world);
    }

    public EntityJellyBall(World world, EntityLivingBase thrower, int colorMeta) {
        super(world, thrower);
        this.setColorMeta(colorMeta);
    }

    public EntityJellyBall(World world, double x, double y, double z, int colorMeta) {
        super(world, x, y, z);
        this.setColorMeta(colorMeta);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(DW_COLOR, (byte) 0);
    }

    public int getColorMeta() {
        return this.dataWatcher.getWatchableObjectByte(DW_COLOR) & 0xFF;
    }

    public void setColorMeta(int colorMeta) {
        this.dataWatcher.updateObject(DW_COLOR, (byte) MathHelper.clamp_int(colorMeta, 0, ItemJellyBall.COLOR_LAVA));
    }

    private int[] resolvePlacementPos(MovingObjectPosition mop) {
        int wx, wy, wz;
        if (mop.entityHit != null) {
            wx = MathHelper.floor_double(mop.entityHit.posX);
            wy = MathHelper.floor_double(mop.entityHit.posY);
            wz = MathHelper.floor_double(mop.entityHit.posZ);
        } else {
            wx = mop.blockX;
            wy = mop.blockY;
            wz = mop.blockZ;
            switch (mop.sideHit) {
                case 0 -> wy--;
                case 1 -> wy++;
                case 2 -> wz--;
                case 3 -> wz++;
                case 4 -> wx--;
                case 5 -> wx++;
            }
        }
        return new int[]{wx, wy, wz};
    }

    @Override
    protected void onImpact(MovingObjectPosition mop) {
        int color = this.getColorMeta();

        if (!this.worldObj.isRemote) {
            if (color == ItemJellyBall.COLOR_BLACK) {
                EntityBlackHole hole = new EntityBlackHole(this.worldObj, this.posX, this.posY, this.posZ, 3.0D)
                        .setEnemiesOnly(true)
                        .setLifeTimer(120);
                this.worldObj.spawnEntityInWorld(hole);
                this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "mob.endermen.portal", 1.2F, 0.7F);
                this.setDead();
                return;
            }

            if (color == ItemJellyBall.COLOR_WHITE) {
                int[] pos = resolvePlacementPos(mop);
                if (mop.entityHit instanceof EntityLivingBase living) {
                    living.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 80, 1));
                }
                if (pos[1] > 0 && pos[1] < 255 && this.worldObj.isAirBlock(pos[0], pos[1], pos[2])) {
                    this.worldObj.setBlock(pos[0], pos[1], pos[2], Block.web.blockID, 0, 3);
                }
                this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "step.cloth", 0.9F, 1.3F);
                this.setDead();
                return;
            }

            if (color == ItemJellyBall.COLOR_FIRE) {
                int[] pos = resolvePlacementPos(mop);
                if (mop.entityHit != null) {
                    mop.entityHit.setFire(6);
                }
                if (pos[1] > 0 && pos[1] < 255 && this.worldObj.isAirBlock(pos[0], pos[1], pos[2])) {
                    this.worldObj.setBlock(pos[0], pos[1], pos[2], Block.fire.blockID, 0, 3);
                }
                this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "fire.ignite", 1.0F, 1.0F);
                this.setDead();
                return;
            }

            if (color == ItemJellyBall.COLOR_WATER) {
                int[] pos = resolvePlacementPos(mop);
                if (pos[1] > 0 && pos[1] < 255 && (this.worldObj.isAirBlock(pos[0], pos[1], pos[2]) || Block.blocksList[this.worldObj.getBlockId(pos[0], pos[1], pos[2])].blockMaterial.isReplaceable())) {
                    this.worldObj.setBlock(pos[0], pos[1], pos[2], Block.waterMoving.blockID, 0, 3);
                }
                this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "random.splash", 1.0F, 1.0F);
                this.setDead();
                return;
            }

            if (color == ItemJellyBall.COLOR_LAVA) {
                int[] pos = resolvePlacementPos(mop);
                if (pos[1] > 0 && pos[1] < 255 && (this.worldObj.isAirBlock(pos[0], pos[1], pos[2]) || Block.blocksList[this.worldObj.getBlockId(pos[0], pos[1], pos[2])].blockMaterial.isReplaceable())) {
                    this.worldObj.setBlock(pos[0], pos[1], pos[2], Block.lavaMoving.blockID, 0, 3);
                }
                this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "liquid.lava", 1.0F, 0.9F);
                this.setDead();
                return;
            }

            if (color == ItemJellyBall.COLOR_GROWTH) {
                int cx = MathHelper.floor_double(this.posX);
                int cy = MathHelper.floor_double(this.posY);
                int cz = MathHelper.floor_double(this.posZ);
                for (int dx = -5; dx <= 5; dx++) {
                    for (int dy = -2; dy <= 2; dy++) {
                        for (int dz = -5; dz <= 5; dz++) {
                            int x = cx + dx;
                            int y = cy + dy;
                            int z = cz + dz;
                            int id = this.worldObj.getBlockId(x, y, z);
                            if (id == 0) continue;
                            Block b = Block.blocksList[id];
                            if (b instanceof BlockCrops || b instanceof BlockStem) {
                                this.worldObj.setBlockMetadataWithNotify(x, y, z, 7, 3);
                            } else if (b instanceof BlockNetherStalk) {
                                this.worldObj.setBlockMetadataWithNotify(x, y, z, 3, 3);
                            } else if (b instanceof CropsBlock) {
                                this.worldObj.setBlockMetadataWithNotify(x, y, z, 7, 3);
                            }
                        }
                    }
                }
                this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "random.levelup", 0.8F, 1.4F);
                this.setDead();
                return;
            }

            if (color == ItemJellyBall.COLOR_EXPLOSIVE) {
                // 1:1 lossless block-dropping explosion
                int cx = MathHelper.floor_double(this.posX);
                int cy = MathHelper.floor_double(this.posY);
                int cz = MathHelper.floor_double(this.posZ);
                int r = 3;
                for (int dx = -r; dx <= r; dx++) {
                    for (int dy = -r; dy <= r; dy++) {
                        for (int dz = -r; dz <= r; dz++) {
                            if (dx * dx + dy * dy + dz * dz > r * r + 1) continue;
                            int x = cx + dx;
                            int y = cy + dy;
                            int z = cz + dz;
                            if (y <= 1 || y >= 255) continue;
                            int id = this.worldObj.getBlockId(x, y, z);
                            if (id == 0) continue;
                            Block b = Block.blocksList[id];
                            if (b == null) continue;
                            float hardness = b.getBlockHardness(this.worldObj, x, y, z);
                            if (hardness < 0.0F || b.getExplosionResistance(this) > 50.0F) continue;
                            int meta = this.worldObj.getBlockMetadata(x, y, z);
                            b.dropBlockAsItemWithChance(this.worldObj, x, y, z, meta, 1.0F, 0);
                            this.worldObj.setBlockToAir(x, y, z);
                        }
                    }
                }
                AxisAlignedBB box = this.boundingBox.expand(4.0D, 4.0D, 4.0D);
                List<EntityLivingBase> victims = this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, box);
                for (EntityLivingBase v : victims) {
                    v.attackEntityFrom(DamageSource.setExplosionSource(null), 8.0F);
                }
                this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "random.explode", 1.8F, 0.9F);
                this.setDead();
                return;
            }

            if (color == ItemJellyBall.COLOR_SHUFFLE) {
                // select 4x4x4 area, randomly rearrange blocks, then update each so illegal block states cannot remain
                int sx = MathHelper.floor_double(this.posX) - 2;
                int sy = MathHelper.floor_double(this.posY) - 2;
                int sz = MathHelper.floor_double(this.posZ) - 2;
                java.util.List<int[]> coords = new java.util.ArrayList<>(64);
                java.util.List<int[]> blocks = new java.util.ArrayList<>(64);
                for (int dx = 0; dx < 4; dx++) {
                    for (int dy = 0; dy < 4; dy++) {
                        for (int dz = 0; dz < 4; dz++) {
                            int x = sx + dx;
                            int y = sy + dy;
                            int z = sz + dz;
                            if (y <= 1 || y >= 254) continue;
                            if (this.worldObj.getBlockTileEntity(x, y, z) != null) continue;
                            int id = this.worldObj.getBlockId(x, y, z);
                            if (id != 0) {
                                Block b = Block.blocksList[id];
                                if (b == null || b.getBlockHardness(this.worldObj, x, y, z) < 0.0F) continue;
                            }
                            coords.add(new int[]{x, y, z});
                            blocks.add(new int[]{id, this.worldObj.getBlockMetadata(x, y, z)});
                        }
                    }
                }
                java.util.Collections.shuffle(blocks, this.rand);
                for (int i = 0; i < coords.size(); i++) {
                    int[] c = coords.get(i);
                    int[] b = blocks.get(i);
                    this.worldObj.setBlock(c[0], c[1], c[2], b[0], b[1], 2);
                }
                // update every block in the 4x4x4 so illegal states pop or adjust cleanly
                for (int[] c : coords) {
                    int id = this.worldObj.getBlockId(c[0], c[1], c[2]);
                    Block b = Block.blocksList[id];
                    if (b != null) {
                        if (!b.canBlockStay(this.worldObj, c[0], c[1], c[2])) {
                            b.dropBlockAsItem(this.worldObj, c[0], c[1], c[2], this.worldObj.getBlockMetadata(c[0], c[1], c[2]), 0);
                            this.worldObj.setBlockToAir(c[0], c[1], c[2]);
                        } else {
                            this.worldObj.notifyBlockOfNeighborChange(c[0], c[1], c[2], id);
                        }
                    }
                    this.worldObj.markBlockForUpdate(c[0], c[1], c[2]);
                }
                this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "mob.endermen.portal", 1.0F, 1.3F);
                this.setDead();
                return;
            }

            if (color == ItemJellyBall.COLOR_SLIME) {
                // summons a medium-sized eclipsed slime
                EntitySlime slime = new EntitySlime(this.worldObj);
                slime.setPosition(this.posX, this.posY + 0.5D, this.posZ);
                slime.getDataWatcher().updateObject(16, (byte) 2); // medium size
                slime.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 600, 1));
                slime.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 600, 0));
                slime.addPotionEffect(new PotionEffect(Potion.resistance.id, 600, 0));
                this.worldObj.spawnEntityInWorld(slime);
                this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "mob.slime.big", 1.0F, 0.9F);
                this.setDead();
                return;
            }

            if (mop.entityHit instanceof EntityLivingBase target) {
                target.attackEntityFrom(DamageSource.causeThrownDamage(this, this.getThrower()), 1.0F);
                switch (color) {
                    case ItemJellyBall.COLOR_RED -> {
                        target.attackEntityFrom(DamageSource.magic, 4.0F);
                        target.addPotionEffect(new PotionEffect(Potion.harm.id, 1, 0));
                    }
                    case ItemJellyBall.COLOR_GREEN -> {
                        target.addPotionEffect(new PotionEffect(Potion.poison.id, 140, 1));
                    }
                    case ItemJellyBall.COLOR_BLUE -> {
                        target.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 140, 2));
                    }
                    case ItemJellyBall.COLOR_YELLOW -> {
                        target.addPotionEffect(new PotionEffect(Potion.weakness.id, 140, 1));
                        target.addPotionEffect(new PotionEffect(Potion.blindness.id, 80, 0));
                    }
                    case ItemJellyBall.COLOR_PURPLE -> {
                        target.addPotionEffect(new PotionEffect(Potion.wither.id, 120, 0));
                        target.motionY = Math.max(target.motionY, 0.45D);
                    }
                    case ItemJellyBall.COLOR_ORANGE -> {
                        target.setFire(6);
                    }
                }
                this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "mob.slime.small", 0.9F, 1.2F);
            }
            this.setDead();
        } else {
            for (int i = 0; i < 8; i++) {
                this.worldObj.spawnParticle(color == ItemJellyBall.COLOR_EXPLOSIVE ? "hugeexplosion" : "slime",
                        this.posX, this.posY, this.posZ,
                        (this.rand.nextDouble() - 0.5D) * 0.2D,
                        this.rand.nextDouble() * 0.2D,
                        (this.rand.nextDouble() - 0.5D) * 0.2D);
            }
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        nbt.setByte("JellyColor", (byte) this.getColorMeta());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        this.setColorMeta(nbt.getByte("JellyColor"));
    }

    @Override
    public Packet getSpawnPacketForThisEntity() {
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        DataOutputStream dataStream = new DataOutputStream(byteStream);
        try {
            dataStream.writeInt(NMFields.PACKET_JELLY_BALL);
            dataStream.writeInt(this.entityId);
            dataStream.writeDouble(this.posX);
            dataStream.writeDouble(this.posY);
            dataStream.writeDouble(this.posZ);
            dataStream.writeDouble(this.motionX);
            dataStream.writeDouble(this.motionY);
            dataStream.writeDouble(this.motionZ);
            dataStream.writeByte(this.getColorMeta());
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
