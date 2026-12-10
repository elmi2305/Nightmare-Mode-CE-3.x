package com.itlesports.nightmaremode.item.items;

import com.itlesports.nightmaremode.agriculture.JourneyFlower;
import com.itlesports.nightmaremode.item.items.template.NMItem;
import com.itlesports.nightmaremode.util.JourneyThirst;
import net.minecraft.src.*;

public final class ItemJourneyFlower extends NMItem {
    private final JourneyFlower flower;
    private final boolean seed;

    public ItemJourneyFlower(int id, JourneyFlower flower, boolean seed) {
        super(id);
        this.flower = flower;
        this.seed = seed;
        String name = "ifhy" + flower.name + (seed ? "Seeds" : "");
        this.setUnlocalizedName(name);
        this.setTextureName("nightmare:" + name);
        this.setCreativeTab(CreativeTabs.tabMaterials);
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
                             int side, float hitX, float hitY, float hitZ) {
        if (side != 1 || !this.flower.block.canPlant(world, x, y + 1, z)
                || !player.canPlayerEdit(x, y + 1, z, side, stack)) return false;
        if (!world.isRemote && world.setBlock(x, y + 1, z, this.flower.block.blockID, 0, 3)
                && !player.capabilities.isCreativeMode) --stack.stackSize;
        return true;
    }

    @Override public int getMaxItemUseDuration(ItemStack stack) { return 24; }
    @Override public EnumAction getItemUseAction(ItemStack stack) { return EnumAction.eat; }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!this.seed && this.flower.hydration > 0 && (JourneyThirst.level(player) < 100 || player.canEat(false))) {
            player.setItemInUse(stack, this.getMaxItemUseDuration(stack));
        }
        return stack;
    }

    @Override
    public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote && !this.seed && this.flower.hydration > 0) {
            JourneyThirst.restore(player, this.flower.hydration);
            player.getFoodStats().addStats(1, 0.0F);
            if (!player.capabilities.isCreativeMode) --stack.stackSize;
        }
        return stack;
    }
}
