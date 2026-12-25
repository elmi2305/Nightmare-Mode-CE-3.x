package com.itlesports.nightmaremode.mixin.blocks;

import btw.block.blocks.CookingVesselBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(CookingVesselBlock.class)
public class CookingVesselBlockMixin {
    @ModifyConstant(method = "onEntityCollidedWithBlock", constant = @Constant(intValue = 8))
    private int nm$allowAllVesselSlots(int constant) {
        return 26;
    }
}
