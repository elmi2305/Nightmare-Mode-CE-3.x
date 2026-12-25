package com.itlesports.nightmaremode.mixin.render;

import api.block.blocks.FallingSlabBlock;
import btw.block.blocks.LooseDirtSlabBlock;
import com.itlesports.nightmaremode.rendering.InfiniteSlabRender;
import net.minecraft.src.Material;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LooseDirtSlabBlock.class)
public abstract class LooseDirtSlabColorMixin extends FallingSlabBlock {
    protected LooseDirtSlabColorMixin(int id, Material material) {
        super(id, material);
    }

    @Override
    public int getRenderColor(int meta) {
        return meta == InfiniteSlabRender.GOLD_TINT ? 0xFFDE48 : super.getRenderColor(meta);
    }
}
