package com.itlesports.nightmaremode.block.blocks;

import api.item.items.PickaxeItem;
import btw.block.BTWBlocks;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import com.itlesports.nightmaremode.util.NMFields;
import net.minecraft.src.*;

import java.util.Random;

public final class BlockExpeditionOre extends BlockOre {
    private final Item drop;
    @Environment(EnvType.CLIENT) private Icon middle;
    @Environment(EnvType.CLIENT) private Icon deep;

    public BlockExpeditionOre(int id, String name, Item drop) {
        super(id);
        this.drop = drop;
        this.setHardness(4.0F);
        this.setResistance(5.0F);
        this.setPicksEffectiveOn();
        this.setStepSound(BTWBlocks.oreStepSound);
        this.setCreativeTab(CreativeTabs.tabBlock);
        this.setUnlocalizedName(name);
        this.setTextureName("nightmare:" + name);
    }

    @Override public boolean hasStrata() { return true; }
    @Override public int getMetadataConversionForStrataLevel(int level, int metadata) { return level; }
    @Override protected boolean canSilkHarvest(int metadata) { return false; }

    @Override
    @Environment(EnvType.CLIENT)
    public void registerIcons(IconRegister register) {
        super.registerIcons(register);
        this.middle = register.registerIcon(this.getTextureName() + "_strata_2");
        this.deep = register.registerIcon(this.getTextureName() + "_strata_3");
    }

    @Override
    @Environment(EnvType.CLIENT)
    public Icon getIcon(int side, int metadata) {
        return metadata == 1 ? this.middle : metadata == 2 ? this.deep : this.blockIcon;
    }

    @Override public String getModId() { return NMFields.modID; }

    @Override
    public int getHarvestToolLevel(IBlockAccess world, int x, int y, int z) {
        return EnumToolMaterial.EMERALD.getHarvestLevel();
    }

    @Override
    public int getEfficientToolLevel(IBlockAccess world, int x, int y, int z) {
        return this.getHarvestToolLevel(world, x, y, z);
    }

    @Override
    public float getPlayerRelativeBlockHardness(EntityPlayer player, World world, int x, int y, int z) {
        return canMine(player.getCurrentEquippedItem())
                ? super.getPlayerRelativeBlockHardness(player, world, x, y, z) : 0.0F;
    }

    @Override
    public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int metadata) {
        if (canMine(player.getCurrentEquippedItem())) super.harvestBlock(world, player, x, y, z, metadata);
    }

    private static boolean canMine(ItemStack held) {
        if (held == null) return false;
        int level = EnumToolMaterial.EMERALD.getHarvestLevel();
        Item item = held.getItem();
        return item instanceof PickaxeItem pickaxe && pickaxe.toolMaterial.getHarvestLevel() >= level
                || item instanceof ItemPickaxe vanillaPickaxe && vanillaPickaxe.getToolMaterial().getHarvestLevel() >= level;
    }

    @Override
    public int idDropped(int metadata, Random random, int fortune) {
        return this.drop.itemID;
    }

    @Override
    public boolean canDropFromExplosion(Explosion explosion) {
        return false;
    }

    @Override
    public void dropItemsOnDestroyedByMiningCharge(World world, int x, int y, int z, int metadata) {
        // expedition ore requires a pickaxe even when the surrounding stone is blasted.
    }

    @Override
    public ItemStack getStackRetrievedByBlockDispenser(World world, int x, int y, int z) {
        return null;
    }
}
