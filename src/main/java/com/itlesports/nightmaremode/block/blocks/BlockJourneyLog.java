package com.itlesports.nightmaremode.block.blocks;

import com.itlesports.nightmaremode.util.NMFields;
import com.itlesports.nightmaremode.worldgen.JourneyBiome;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;

import java.util.List;
import java.util.Random;

public final class BlockJourneyLog extends BlockLog {
    private final int baseWood;
    public final Item bark;
    @Environment(EnvType.CLIENT) private Icon endIcon;

    public BlockJourneyLog(int id, String name, int baseWood, Item bark) {
        super(id);
        this.baseWood = baseWood;
        this.bark = bark;
        JourneyBiome.setName(this, name);
    }

    @Override public String getModId() { return NMFields.modID; }

    @Override
    public int idDropped(int metadata, Random random, int fortune) {
        return this.blockID;
    }

    @Override public int damageDropped(int metadata) { return 0; }
    @Override public int func_111050_e(int metadata) { return 0; }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int facing, float hitX, float hitY,
                             float hitZ, int metadata) {
        return super.onBlockPlaced(world, x, y, z, facing, hitX, hitY, hitZ, this.baseWood);
    }

    @Override
    public boolean getIsStump(IBlockAccess world, int x, int y, int z) {
        return world.getBlockId(x, y, z) == this.blockID && this.getIsStump(world.getBlockMetadata(x, y, z));
    }

    @Override
    public int getFurnaceBurnTime(int damage) {
        return super.getFurnaceBurnTime(this.baseWood);
    }

    @Override @Environment(EnvType.CLIENT)
    public void getSubBlocks(int id, CreativeTabs tab, List list) {
        list.add(new ItemStack(id, 1, 0));
    }

    @Override @Environment(EnvType.CLIENT)
    public void registerIcons(IconRegister register) {
        this.blockIcon = register.registerIcon(this.getTextureName());
        this.endIcon = register.registerIcon(this.getTextureName() + "_top");
    }

    @Override @Environment(EnvType.CLIENT)
    public Icon getIcon(int side, int metadata) {
        int axis = metadata & 12;
        return switch (axis) {
            case 4 -> side == 4 || side == 5 ? this.endIcon : this.blockIcon;
            case 8 -> side == 2 || side == 3 ? this.endIcon : this.blockIcon;
            default -> side < 2 ? this.endIcon : this.blockIcon;
        };
    }
}
