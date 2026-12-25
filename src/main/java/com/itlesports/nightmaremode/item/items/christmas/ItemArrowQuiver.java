package com.itlesports.nightmaremode.item.items.christmas;

import net.minecraft.src.*;

import java.util.function.Supplier;

public class ItemArrowQuiver extends Item {
    private final Supplier<Item> arrowSupplier;

    public ItemArrowQuiver(int itemId, Supplier<Item> arrowSupplier, String unlocalizedName, String textureName) {
        super(itemId);
        this.arrowSupplier = arrowSupplier;
        this.maxStackSize = 1;
        this.setCreativeTab(CreativeTabs.tabCombat);
        this.setUnlocalizedName(unlocalizedName);
        this.setTextureName(textureName);
    }

    public int getArrowItemId() {
        Item arrow = this.arrowSupplier != null ? this.arrowSupplier.get() : null;
        return arrow != null ? arrow.itemID : Item.arrow.itemID;
    }

    public static ItemStack findQuiverArrow(EntityPlayer player) {
        if (player == null || player.inventory == null) return null;
        for (ItemStack stack : player.inventory.mainInventory) {
            if (stack != null && stack.getItem() instanceof ItemArrowQuiver q) {
                return new ItemStack(q.getArrowItemId(), 1, 0);
            }
        }
        return null;
    }

    public static boolean hasQuiverForArrow(EntityPlayer player, int arrowId) {
        if (player == null || player.inventory == null) return false;
        for (ItemStack stack : player.inventory.mainInventory) {
            if (stack != null && stack.getItem() instanceof ItemArrowQuiver q && q.getArrowItemId() == arrowId) {
                return true;
            }
        }
        return false;
    }
}
