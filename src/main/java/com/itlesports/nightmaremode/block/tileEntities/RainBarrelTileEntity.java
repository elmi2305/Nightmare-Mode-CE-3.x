package com.itlesports.nightmaremode.block.tileEntities;

import com.itlesports.nightmaremode.block.blocks.BlockRainBarrel;
import net.minecraft.src.Block;
import net.minecraft.src.NBTTagCompound;
import net.minecraft.src.TileEntity;

public final class RainBarrelTileEntity extends TileEntity {
    private int water;
    private int rainTicks;
    private boolean surfaceInitialized;

    @Override public void updateEntity() {
        if (this.worldObj == null || this.worldObj.isRemote) return;
        Block block = Block.blocksList[this.worldObj.getBlockId(this.xCoord, this.yCoord, this.zCoord)];
        if (!(block instanceof BlockRainBarrel barrel)) return;
        if (!this.surfaceInitialized) this.updateSurface(barrel);
        if (this.water >= barrel.capacity() || !this.worldObj.isRainingAtPos(this.xCoord, this.yCoord + 1, this.zCoord)) return;
        if (++this.rainTicks >= barrel.ticksPerUnit()) {
            this.rainTicks = 0;
            ++this.water;
            this.onInventoryChanged();
            this.updateSurface(barrel);
        }
    }

    public int amount() { return this.water; }

    public int take(int count) {
        int shared = Math.min(count, this.water);
        this.water -= shared;
        if (shared > 0) {
            this.onInventoryChanged();
            if (this.worldObj != null && !this.worldObj.isRemote && this.getBlockType() instanceof BlockRainBarrel barrel) {
                this.updateSurface(barrel);
            }
        }
        return shared;
    }

    private void updateSurface(BlockRainBarrel barrel) {
        this.surfaceInitialized = true;
        int level = Math.min(15, (this.water * 15 + barrel.capacity() - 1) / barrel.capacity());
        if (this.worldObj.getBlockMetadata(this.xCoord, this.yCoord, this.zCoord) != level) {
            this.worldObj.setBlockMetadataWithNotify(this.xCoord, this.yCoord, this.zCoord, level, 2);
        }
    }

    @Override public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.water = Math.max(0, Math.min(512, tag.getInteger("WaterUnits")));
        this.rainTicks = Math.max(0, tag.getInteger("RainTicks"));
    }

    @Override public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger("WaterUnits", this.water);
        tag.setInteger("RainTicks", this.rainTicks);
    }
}
