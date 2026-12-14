package com.itlesports.nightmaremode.block.blocks;

import com.itlesports.nightmaremode.block.blocks.templates.BlockHammerAnvil;
import com.itlesports.nightmaremode.block.tileEntities.TileEntityHammerAnvil;
import net.minecraft.src.Material;

public final class AlloyAnvilBlock extends BlockHammerAnvil {
    private final boolean platinum;

    public AlloyAnvilBlock(int id, boolean platinum) {
        super(id, Material.iron, soundMetalFootstep, platinum ? "ifhyPlatinumAnvil" : "ifhyCoresteelAnvil",
                platinum ? "nightmare:ifhyPlatinumAnvil" : "nightmare:ifhyCoresteelAnvil");
        this.platinum = platinum;
        this.setPicksEffectiveOn();
    }

    @Override
    protected TileEntityHammerAnvil createAnvilTileEntity() {
        return this.platinum ? new Platinum() : new Coresteel();
    }

    public static final class Coresteel extends TileEntityHammerAnvil {
        public Coresteel() { super(65536); }
    }

    public static final class Platinum extends TileEntityHammerAnvil {
        public Platinum() { super(131072); }
    }
}
