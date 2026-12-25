package com.itlesports.nightmaremode.item.items.christmas;

import api.item.items.PickaxeItem;
import net.minecraft.src.*;

public class ItemFrostbitePickaxe extends PickaxeItem {
    public ItemFrostbitePickaxe(int itemId) {
        super(itemId, EnumToolMaterial.EMERALD);
        this.setMaxDamage(28);
        this.efficiencyOnProperMaterial = 12.0F;
        this.setCreativeTab(CreativeTabs.tabTools);
        this.setUnlocalizedName("nmFrostbitePickaxe");
        this.setTextureName("nightmare:nmFrostbitePickaxe");
    }

    @Override
    public float getStrVsBlock(ItemStack stack, World world, Block block, int x, int y, int z) {
        if (block == Block.ice || block == Block.glass || block == Block.thinGlass || block == Block.blockSnow || block == Block.snow) {
            return 14.0F;
        }
        return super.getStrVsBlock(stack, world, block, x, y, z);
    }

    @Override
    public boolean onBlockDestroyed(ItemStack stack, World world, int blockId, int x, int y, int z, EntityLivingBase miner) {
        if (!world.isRemote && (blockId == Block.ice.blockID || blockId == Block.glass.blockID || blockId == Block.thinGlass.blockID || blockId == Block.blockSnow.blockID)) {
            EntityItem drop = new EntityItem(world, x + 0.5D, y + 0.5D, z + 0.5D, new ItemStack(blockId, 1, 0));
            world.spawnEntityInWorld(drop);
        }
        return super.onBlockDestroyed(stack, world, blockId, x, y, z, miner);
    }
}
