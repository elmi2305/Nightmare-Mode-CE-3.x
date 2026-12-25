package com.itlesports.nightmaremode.item.items.christmas;

import api.item.items.PickaxeItem;
import com.itlesports.nightmaremode.item.NMItems;
import net.minecraft.src.*;

public class ItemTreasureHunter extends PickaxeItem {
    public ItemTreasureHunter(int itemId) {
        super(itemId, EnumToolMaterial.IRON);
        this.setMaxDamage(72);
        this.efficiencyOnProperMaterial = 8.5F;
        this.setCreativeTab(CreativeTabs.tabTools);
        this.setUnlocalizedName("nmTreasureHunter");
        this.setTextureName("nightmare:nmTreasureHunter");
    }

    @Override
    public boolean onBlockDestroyed(ItemStack stack, World world, int blockId, int x, int y, int z, EntityLivingBase miner) {
        if (!world.isRemote && blockId != 0) {
            Block b = Block.blocksList[blockId];
            if (b != null && b.blockMaterial == Material.rock) {
                int roll = world.rand.nextInt(100);
                ItemStack bonus = null;
                if (roll < 3) {
                    bonus = new ItemStack(world.rand.nextBoolean() ? NMItems.diamondNugget : NMItems.emeraldNugget, 1);
                } else if (roll < 28) {
                    bonus = new ItemStack(Item.goldNugget, 1 + world.rand.nextInt(2));
                }
                if (bonus != null) {
                    EntityItem ei = new EntityItem(world, x + 0.5D, y + 0.5D, z + 0.5D, bonus);
                    ei.motionY = 0.2D;
                    world.spawnEntityInWorld(ei);
                }
            }
        }
        return super.onBlockDestroyed(stack, world, blockId, x, y, z, miner);
    }
}
