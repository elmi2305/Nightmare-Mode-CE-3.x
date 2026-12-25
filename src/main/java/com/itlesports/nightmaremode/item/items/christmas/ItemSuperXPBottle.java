package com.itlesports.nightmaremode.item.items.christmas;

import com.itlesports.nightmaremode.entity.EntitySuperXPBottle;
import net.minecraft.src.*;

public class ItemSuperXPBottle extends Item {
    public ItemSuperXPBottle(int itemId) {
        super(itemId);
        this.maxStackSize = 16;
        this.setCreativeTab(CreativeTabs.tabMisc);
        this.setUnlocalizedName("nmSuperXPBottle");
        this.setTextureName("nightmare:nmSuperXPBottle");
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!player.capabilities.isCreativeMode) {
            --stack.stackSize;
        }
        world.playSoundAtEntity(player, "random.bow", 0.5F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));
        if (!world.isRemote) {
            world.spawnEntityInWorld(new EntitySuperXPBottle(world, player));
        }
        return stack;
    }
}
