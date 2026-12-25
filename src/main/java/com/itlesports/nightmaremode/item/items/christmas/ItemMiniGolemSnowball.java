package com.itlesports.nightmaremode.item.items.christmas;

import com.itlesports.nightmaremode.entity.EntityMiniGolem;
import net.minecraft.src.*;

public class ItemMiniGolemSnowball extends Item {
    public ItemMiniGolemSnowball(int itemId) {
        super(itemId);
        this.maxStackSize = 4;
        this.setCreativeTab(CreativeTabs.tabCombat);
        this.setUnlocalizedName("nmMiniGolemSnowball");
        this.setTextureName("nightmare:nmMiniGolemSnowball");
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!player.capabilities.isCreativeMode) {
            --stack.stackSize;
        }
        world.playSoundAtEntity(player, "random.orb", 0.9F, 0.95F);
        if (!world.isRemote) {
            Vec3 look = player.getLookVec();
            EntityMiniGolem golem = new EntityMiniGolem(world);
            golem.setLocationAndAngles(player.posX + look.xCoord * 2.2D, player.posY + 0.5D, player.posZ + look.zCoord * 2.2D, player.rotationYaw, 0.0F);
            world.spawnEntityInWorld(golem);
        }
        return stack;
    }
}
