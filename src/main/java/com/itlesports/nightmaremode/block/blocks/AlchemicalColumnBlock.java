package com.itlesports.nightmaremode.block.blocks;

import com.itlesports.nightmaremode.block.tileEntities.AlchemicalColumnTileEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;
import java.util.Random;

public final class AlchemicalColumnBlock extends BlockBrewingStand {
    @Environment(EnvType.CLIENT) private Icon active;

    public AlchemicalColumnBlock(int id) {
        super(id);
        setUnlocalizedName("ifhyAlchemicalColumn");
        setTextureName("nightmare:ifhyAlchemicalColumn");
        setHardness(3.5F);
        setResistance(12F);
        setPicksEffectiveOn();
        setStepSound(soundMetalFootstep);
    }

    @Override public TileEntity createNewTileEntity(World world) { return new AlchemicalColumnTileEntity(); }
    @Override public int idDropped(int meta, Random random, int fortune) { return blockID; }
    @Override public int idPicked(World world, int x, int y, int z) { return blockID; }
    @Override public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase owner, ItemStack stack) {}

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
                                    int side, float hitX, float hitY, float hitZ) {
        return world.isRemote || world.getBlockTileEntity(x,y,z) instanceof AlchemicalColumnTileEntity column && column.use(player);
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, int old, int meta) {
        if (world.getBlockTileEntity(x,y,z) instanceof AlchemicalColumnTileEntity column) column.release();
        super.breakBlock(world,x,y,z,old,meta);
    }

    @Override @Environment(EnvType.CLIENT)
    public void registerIcons(IconRegister registry) {
        super.registerIcons(registry);
        active = registry.registerIcon("nightmare:ifhyAlchemicalColumnOn");
    }

    @Override @Environment(EnvType.CLIENT)
    public Icon getIcon(int side, int meta) { return (meta & 8) == 0 ? blockIcon : active; }

    @Override @Environment(EnvType.CLIENT)
    public boolean renderBlock(RenderBlocks renderer, int x, int y, int z) {
        return renderer.renderBlockBrewingStand(this, x, y, z);
    }
}
