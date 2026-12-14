package com.itlesports.nightmaremode.item.items;

import com.itlesports.nightmaremode.entity.EntityKitStand;
import net.minecraft.src.*;

public final class ItemKitStand extends Item {
    public ItemKitStand(int id) {
        super(id);
        setMaxStackSize(16);
        setCreativeTab(CreativeTabs.tabDecorations);
        setUnlocalizedName("ifhyArmorStand");
        setTextureName("nightmare:ifhyArmorStand");
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
                             int side, float hitX, float hitY, float hitZ) {
        if (side != 1 || !world.doesBlockHaveSolidTopSurface(x, y, z)) return false;
        y++;
        for (int h = y; h <= y + 1; h++) {
            if (h >= world.getHeight() || !world.isAirBlock(x, h, z)
                    || !player.canPlayerEdit(x, h, z, side, stack)) return false;
        }
        AxisAlignedBB space = AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 2, z + 1);
        if (!world.getEntitiesWithinAABBExcludingEntity(null, space).isEmpty()) return false;
        if (!world.isRemote) {
            EntityKitStand stand = new EntityKitStand(world);
            float yaw = Math.round((player.rotationYaw + 180.0F) / 45.0F) * 45.0F;
            stand.setLocationAndAngles(x + 0.5D, y, z + 0.5D, yaw, 0);
            stand.rotationYawHead = stand.renderYawOffset = yaw;
            if (!world.spawnEntityInWorld(stand)) return false;
            world.playSoundAtEntity(stand, "dig.wood", 0.8F, 1.0F);
            if (!player.capabilities.isCreativeMode) stack.stackSize--;
        }
        return true;
    }
}
