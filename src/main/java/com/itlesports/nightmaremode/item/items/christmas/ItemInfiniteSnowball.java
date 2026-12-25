package com.itlesports.nightmaremode.item.items.christmas;

import net.minecraft.src.*;

public class ItemInfiniteSnowball extends Item {
    private static final long COOLDOWN_TICKS = 16L;

    public ItemInfiniteSnowball(int itemId) {
        super(itemId);
        this.maxStackSize = 1;
        this.setCreativeTab(CreativeTabs.tabCombat);
        this.setUnlocalizedName("nmInfiniteSnowball");
        this.setTextureName("nightmare:nmInfiniteSnowball");
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        long now = world.getTotalWorldTime();
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        long lastUse = tag.getLong("LastUse");
        if (!player.capabilities.isCreativeMode && now - lastUse < COOLDOWN_TICKS && now >= lastUse) {
            return stack;
        }
        tag.setLong("LastUse", now);

        world.playSoundAtEntity(player, "random.bow", 0.5F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));
        if (!world.isRemote) {
            world.spawnEntityInWorld(new EntitySnowball(world, player));
        }
        return stack;
    }
}
