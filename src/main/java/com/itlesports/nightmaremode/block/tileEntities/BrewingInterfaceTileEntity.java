package com.itlesports.nightmaremode.block.tileEntities;

import net.minecraft.src.Facing;
import net.minecraft.src.TileEntity;
import net.minecraft.src.TileEntityBrewingStand;

public class BrewingInterfaceTileEntity extends TileEntity {
    public TileEntityBrewingStand getStand() {
        if (this.worldObj == null) return null;
        int side = this.getBlockMetadata();
        if (side < 2 || side > 5) return null;
        TileEntity tile = this.worldObj.getBlockTileEntity(this.xCoord + Facing.offsetsXForSide[side],
                this.yCoord, this.zCoord + Facing.offsetsZForSide[side]);
        return tile instanceof TileEntityBrewingStand stand ? stand : null;
    }
}
