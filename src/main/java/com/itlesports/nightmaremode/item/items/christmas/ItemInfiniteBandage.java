package com.itlesports.nightmaremode.item.items.christmas;

import com.itlesports.nightmaremode.item.items.ItemBandage;
import net.minecraft.src.*;

public class ItemInfiniteBandage extends ItemBandage {
    private static final long COOLDOWN_TICKS = 200L;

    public ItemInfiniteBandage(int itemId) {
        super(itemId, 0, 0.0F, false);
        this.maxStackSize = 1;
        this.setUnlocalizedName("nmInfiniteBandage");
        this.setTextureName("nightmare:nmInfiniteBandage");
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        long now = world.getTotalWorldTime();
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        long readyAt = tag.getLong("ReadyAt");
        if (readyAt - now > COOLDOWN_TICKS) {
            readyAt = 0L;
        }
        if (now >= readyAt) {
            player.setItemInUse(stack, this.getMaxItemUseDuration(stack));
        } else {
            player.onCantConsume();
        }
        return stack;
    }

    @Override
    public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote) {
            player.heal(1.5F);
            player.addPotionEffect(new PotionEffect(Potion.regeneration.id, 50, 1));
            NBTTagCompound tag = stack.getTagCompound();
            if (tag == null) {
                tag = new NBTTagCompound();
                stack.setTagCompound(tag);
            }
            tag.setLong("ReadyAt", world.getTotalWorldTime() + COOLDOWN_TICKS);
        }
        return stack;
    }
}
