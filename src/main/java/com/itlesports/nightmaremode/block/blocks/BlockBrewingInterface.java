package com.itlesports.nightmaremode.block.blocks;

import com.itlesports.nightmaremode.block.NMBlocks;
import com.itlesports.nightmaremode.block.tileEntities.BrewingInterfaceTileEntity;
import com.itlesports.nightmaremode.util.NMFields;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.Block;
import net.minecraft.src.Facing;
import net.minecraft.src.Icon;
import net.minecraft.src.IconRegister;
import net.minecraft.src.RenderBlocks;
import net.minecraft.src.EntityPlayer;
import net.minecraft.src.TileEntity;
import net.minecraft.src.World;

public class BlockBrewingInterface extends BlockCisternInterface {
    @Environment(EnvType.CLIENT) private Icon pipeIcon;

    public BlockBrewingInterface(int id) {
        super(id);
        this.setUnlocalizedName("ifhyBrewingInterface");
        this.setTextureName("nightmare:ifhyBrewingInterface");
    }

    @Override public String getModId() { return NMFields.modID; }

    @Override @Environment(EnvType.CLIENT)
    public void registerIcons(IconRegister register) {
        super.registerIcons(register);
        this.pipeIcon = register.registerIcon("nightmare:ifhyBrewingInterface_pipe");
    }

    @Override @Environment(EnvType.CLIENT)
    public boolean renderBlock(RenderBlocks renderer, int x, int y, int z) {
        boolean rendered = super.renderBlock(renderer, x, y, z);
        int side = renderer.blockAccess.getBlockMetadata(x, y, z);
        if (side < 2 || side > 5 || renderer.hasOverrideBlockTexture()) return rendered;
        double dx = Facing.offsetsXForSide[side] * 0.43D;
        double dz = Facing.offsetsZForSide[side] * 0.43D;
        renderer.setRenderBounds(dx < 0 ? dx : dx > 0 ? 1.0D : 0.375D, 0.125D,
                dz < 0 ? dz : dz > 0 ? 1.0D : 0.375D,
                dx > 0 ? 1.0D + dx : dx < 0 ? 0.0D : 0.625D, 0.3125D,
                dz > 0 ? 1.0D + dz : dz < 0 ? 0.0D : 0.625D);
        renderer.setOverrideBlockTexture(this.pipeIcon);
        renderer.renderStandardBlock(this, x, y, z);
        renderer.clearOverrideBlockTexture();
        renderer.setRenderBounds(0, 0, 0, 1, 1, 1);
        return true;
    }

    @Override protected boolean matchesMachine(int id) {
        return id == Block.brewingStand.blockID || NMBlocks.alchemicalColumn != null && id == NMBlocks.alchemicalColumn.blockID;
    }

    @Override public TileEntity createNewTileEntity(World world) { return new BrewingInterfaceTileEntity(); }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
                                    int side, float hitX, float hitY, float hitZ) {
        return true;
    }
}
