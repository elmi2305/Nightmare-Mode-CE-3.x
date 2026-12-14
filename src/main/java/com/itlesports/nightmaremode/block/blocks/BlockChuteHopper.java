package com.itlesports.nightmaremode.block.blocks;

import com.itlesports.nightmaremode.block.blocks.templates.BlockCustomHopperModel;
import com.itlesports.nightmaremode.block.tileEntities.ChuteHopperTileEntity;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.item.items.WorkshopFilter;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.Icon;
import net.minecraft.src.IconRegister;
import net.minecraft.src.RenderBlocks;
import net.minecraft.src.TileEntity;
import net.minecraft.src.World;

public class BlockChuteHopper extends BlockCustomHopperModel {
    @Override
    @Environment(EnvType.CLIENT)
    public void registerIcons(IconRegister icons) {
        super.registerIcons(icons);
        if (NMItems.slagGrate instanceof WorkshopFilter f) f.registerScreen(icons);
        if (NMItems.oreMesh instanceof WorkshopFilter f) f.registerScreen(icons);
        if (NMItems.botanicalSieve instanceof WorkshopFilter f) f.registerScreen(icons);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public boolean renderBlock(RenderBlocks renderer, int x, int y, int z) {
        boolean rendered = super.renderBlock(renderer, x, y, z);
        if (renderer.blockAccess.getBlockTileEntity(x, y, z) instanceof ChuteHopperTileEntity chute
                && chute.getCurrentFilterItem() instanceof WorkshopFilter screen) {
            Icon icon = screen.getHopperFilterIcon();
            if (icon != null) {
                renderer.setRenderBounds(0.1875, 0.875, 0.1875, 0.8125, 0.9375, 0.8125);
                btw.client.render.util.RenderUtils.renderStandardBlockWithTexture(renderer, this, x, y, z, icon);
            }
        }
        return rendered;
    }
    public BlockChuteHopper(int id) {
        super(id,
                "nightmare:ifhyChuteHopperTop",
                "nightmare:ifhyChuteHopperBottom",
                "nightmare:ifhyChuteHopper");
        this.setUnlocalizedName("ifhyChuteHopper");
    }

    @Override
    public TileEntity createNewTileEntity(World world) {
        return new ChuteHopperTileEntity();
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, int neighborId) {
        world.markBlockForUpdate(x, y, z);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, java.util.Random random) {
    }

    @Override
    public boolean canInputMechanicalPower() {
        return false;
    }

    @Override
    public boolean isInputtingMechanicalPower(World world, int x, int y, int z) {
        return false;
    }
}
