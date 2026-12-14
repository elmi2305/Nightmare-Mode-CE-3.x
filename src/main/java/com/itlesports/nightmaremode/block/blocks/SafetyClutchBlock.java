package com.itlesports.nightmaremode.block.blocks;

import btw.block.blocks.RedstoneClutchBlock;
import com.itlesports.nightmaremode.block.NMBlocks;
import com.itlesports.nightmaremode.mechanical.MechanicalStressManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;

import java.util.Random;

// combined safety clutch: trips non-destructively on stress overload AND disengages windmill-fed lines during non-desert thunderstorms.
public final class SafetyClutchBlock extends RedstoneClutchBlock {
    private final boolean tripped;

    public SafetyClutchBlock(int id, boolean tripped) {
        super(id);
        this.tripped = tripped;
        this.setUnlocalizedName(tripped ? "ifhySafetyClutchTripped" : "ifhySafetyClutch");
        this.setTextureName("nightmare:ifhySafetyClutch");
        if (tripped) this.setCreativeTab(null);
    }

    public boolean isTripped() {
        return this.tripped;
    }

    public static boolean isWindmillStormHazard(World world, int x, int y, int z) {
        if (world == null || world.provider.dimensionId != 0 || !world.isThundering()) return false;
        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        // desert and dry biomes cannot thunder/overpower windmills.
        if (biome != null && biome.getIntRainfall() <= 0) return false;
        return MechanicalStressManager.isDrivenByWindMill(world, x, y, z);
    }

    public boolean trip(World world, int x, int y, int z) {
        if (world.isRemote || this.tripped || world.getBlockId(x, y, z) != this.blockID
                || !super.isGearBoxOn(world, x, y, z)) return false;
        if (!world.setBlock(x, y, z, NMBlocks.safetyClutchTripped.blockID, this.getFacing(world, x, y, z), 3)) return false;
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "random.anvil_land", 0.6F, 1.6F);
        return true;
    }

    private void reset(World world, int x, int y, int z) {
        if (!world.isRemote && world.getBlockId(x, y, z) == this.blockID) {
            world.setBlock(x, y, z, NMBlocks.safetyClutch.blockID, this.getFacing(world, x, y, z), 3);
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "random.click", 0.5F, 0.8F);
        }
    }

    @Override
    public boolean isGearBoxOn(IBlockAccess access, int x, int y, int z) {
        if (this.tripped) return false;
        if (access instanceof World world && isWindmillStormHazard(world, x, y, z)) return false;
        return super.isGearBoxOn(access, x, y, z);
    }

    @Override
    public boolean isGearBoxOn(int metadata) {
        return !this.tripped && super.isGearBoxOn(metadata);
    }

    @Override
    public void overpower(World world, int x, int y, int z) {
        if (isWindmillStormHazard(world, x, y, z)) {
            if (super.isGearBoxOn(world, x, y, z)) this.setGearBoxOn(world, x, y, z, false);
        } else if (!this.trip(world, x, y, z)) {
            super.overpower(world, x, y, z);
        }
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float a, float b, float c) {
        if (this.tripped && player.getCurrentEquippedItem() == null) {
            this.reset(world, x, y, z);
            return true;
        }
        return super.onBlockActivated(world, x, y, z, player, side, a, b, c);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, int id) {
        if (!this.tripped) {
            super.onNeighborBlockChange(world, x, y, z, id);
        } else if (world.isBlockGettingPowered(x, y, z) || world.isBlockGettingPowered(x, y + 1, z)) {
            this.reset(world, x, y, z);
        }
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        if (this.tripped) return;
        if (isWindmillStormHazard(world, x, y, z)) {
            if (super.isGearBoxOn(world, x, y, z)) this.setGearBoxOn(world, x, y, z, false);
        } else {
            super.updateTick(world, x, y, z, random);
        }
        if (world.getBlockId(x, y, z) == this.blockID && world.provider.dimensionId == 0) {
            world.scheduleBlockUpdate(x, y, z, this.blockID, this.tickRate(world));
        }
    }

    @Override
    protected boolean isCurrentStateValid(World world, int x, int y, int z) {
        return this.tripped || super.isCurrentStateValid(world, x, y, z);
    }

    @Override
    public int idDropped(int metadata, Random random, int fortune) {
        return NMBlocks.safetyClutch.blockID;
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void registerIcons(IconRegister register) {
        super.registerIcons(register);
        if (this.tripped) this.blockIcon = register.registerIcon("nightmare:ifhySafetyClutchTripped");
    }
}
