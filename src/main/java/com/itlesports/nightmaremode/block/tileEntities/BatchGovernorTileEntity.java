package com.itlesports.nightmaremode.block.tileEntities;

import btw.block.blocks.MillstoneBlock;
import btw.block.blocks.SawBlock;
import com.itlesports.nightmaremode.block.NMBlocks;
import com.itlesports.nightmaremode.block.blocks.BlockBloodSaw;
import com.itlesports.nightmaremode.util.BatchDrive;
import net.minecraft.src.*;

public final class BatchGovernorTileEntity extends TileEntity {
    private static final int[] GOALS = {1, 4, 16, 64};
    private int setting = 1;
    private int count;
    private boolean first = true;

    public int count() {
        return this.count;
    }

    public int goal() {
        return GOALS[this.setting];
    }

    private boolean here() {
        return this.worldObj != null && !this.worldObj.isRemote
                && this.worldObj.getBlockId(this.xCoord, this.yCoord, this.zCoord) == NMBlocks.batchGovernor.blockID;
    }

    private void sync() {
        int old = this.worldObj.getBlockMetadata(this.xCoord, this.yCoord, this.zCoord);
        int value = (old & 3) | (this.count >= this.goal() ? 8 : 0);
        if (old != value) {
            this.worldObj.setBlockMetadataWithNotify(this.xCoord, this.yCoord, this.zCoord, value, ((old ^ value) & 8) == 0 ? 2 : 3);
        }
        this.first = false;
    }

    public boolean credit() {
        if (!this.here() || this.count >= this.goal()) return false;
        this.count++;
        this.sync();
        this.onInventoryChanged();
        return true;
    }

    public boolean reset(boolean cycle) {
        if (!this.here()) return false;
        if (cycle) this.setting = (this.setting + 1) % GOALS.length;
        this.count = 0;
        this.sync();
        this.onInventoryChanged();
        return true;
    }

    public boolean turn() {
        if (!this.here()) return false;
        int meta = this.worldObj.getBlockMetadata(this.xCoord, this.yCoord, this.zCoord);
        this.count = 0;
        this.worldObj.setBlockMetadataWithNotify(this.xCoord, this.yCoord, this.zCoord, (meta + 1) & 3, (meta & 8) == 0 ? 2 : 3);
        this.onInventoryChanged();
        return true;
    }

    public String link() {
        int d = this.worldObj.getBlockMetadata(this.xCoord, this.yCoord, this.zCoord) & 3;
        int tx = this.xCoord + BatchDrive.dx(d);
        int tz = this.zCoord + BatchDrive.dz(d);
        if (!this.worldObj.blockExists(tx, this.yCoord, tz)) return "unloaded";
        Block block = Block.blocksList[this.worldObj.getBlockId(tx, this.yCoord, tz)];
        boolean isSaw = block instanceof SawBlock || block instanceof BlockBloodSaw;
        boolean isMill = block instanceof MillstoneBlock;
        if (!isSaw && !isMill) return "none";
        if (BatchDrive.claim(this.worldObj, tx, this.yCoord, tz) != d) return "conflict";
        return isSaw ? "saw" : "mill";
    }

    @Override
    public void updateEntity() {
        if (this.first && this.here()) this.sync();
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setInteger("BatchGovernorV", 1);
        nbt.setInteger("Quota", this.setting);
        nbt.setInteger("Jobs", this.count);
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        this.first = true;
        this.setting = 1;
        this.count = 0;
        if (!(nbt.getTag("BatchGovernorV") instanceof NBTTagInt) || nbt.getInteger("BatchGovernorV") != 1) return;
        if (!(nbt.getTag("Quota") instanceof NBTTagInt) || !(nbt.getTag("Jobs") instanceof NBTTagInt)) return;
        int q = nbt.getInteger("Quota");
        int k = nbt.getInteger("Jobs");
        if (q < 0 || q >= GOALS.length || k < 0 || k > GOALS[q]) return;
        this.setting = q;
        this.count = k;
    }
}
