package com.itlesports.nightmaremode.item.items;

import api.util.MiscUtils;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.util.JourneyThirst;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;

import java.util.List;

public final class ItemDrinkingCup extends ItemWoodCup {
    @Environment(EnvType.CLIENT) private Icon filledIcon;

    public ItemDrinkingCup(int id, int blockId) {
        super(id, blockId);
        this.setHasSubtypes(true);
    }

    public static ItemStack exchangeOne(EntityPlayer player, ItemStack held, ItemStack result) {
        if (held.stackSize == 1) return result;
        held.stackSize--;
        if (!player.worldObj.isRemote && !player.inventory.addItemStackToInventory(result)) {
            player.dropPlayerItemWithRandomChoice(result, false);
        }
        return held;
    }

    @Override public int getMaxItemUseDuration(ItemStack stack) { return 24; }
    @Override public EnumAction getItemUseAction(ItemStack stack) { return EnumAction.drink; }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (stack.getItemDamage() == 1) {
            if (JourneyThirst.level(player) < 100) player.setItemInUse(stack, getMaxItemUseDuration(stack));
            return stack;
        }
        MovingObjectPosition hit = MiscUtils.getMovingObjectPositionFromPlayerHitWaterAndLava(world, player, true);
        if (hit != null && hit.typeOfHit == EnumMovingObjectType.TILE
                && world.getBlockMaterial(hit.blockX, hit.blockY, hit.blockZ) == Material.water
                && world.getBlockMetadata(hit.blockX, hit.blockY, hit.blockZ) == 0
                && MiscUtils.doesWaterHaveValidSource(world, hit.blockX, hit.blockY, hit.blockZ, 128)) {
            return exchangeOne(player, stack, NMItems.dirtyWoodCup.filled());
        }
        return stack;
    }

    @Override
    public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
        if (stack.getItemDamage() != 1) return stack;
        if (!world.isRemote) JourneyThirst.restore(player, 25);
        return player.capabilities.isCreativeMode ? stack : exchangeOne(player, stack, new ItemStack(this));
    }

    private boolean isScoopingWater(World world, EntityPlayer player, ItemStack stack) {
        if (stack.getItemDamage() != 0 || player == null) return false;
        MovingObjectPosition hit = MiscUtils.getMovingObjectPositionFromPlayerHitWaterAndLava(world, player, true);
        return hit != null && hit.typeOfHit == EnumMovingObjectType.TILE
                && world.getBlockMaterial(hit.blockX, hit.blockY, hit.blockZ) == Material.water;
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
                             int side, float hitX, float hitY, float hitZ) {
        return !this.isScoopingWater(world, player, stack)
                && super.onItemUse(stack, player, world, x, y, z, side, hitX, hitY, hitZ);
    }

    @Override
    public boolean canPlaceItemBlockOnSide(World world, int x, int y, int z, int side,
                                           EntityPlayer player, ItemStack stack) {
        return !this.isScoopingWater(world, player, stack)
                && super.canPlaceItemBlockOnSide(world, x, y, z, side, player, stack);
    }

    @Override public String getUnlocalizedName(ItemStack stack) {
        return super.getUnlocalizedName(stack) + (stack.getItemDamage() == 1 ? ".filled" : "");
    }

    @Override @Environment(EnvType.CLIENT)
    public void getSubItems(int id, CreativeTabs tab, List stacks) {
        stacks.add(new ItemStack(this));
        stacks.add(new ItemStack(this, 1, 1));
    }

    @Override @Environment(EnvType.CLIENT)
    public void registerIcons(IconRegister register) {
        super.registerIcons(register);
        filledIcon = register.registerIcon(getIconString() + "_filled");
    }

    @Override @Environment(EnvType.CLIENT)
    public Icon getIconFromDamage(int damage) {
        return damage == 1 ? filledIcon : itemIcon;
    }
}
