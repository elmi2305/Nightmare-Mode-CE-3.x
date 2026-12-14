package com.itlesports.nightmaremode.block.blocks;

import com.itlesports.nightmaremode.block.tileEntities.IndustrialTile;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;

import java.util.function.Supplier;

/** Full-cube machine housing. The active bit is replicated as ordinary metadata. */
public class WorkshopBlock extends BlockContainer {
    private final Supplier<? extends IndustrialTile> factory;
    private final boolean basin;
    @Environment(EnvType.CLIENT) private Icon alternate;

    public WorkshopBlock(int id, String name, Supplier<? extends IndustrialTile> factory, boolean basin) {
        super(id, Material.iron);
        this.factory = factory;
        this.basin = basin;
        setUnlocalizedName("ifhy" + name);
        setTextureName("nightmare:ifhy" + name);
        setCreativeTab(CreativeTabs.tabRedstone);
        setHardness(3.5F);
        setResistance(12F);
        setPicksEffectiveOn();
        setStepSound(soundMetalFootstep);
    }
    @Override public TileEntity createNewTileEntity(World world) { return factory.get(); }
    @Override public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
                                               int side, float a, float b, float c) {
        if (!(world.getBlockTileEntity(x,y,z) instanceof IndustrialTile station)) return false;
        return world.isRemote || station.use(player);
    }
    @Override public void breakBlock(World world, int x, int y, int z, int old, int meta) {
        if (world.getBlockTileEntity(x,y,z) instanceof IndustrialTile station) station.release();
        super.breakBlock(world,x,y,z,old,meta);
    }
    @Override @Environment(EnvType.CLIENT)
    public void registerIcons(IconRegister register) {
        super.registerIcons(register);
        alternate = register.registerIcon(getTextureName() + (basin ? "Top" : "On"));
    }
    @Override @Environment(EnvType.CLIENT)
    public Icon getIcon(int side, int meta) {
        return (basin ? side == 1 : (meta & 8) != 0) ? alternate : blockIcon;
    }
}
