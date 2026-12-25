package com.itlesports.nightmaremode.item.items.christmas;

import com.itlesports.nightmaremode.entity.EntityJellyBall;
import net.minecraft.src.*;

public class ItemSingleJellyBall extends Item {
    private final int colorId;

    public ItemSingleJellyBall(int itemId, int colorId, String unlocalizedName, String textureName) {
        super(itemId);
        this.colorId = colorId;
        this.maxStackSize = 1;
        this.setCreativeTab(CreativeTabs.tabMisc);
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
            world.spawnEntityInWorld(new EntityJellyBall(world, player, this.colorId));
        }
        return stack;
    }
}
