package com.itlesports.nightmaremode.block.blocks;

import com.itlesports.nightmaremode.block.tileEntities.TileEntityChristmasPresent;
import com.itlesports.nightmaremode.util.ChristmasPresentLoot;
import com.itlesports.nightmaremode.util.ChristmasPresentRarity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;

import java.util.List;
import java.util.Random;

public class BlockChristmasPresent extends BlockContainer {
    public BlockChristmasPresent(int blockId) {
        super(blockId, Material.cloth);
        this.setHardness(1.2F);
        this.setResistance(2.0F);
        this.setStepSound(Block.soundClothFootstep);
        this.setBlockBounds(0.25F, 0.0F, 0.25F, 0.75F, 0.5F, 0.75F);
        this.setUnlocalizedName("nmChristmasPresent");
        this.setTextureName("nightmare:nmChristmasPresent");
        this.setCreativeTab(CreativeTabs.tabDecorations);
    }

    @Override
    public TileEntity createNewTileEntity(World world) {
        return new TileEntityChristmasPresent();
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getRenderType() {
        return -1;
    }

    @Override
    @Environment(EnvType.CLIENT)
    public boolean renderBlock(RenderBlocks renderer, int i, int j, int k) {
        return false;
    }

    @Override
    @Environment(EnvType.CLIENT)
    public boolean shouldSideBeRendered(IBlockAccess blockAccess, int i, int j, int k, int side) {
        return false;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
        if (!world.isRemote) {
            int meta = world.getBlockMetadata(x, y, z);
            ChristmasPresentRarity rarity = ChristmasPresentRarity.fromId(meta);
            if (!(world.getBlockTileEntity(x, y, z) instanceof TileEntityChristmasPresent present)) return false;
            boolean expired = present.hasExpired();
            if (!world.setBlockToAir(x, y, z) || expired) return true;
            ChristmasPresentLoot.openPresent(world, player, x + 0.5D, y + 0.35D, z + 0.5D, rarity);
        }
        return true;
    }

    @Override
    public int quantityDropped(Random rand) {
        return 0;
    }

    @Override
    public int damageDropped(int meta) {
        return meta;
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void getSubBlocks(int blockId, CreativeTabs tab, List list) {
        for (ChristmasPresentRarity rarity : ChristmasPresentRarity.values()) {
            list.add(new ItemStack(blockId, 1, rarity.getId()));
        }
    }
}
