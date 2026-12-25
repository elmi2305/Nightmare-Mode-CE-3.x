package com.itlesports.nightmaremode.item.itemblock;

import net.minecraft.src.*;

public class ItemBlockComfyBed extends NMItemBlock {
    public ItemBlockComfyBed(int id) {
        super(id);
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
                             int side, float hitX, float hitY, float hitZ) {
        if (side != 1 || y >= 255 || stack.stackSize <= 0) return false;
        int dir = MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
        int[] offset = BlockBed.footBlockToHeadBlockMap[dir];
        int hx = x + offset[0], hz = z + offset[1];
        ++y;
        if (!player.canPlayerEdit(x, y, z, side, stack) || !player.canPlayerEdit(hx, y, hz, side, stack)
                || !world.isAirBlock(x, y, z) || !world.isAirBlock(hx, y, hz)
                || !world.doesBlockHaveSolidTopSurface(x, y - 1, z)
                || !world.doesBlockHaveSolidTopSurface(hx, y - 1, hz)) return false;
        if (world.isRemote) return true;

        // notify neighbors only after the two halves exist
        int id = getBlockID();
        if (!world.setBlock(x, y, z, id, dir, 2)) return false;
        if (!world.setBlock(hx, y, hz, id, dir | 8, 3)) {
            world.setBlockToAir(x, y, z);
            return false;
        }
        world.notifyBlocksOfNeighborChange(x, y, z, id);
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "step.cloth", 1.0F, 0.8F);
        --stack.stackSize;
        return true;
    }
}
