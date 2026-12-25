package com.itlesports.nightmaremode.block.blocks;

import net.minecraft.src.*;

import java.util.Random;

public class BlockPricklyBush extends BlockFlower {
    public BlockPricklyBush(int blockId) {
        super(blockId, Material.plants);
        this.setHardness(0.2F);
        this.setStepSound(Block.soundGrassFootstep);
        this.setBlockBounds(0.1F, 0.0F, 0.1F, 0.9F, 0.8F, 0.9F);
        this.setUnlocalizedName("nmPricklyBush");
        this.setTextureName("nightmare:nmPricklyBush");
        this.setCreativeTab(CreativeTabs.tabDecorations);
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        int below = world.getBlockId(x, y - 1, z);
        return below != 0 && Block.blocksList[below] != null && Block.blocksList[below].isOpaqueCube();
    }

    @Override
    public boolean canBlockStay(World world, int x, int y, int z) {
        return this.canPlaceBlockAt(world, x, y, z);
    }

    @Override
    public int idDropped(int meta, Random rand, int fortune) {
        return this.blockID;
    }

    @Override
    public int quantityDropped(Random rand) {
        return 1;
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (!world.isRemote && entity instanceof EntityLivingBase living) {
            if (!(living instanceof EntityPlayer)) {
                EntityPlayer closest = world.getClosestPlayerToEntity(living, 64.0D);
                DamageSource src = closest != null ? DamageSource.causePlayerDamage(closest) : DamageSource.cactus;
                living.attackEntityFrom(src, 1.0F);
            } else {
                living.attackEntityFrom(DamageSource.cactus, 1.0F);
            }
        }
    }
}
