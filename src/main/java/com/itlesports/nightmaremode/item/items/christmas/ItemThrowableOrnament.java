package com.itlesports.nightmaremode.item.items.christmas;

import com.itlesports.nightmaremode.entity.EntityChristmasOrnament;
import net.minecraft.src.*;

public class ItemThrowableOrnament extends Item {
    private final int ornamentType;

    public ItemThrowableOrnament(int itemId, int ornamentType, String unlocalizedName, String textureName) {
        super(itemId);
        this.ornamentType = ornamentType;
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
            world.spawnEntityInWorld(new EntityChristmasOrnament(world, player, this.ornamentType));
        }
        return stack;
    }
}
