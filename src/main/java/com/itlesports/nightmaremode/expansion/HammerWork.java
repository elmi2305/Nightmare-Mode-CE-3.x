package com.itlesports.nightmaremode.expansion;

import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.item.items.ItemHammer;
import net.minecraft.src.Item;
import net.minecraft.src.ItemStack;

// heavy alloy hammers deliver multiple anvil hits per manual swing.
public final class HammerWork {
    private HammerWork() {}

    public static int strength(ItemStack stack) {
        if (stack == null || !(stack.getItem() instanceof ItemHammer)) return 0;
        Item item = stack.getItem();
        if (item == NMItems.platinumHammer || item == NMItems.deadzoneHammer || item == NMItems.phaseSteelHammer) return 3;
        if (item == NMItems.cobaltHammer || item == NMItems.coresteelHammer || item == NMItems.tempersteelHammer
                || item == NMItems.tungstenHammer || item == NMItems.steelHammer) return 2;
        return 1;
    }

    public static int swings(int baseHits, ItemStack hammer) {
        int power = Math.max(1, strength(hammer));
        return Math.max(1, (baseHits + power - 1) / power);
    }
}
