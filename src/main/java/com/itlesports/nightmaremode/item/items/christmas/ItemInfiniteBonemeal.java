package com.itlesports.nightmaremode.item.items.christmas;

import net.minecraft.src.*;

public class ItemInfiniteBonemeal extends Item {
    public ItemInfiniteBonemeal(int itemId) {
        super(itemId);
        this.maxStackSize = 1;
        this.setCreativeTab(CreativeTabs.tabMisc);
        this.setUnlocalizedName("nmInfiniteBonemeal");
        this.setTextureName("nightmare:nmInfiniteBonemeal");
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
        if (!player.canPlayerEdit(x, y, z, side, stack)) return false;
        ItemStack dummy = new ItemStack(Item.dyePowder, 64, 15);
        return Item.dyePowder.onItemUse(dummy, player, world, x, y, z, side, hitX, hitY, hitZ);
    }
}
