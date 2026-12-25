package com.itlesports.nightmaremode.block.tileEntities;

import com.itlesports.nightmaremode.block.NMBlocks;
import com.itlesports.nightmaremode.util.ChristmasPresentRarity;
import net.minecraft.src.NBTTagCompound;
import net.minecraft.src.TileEntity;

public class TileEntityChristmasPresent extends TileEntity {
    private long expiresAt;

    public void setExpiry(long expiresAt) {
        this.expiresAt = expiresAt;
        this.worldObj.markTileEntityChunkModified(this.xCoord, this.yCoord, this.zCoord, this);
    }

    public boolean hasExpired() {
        return this.expiresAt > 0 && this.worldObj.getTotalWorldTime() >= this.expiresAt;
    }

    @Override
    public void updateEntity() {
        if (this.worldObj.isRemote) return;
        if (this.expiresAt == 0) {
            // placed presents and saves from before expiry was added get a full lifetime
            ChristmasPresentRarity rarity = ChristmasPresentRarity.fromId(this.getBlockMetadata());
            this.setExpiry(this.worldObj.getTotalWorldTime() + rarity.getLifetimeTicks());
        }
        if (this.hasExpired() && this.worldObj.getBlockId(this.xCoord, this.yCoord, this.zCoord) == NMBlocks.christmasPresent.blockID
                && this.worldObj.getBlockTileEntity(this.xCoord, this.yCoord, this.zCoord) == this) {
            this.worldObj.setBlockToAir(this.xCoord, this.yCoord, this.zCoord);
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.expiresAt = tag.getLong("ExpiresAt");
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setLong("ExpiresAt", this.expiresAt);
    }
}
