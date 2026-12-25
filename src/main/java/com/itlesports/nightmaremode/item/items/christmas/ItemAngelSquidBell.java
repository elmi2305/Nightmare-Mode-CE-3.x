package com.itlesports.nightmaremode.item.items.christmas;

import com.itlesports.nightmaremode.entity.EntityAngelSquid;
import net.minecraft.src.*;

public class ItemAngelSquidBell extends Item {
    public ItemAngelSquidBell(int itemId) {
        super(itemId);
        this.maxStackSize = 1;
        this.setCreativeTab(CreativeTabs.tabTransport);
        this.setUnlocalizedName("nmAngelSquidBell");
        this.setTextureName("nightmare:nmAngelSquidBell");
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!player.capabilities.isCreativeMode) {
            --stack.stackSize;
        }
        world.playSoundAtEntity(player, "random.orb", 1.0F, 1.4F);
        if (!world.isRemote) {
            Vec3 look = player.getLookVec();
            EntityAngelSquid squid = new EntityAngelSquid(world);
            squid.setLocationAndAngles(player.posX + look.xCoord * 2.0D, player.posY + 1.2D, player.posZ + look.zCoord * 2.0D, player.rotationYaw, 0.0F);
            world.spawnEntityInWorld(squid);
        }
        return stack;
    }
}
