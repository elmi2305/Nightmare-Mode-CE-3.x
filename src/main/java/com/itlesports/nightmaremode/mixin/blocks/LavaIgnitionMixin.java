package com.itlesports.nightmaremode.mixin.blocks;

import btw.block.blocks.LavaBlockStationary;
import net.minecraft.src.BlockStationary;
import net.minecraft.src.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin({BlockStationary.class, LavaBlockStationary.class})
public class LavaIgnitionMixin {
    @Inject(method = "updateTick", at = @At("HEAD"), cancellable = true)
    private void preventNetherLavaIgnition(World world, int x, int y, int z, Random random, CallbackInfo ci) {
        // lava has its own direct-contact and nearby ignition paths, separate from fire spread.
        if (world.provider.dimensionId == -1) ci.cancel();
    }
}
