package com.itlesports.nightmaremode.block.blocks;

import com.itlesports.nightmaremode.network.PollutionVisualNet;
import com.itlesports.nightmaremode.util.NMFields;
import com.itlesports.nightmaremode.worldgen.JourneyBiome;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;

import java.util.List;
import java.util.Random;

public final class BlockJourneyLeaves extends BlockLeaves {
    public BlockJourneyLeaves(int id, String name) {
        super(id);
        JourneyBiome.setName(this, name);
    }

    @Override public String getModId() { return NMFields.modID; }

    @Override
    public int idDropped(int metadata, Random random, int fortune) {
        return 0;
    }

    @Override
    public void dropBlockAsItemWithChance(World world, int x, int y, int z, int metadata, float chance, int fortune) {
        // btw leaves emit a sapling directly, even if idDropped returns zero.
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY,
                             float hitZ, int metadata) {
        return 4;
    }

    @Override
    public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int metadata) {
        ItemStack held = player.getCurrentEquippedItem();
        if (!world.isRemote && held != null && held.getItem() instanceof ItemShears) {
            player.addStat(StatList.mineBlockStatArray[this.blockID], 1);
            this.dropBlockAsItem_do(world, x, y, z, new ItemStack(this));
            return;
        }
        super.harvestBlock(world, player, x, y, z, metadata);
    }

    @Override @Environment(EnvType.CLIENT)
    public void getSubBlocks(int id, CreativeTabs tab, List list) {
        list.add(new ItemStack(id, 1, 0));
    }

    @Override @Environment(EnvType.CLIENT)
    public void registerIcons(IconRegister register) {
        this.blockIcon = register.registerIcon(this.getTextureName());
    }

    @Override @Environment(EnvType.CLIENT)
    public Icon getIcon(int side, int metadata) { return this.blockIcon; }
    @Override @Environment(EnvType.CLIENT)
    public int getBlockColor() { return 0xFFFFFF; }
    @Override @Environment(EnvType.CLIENT)
    public int getRenderColor(int metadata) { return 0xFFFFFF; }
    @Override @Environment(EnvType.CLIENT)
    public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
        return PollutionVisualNet.tintColor(0xFFFFFF, x, z);
    }
}
