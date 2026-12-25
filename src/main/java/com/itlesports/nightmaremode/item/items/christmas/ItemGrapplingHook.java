package com.itlesports.nightmaremode.item.items.christmas;

import com.itlesports.nightmaremode.entity.EntityGrapplingHook;
import net.minecraft.src.*;

import java.util.HashMap;
import java.util.Map;

public class ItemGrapplingHook extends Item {
    private static final Map<Integer, EntityGrapplingHook> ACTIVE_HOOKS = new HashMap<>();

    public ItemGrapplingHook(int itemId) {
        super(itemId);
        this.maxStackSize = 1;
        this.setMaxDamage(120);
        this.setCreativeTab(CreativeTabs.tabTools);
        this.setUnlocalizedName("nmGrapplingHook");
        this.setTextureName("nightmare:nmGrapplingHook");
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote) {
            EntityGrapplingHook existing = ACTIVE_HOOKS.get(player.entityId);
            if (existing != null && !existing.isDead && existing.worldObj == world) {
                existing.setDead();
                ACTIVE_HOOKS.remove(player.entityId);
                world.playSoundAtEntity(player, "random.bow", 0.5F, 1.3F);
                return stack;
            }
            EntityGrapplingHook hook = new EntityGrapplingHook(world, player);
            ACTIVE_HOOKS.put(player.entityId, hook);
            world.spawnEntityInWorld(hook);
            stack.damageItem(1, player);
        }
        world.playSoundAtEntity(player, "random.bow", 0.6F, 0.9F);
        return stack;
    }
}
