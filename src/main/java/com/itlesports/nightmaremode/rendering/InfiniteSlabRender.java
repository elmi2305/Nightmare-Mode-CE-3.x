package com.itlesports.nightmaremode.rendering;

import btw.block.BTWBlocks;
import com.itlesports.nightmaremode.item.items.christmas.ItemInfiniteLooseDirtSlab;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.ItemStack;

@Environment(EnvType.CLIENT)
public final class InfiniteSlabRender {
    // only the renderer sees this stack. the low bits retain the lower slab orientation
    public static final int GOLD_TINT = 0x4000;
    private static ItemStack model;

    private InfiniteSlabRender() {}

    public static ItemStack forDisplay(ItemStack stack) {
        if (stack == null || !(stack.getItem() instanceof ItemInfiniteLooseDirtSlab)) return stack;
        if (model == null) model = new ItemStack(BTWBlocks.looseDirtSlab, 1, GOLD_TINT);
        return model;
    }
}
