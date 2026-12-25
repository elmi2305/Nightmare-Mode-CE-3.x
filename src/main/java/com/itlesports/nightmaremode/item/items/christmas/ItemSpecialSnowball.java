package com.itlesports.nightmaremode.item.items.christmas;

import com.itlesports.nightmaremode.entity.EntitySpecialSnowball;
import net.minecraft.src.*;

public class ItemSpecialSnowball extends Item {
    private final int snowballType;

    public ItemSpecialSnowball(int itemId, int snowballType, String unlocalizedName, String textureName) {
        super(itemId);
        this.snowballType = snowballType;
        this.maxStackSize = 16;
        this.setCreativeTab(CreativeTabs.tabCombat);
        this.setUnlocalizedName(unlocalizedName);
        this.setTextureName(textureName);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!player.capabilities.isCreativeMode) {
            --stack.stackSize;
        }
        world.playSoundAtEntity(player, "random.bow", 0.5F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));
        if (!world.isRemote) {
            world.spawnEntityInWorld(new EntitySpecialSnowball(world, player, this.snowballType));
        }
        return stack;
    }
}
