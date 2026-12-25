package com.itlesports.nightmaremode.item.items.christmas;

import net.minecraft.src.*;

import java.util.List;

public class ItemMagneticCandyCane extends Item {
    public ItemMagneticCandyCane(int itemId) {
        super(itemId);
        this.maxStackSize = 1;
        this.setCreativeTab(CreativeTabs.tabTools);
        this.setUnlocalizedName("nmMagneticCandyCane");
        this.setTextureName("nightmare:nmMagneticCandyCane");
    }

    @Override
    public void onUpdate(ItemStack stack, World world, EntityPlayer player, int slot, boolean isSelected) {
        if (world.isRemote || player == null) return;
        if (slot >= 9) return; // works while in hotbar
        if (player.ticksExisted % 3 != 0) return;

        AxisAlignedBB box = player.boundingBox.expand(12.0D, 8.0D, 12.0D);
        List<Entity> list = world.getEntitiesWithinAABB(Entity.class, box);
        for (Entity e : list) {
            if (!(e instanceof EntityItem) && !(e instanceof EntityXPOrb)) continue;
            double dx = player.posX - e.posX;
            double dy = (player.posY + 0.6D) - e.posY;
            double dz = player.posZ - e.posZ;
            double dist = Math.max(0.25D, Math.sqrt(dx * dx + dy * dy + dz * dz));
            e.motionX += (dx / dist) * 0.18D;
            e.motionY += (dy / dist) * 0.14D;
            e.motionZ += (dz / dist) * 0.18D;
            e.velocityChanged = true;
        }
    }
}
