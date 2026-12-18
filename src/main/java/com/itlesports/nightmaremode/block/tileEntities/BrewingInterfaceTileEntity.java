package com.itlesports.nightmaremode.block.tileEntities;

import com.itlesports.nightmaremode.expansion.IndustrialPorts;
import com.itlesports.nightmaremode.util.interfaces.CompoundBrewingAccess;
import net.minecraft.src.Facing;
import net.minecraft.src.TileEntity;

public class BrewingInterfaceTileEntity extends TileEntity {
    public IndustrialPorts getHopperInventory() {
        return this.getCompoundStand() instanceof IndustrialPorts ports ? ports : null;
    }

    public CompoundBrewingAccess getCompoundStand() {
        TileEntity tile = this.getAdjacentTile();
        return tile instanceof CompoundBrewingAccess access ? access : null;
    }

    private TileEntity getAdjacentTile() {
        if (this.worldObj == null) return null;
        int side = this.getBlockMetadata();
        if (side < 2 || side > 5) return null;
        return this.worldObj.getBlockTileEntity(this.xCoord + Facing.offsetsXForSide[side],
                this.yCoord, this.zCoord + Facing.offsetsZForSide[side]);
    }
}
