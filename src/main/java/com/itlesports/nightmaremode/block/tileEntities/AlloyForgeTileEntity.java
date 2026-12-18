package com.itlesports.nightmaremode.block.tileEntities;

import com.itlesports.nightmaremode.block.blocks.AlloyForgeBlock;
import net.minecraft.src.ItemStack;

public final class AlloyForgeTileEntity extends TungstenForgeTileEntity {
    private AlloyForgeBlock.Tier tier() {
        if (this.worldObj != null && this.getBlockType() instanceof AlloyForgeBlock block) return block.tier;
        return AlloyForgeBlock.Tier.DEADZONE;
    }

    @Override
    protected boolean isSelfHeating() {
        return this.tier() == AlloyForgeBlock.Tier.ENDER;
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        if (this.isSelfHeating()) return slot == 0 && this.canInsertItem(slot, stack, 1);
        return super.isItemValidForSlot(slot, stack);
    }

    @Override
    public String getInvName() {
        return "container." + this.tier().key;
    }

    @Override
    protected int getCookTimeForCurrentItem() {
        int ticks = super.getCookTimeForCurrentItem();
        return Math.max(1, Math.round(ticks / this.tier().speedMultiplier));
    }

    @Override
    public int getItemBurnTime(ItemStack stack) {
        int base = super.getItemBurnTime(stack);
        return base <= 0 ? 0 : Math.round(base * this.tier().fuelEfficiency);
    }
}
