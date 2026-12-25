package com.itlesports.nightmaremode.item.items.christmas;

import com.itlesports.nightmaremode.entity.EntitySuperHorse;
import net.minecraft.src.*;

public class ItemSuperHorseWhistle extends Item {
    public ItemSuperHorseWhistle(int itemId) {
        super(itemId);
        this.maxStackSize = 1;
        this.setCreativeTab(CreativeTabs.tabTransport);
        this.setUnlocalizedName("nmSuperHorseWhistle");
        this.setTextureName("nightmare:nmSuperHorseWhistle");
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!player.capabilities.isCreativeMode) {
            --stack.stackSize;
        }
        world.playSoundAtEntity(player, "mob.horse.idle", 1.0F, 1.15F);
        if (!world.isRemote) {
            Vec3 look = player.getLookVec();
            double sx = player.posX + look.xCoord * 2.5D;
            double sy = player.posY + 0.5D;
            double sz = player.posZ + look.zCoord * 2.5D;
            EntitySuperHorse horse = new EntitySuperHorse(world);
            horse.setLocationAndAngles(sx, sy, sz, player.rotationYaw, 0.0F);
            horse.setHorseTamed(true);
            horse.setHorseSaddled(true);
            horse.hungerCountdown = 24000;
            horse.setHungerLevel(0);
            world.spawnEntityInWorld(horse);
        }
        return stack;
    }
}
