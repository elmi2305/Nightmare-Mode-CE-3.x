package com.itlesports.nightmaremode.item.items.christmas;

import net.minecraft.src.*;

public class ItemSantasSack extends Item {
    public ItemSantasSack(int itemId) {
        super(itemId);
        this.maxStackSize = 1;
        this.setCreativeTab(CreativeTabs.tabMisc);
        this.setUnlocalizedName("nmSantasSack");
        this.setTextureName("nightmare:nmSantasSack");
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote) {
            InventoryEnderChest ender = player.getInventoryEnderChest();
            if (ender != null) {
                player.displayGUIChest(ender);
                world.playSoundAtEntity(player, "random.chestopen", 0.7F, 1.15F);
            }
        }
        return stack;
    }
}
