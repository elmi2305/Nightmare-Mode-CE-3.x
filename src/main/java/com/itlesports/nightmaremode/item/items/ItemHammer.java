package com.itlesports.nightmaremode.item.items;

import api.item.items.ToolItem;
import com.itlesports.nightmaremode.crafting.manager.HammerCraftingManager;
import com.itlesports.nightmaremode.crafting.recipe.types.HammerRecipe;
import com.itlesports.nightmaremode.util.NMFields;
import net.minecraft.src.*;

public class ItemHammer extends ToolItem {
    public ItemHammer(int itemID, EnumToolMaterial material) {
        super(itemID, 1, material);
        this.setCreativeTab(CreativeTabs.tabTools);
    }

    public ItemHammer durable(int durability) {
        this.setMaxDamage(durability);
        return this;
    }

    @Override
    public float getStrVsBlock(ItemStack stack, World world, Block block, int i, int j, int k) {
        return this.canUseHammerRecipe(stack, world, block, i, j, k) ? this.efficiencyOnProperMaterial : 0.0F;
    }

    @Override
    public boolean canHarvestBlock(ItemStack stack, World world, Block block, int i, int j, int k) {
        return this.canUseHammerRecipe(stack, world, block, i, j, k);
    }

    @Override
    public boolean isEfficientVsBlock(ItemStack stack, World world, Block block, int i, int j, int k) {
        return this.canUseHammerRecipe(stack, world, block, i, j, k);
    }

    @Override
    public boolean isToolTypeEfficientVsBlockType(Block block) {
        return false;
    }

    @Override
    public boolean canToolStickInBlock(ItemStack stack, Block block, World world, int x, int y, int z) {
        return this.toolMaterial == EnumToolMaterial.WOOD
                ? block.areAxesEffectiveOn() || block.blockMaterial == Material.rock
                : block.blockMaterial == Material.rock;
    }

    @Override
    public String getModId() {
        return NMFields.modID;
    }

    private boolean canUseHammerRecipe(ItemStack stack, World world, Block block, int i, int j, int k) {
        if (world == null || block == null) {
            return false;
        }

        HammerRecipe recipe = HammerCraftingManager.instance.getRecipe(block, world.getBlockMetadata(i, j, k));
        return recipe != null
                && recipe.hammerMeetsEnchantmentRequirements(stack)
                && (recipe.canBeMinedByAnyHammer() || this.toolMaterial.getHarvestLevel() >= block.getHarvestToolLevel(world, i, j, k));
    }
}
