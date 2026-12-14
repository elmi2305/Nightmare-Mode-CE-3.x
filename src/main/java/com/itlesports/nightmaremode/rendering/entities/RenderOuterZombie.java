package com.itlesports.nightmaremode.rendering.entities;

import com.itlesports.nightmaremode.entity.outer.EntityFrostWalkerZombie;
import com.itlesports.nightmaremode.entity.outer.EntityIceZombie;
import net.minecraft.src.EntityZombie;
import net.minecraft.src.RenderZombie;
import net.minecraft.src.ResourceLocation;

public class RenderOuterZombie extends RenderZombie {
    private static final ResourceLocation WALKER = new ResourceLocation("nightmare:textures/entity/ifhyFrostWalkerZombie.png");
    private static final ResourceLocation MUMMY = new ResourceLocation("nightmare:textures/entity/outer/ifhyMummyZombie.png");
    private static final ResourceLocation ICE = new ResourceLocation("nightmare:textures/entity/outer/ifhyIceZombie.png");

    @Override
    protected ResourceLocation func_110863_a(EntityZombie zombie) {
        if (zombie instanceof EntityFrostWalkerZombie) return WALKER;
        return zombie instanceof EntityIceZombie ? ICE : MUMMY;
    }
}
