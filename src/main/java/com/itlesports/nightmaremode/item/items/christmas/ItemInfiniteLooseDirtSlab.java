package com.itlesports.nightmaremode.item.items.christmas;

import btw.block.BTWBlocks;
import net.minecraft.src.*;

public class ItemInfiniteLooseDirtSlab extends Item {
    public ItemInfiniteLooseDirtSlab(int itemId) {
        super(itemId);
        this.maxStackSize = 1;
        this.setCreativeTab(CreativeTabs.tabBlock);
        this.setUnlocalizedName("nmInfiniteLooseDirtSlab");
        this.setTextureName("nightmare:nmInfiniteLooseDirtSlab");
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
        int blockId = world.getBlockId(x, y, z);
        if (blockId == Block.snow.blockID && (world.getBlockMetadata(x, y, z) & 7) < 1) {
            side = 1;
        } else if (blockId != Block.vine.blockID && blockId != Block.tallGrass.blockID && blockId != Block.deadBush.blockID) {
            switch (side) {
                case 0 -> y--;
                case 1 -> y++;
                case 2 -> z--;
                case 3 -> z++;
                case 4 -> x--;
                case 5 -> x++;
            }
        }

        if (!player.canPlayerEdit(x, y, z, side, stack)) {
            return false;
        }

        Block slab = BTWBlocks.looseDirtSlab;
        if (world.canPlaceEntityOnSide(slab.blockID, x, y, z, false, side, player, stack)) {
            if (!world.isRemote) {
                int meta = slab.onBlockPlaced(world, x, y, z, side, hitX, hitY, hitZ, 0);
                if (world.setBlock(x, y, z, slab.blockID, meta, 3)) {
                    slab.onBlockPlacedBy(world, x, y, z, player, stack);
                    slab.onPostBlockPlaced(world, x, y, z, meta);
                    world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, slab.stepSound.getPlaceSound(),
                            (slab.stepSound.getVolume() + 1.0F) / 2.0F, slab.stepSound.getPitch() * 0.8F);
                }
            }
            return true;
        }
        return false;
    }
}
