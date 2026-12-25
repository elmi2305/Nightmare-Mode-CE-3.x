package com.itlesports.nightmaremode.item.items.christmas;

import btw.block.BTWBlocks;
import com.itlesports.nightmaremode.util.NMChristmasUtils;
import net.minecraft.src.*;

public class ItemMiracleFertilizer extends Item {
    public ItemMiracleFertilizer(int itemId) {
        super(itemId);
        this.maxStackSize = 16;
        this.setCreativeTab(CreativeTabs.tabMisc);
        this.setUnlocalizedName("nmMiracleFertilizer");
        this.setTextureName("nightmare:nmMiracleFertilizer");
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
        if (!player.canPlayerEdit(x, y, z, side, stack)) return false;
        if (world.getBlockId(x, y, z) != Block.grass.blockID) return false;
        // never overwrite or delete blocks above
        if (!world.isAirBlock(x, y + 1, z)) return false;

        if (!world.isRemote) {
            boolean canFitHemp = world.isAirBlock(x, y + 2, z);
            int choice = world.rand.nextInt(canFitHemp ? 4 : 3);

            // convert grass to farmland
            world.setBlock(x, y, z, BTWBlocks.farmland.blockID, 0, 3);

            switch (choice) {
                case 0 -> {
                    // fully grown wheat
                    world.setBlock(x, y + 1, z, BTWBlocks.wheatCrop.blockID, 7, 3);
                }
                case 1 -> {
                    // fully grown carrot
                    world.setBlock(x, y + 1, z, BTWBlocks.carrotCrop.blockID, 7, 3);
                }
                case 2 -> {
                    // fully grown potato
                    world.setBlock(x, y + 1, z, Block.potato.blockID, 7, 3);
                }
                case 3 -> {
                    // 2-block-tall fully grown hemp
                    world.setBlock(x, y + 1, z, BTWBlocks.hempCrop.blockID, 7, 3);
                    world.setBlock(x, y + 2, z, BTWBlocks.hempCrop.blockID, 8, 3);
                }
            }

            if (!player.capabilities.isCreativeMode) {
                --stack.stackSize;
            }
            NMChristmasUtils.spawnPresentFireworkBurst(world, x + 0.5D, y + 1.5D, z + 0.5D, 0x36C454, 0xFFD83D);
            world.playSoundEffect(x + 0.5D, y + 1.0D, z + 0.5D, "random.levelup", 0.7F, 1.35F);
        }
        return true;
    }
}
