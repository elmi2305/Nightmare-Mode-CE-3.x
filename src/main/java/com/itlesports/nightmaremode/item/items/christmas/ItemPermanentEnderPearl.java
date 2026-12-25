package com.itlesports.nightmaremode.item.items.christmas;

import net.minecraft.src.*;

public class ItemPermanentEnderPearl extends Item {
    private static final long COOLDOWN_TICKS = 40L;

    public ItemPermanentEnderPearl(int itemId) {
        super(itemId);
        this.maxStackSize = 1;
        this.setCreativeTab(CreativeTabs.tabMisc);
        this.setUnlocalizedName("nmPermanentEnderPearl");
        this.setTextureName("nightmare:nmPermanentEnderPearl");
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (player.capabilities.isCreativeMode) {
            return stack;
        }
        long now = world.getTotalWorldTime();
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        long lastUse = tag.getLong("LastUse");
        if (now - lastUse < COOLDOWN_TICKS && now >= lastUse) {
            return stack;
        }
        tag.setLong("LastUse", now);

        world.playSoundAtEntity(player, "random.bow", 0.5F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));
        if (!world.isRemote) {
            world.spawnEntityInWorld(new EntityEnderPearl(world, player));
        }
        return stack;
    }
}
