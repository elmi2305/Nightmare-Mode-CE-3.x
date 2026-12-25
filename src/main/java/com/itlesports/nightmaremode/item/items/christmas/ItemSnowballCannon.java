package com.itlesports.nightmaremode.item.items.christmas;

import com.itlesports.nightmaremode.entity.EntityCannonSnowball;
import net.minecraft.src.*;

public class ItemSnowballCannon extends Item {
    public ItemSnowballCannon(int itemId) {
        super(itemId);
        this.maxStackSize = 1;
        this.setMaxDamage(380);
        this.setCreativeTab(CreativeTabs.tabCombat);
        this.setUnlocalizedName("nmSnowballCannon");
        this.setTextureName("nightmare:nmSnowballCannon");
    }

    private static int findHotbarSnowballSlot(EntityPlayer player) {
        for (int i = 0; i < 9; i++) {
            ItemStack s = player.inventory.mainInventory[i];
            if (s != null && s.itemID == Item.snowball.itemID && s.stackSize > 0) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        long now = world.getTotalWorldTime();
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }

        // crouch right-click switches modes with click sound & cooldown
        if (player.isSneaking()) {
            boolean rapid = !tag.getBoolean("RapidMode");
            tag.setBoolean("RapidMode", rapid);
            tag.setLong("CooldownUntil", now + 20L);
            world.playSoundAtEntity(player, "random.click", 0.9F, rapid ? 1.4F : 0.85F);
            return stack;
        }

        long cooldownUntil = tag.getLong("CooldownUntil");
        if (now < cooldownUntil && cooldownUntil - now < 200L) {
            return stack;
        }

        int ammoSlot = player.capabilities.isCreativeMode ? 0 : findHotbarSnowballSlot(player);
        if (ammoSlot < 0) {
            world.playSoundAtEntity(player, "random.click", 0.6F, 0.5F);
            return stack;
        }

        boolean rapidMode = tag.getBoolean("RapidMode");
        if (!player.capabilities.isCreativeMode) {
            player.inventory.decrStackSize(ammoSlot, 1);
            stack.damageItem(1, player);
        }

        if (rapidMode) {
            // rapid-fire small pulling snowballs
            tag.setLong("CooldownUntil", now + 3L);
            world.playSoundAtEntity(player, "random.bow", 0.5F, 1.35F);
            if (!world.isRemote) {
                world.spawnEntityInWorld(new EntitySnowball(world, player));
            }
        } else {
            // heavy cannonball snowball: damage + knockback away!
            tag.setLong("CooldownUntil", now + 18L);
            world.playSoundAtEntity(player, "random.explode", 0.45F, 1.5F);
            if (!world.isRemote) {
                world.spawnEntityInWorld(new EntityCannonSnowball(world, player));
            }
        }
        return stack;
    }
}
