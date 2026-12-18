package com.itlesports.nightmaremode.mixin;

import com.itlesports.nightmaremode.underworld.WorldProviderUnderworld;
import com.itlesports.nightmaremode.util.NMFields;
import com.itlesports.nightmaremode.worldgen.JourneyBiome;
import net.minecraft.src.World;
import net.minecraft.src.WorldProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WorldProvider.class)
public class WorldProviderMixin {
    @Shadow public World worldObj;
    @Shadow public int dimensionId;

    @Inject(method = "getProviderForDimension", at = @At("HEAD"),cancellable = true)
    private static void addUnderworld(int par0, CallbackInfoReturnable<WorldProvider> cir){
        if(par0 == NMFields.UNDERWORLD_DIMENSION){
            cir.setReturnValue(new WorldProviderUnderworld());
        }
    }

    @Inject(method = "canCoordinateBeSpawn", at = @At("RETURN"), cancellable = true)
    private void allowJourneyBiomeSpawnSurface(int x, int z, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() || this.dimensionId != 0) return;
        JourneyBiome biome = JourneyBiome.at(this.worldObj.getBiomeGenForCoords(x, z));
        if (biome == null || !biome.canSpawnAtStart()) return;
        if (biome.supportsSpawnSurface(this.worldObj.getFirstUncoveredBlock(x, z))) {
            cir.setReturnValue(true);
        }
    }
//    @Inject(method = "isSurfaceWorld", at = @At("HEAD"),cancellable = true)
//    private void hellEvent(CallbackInfoReturnable<Boolean> cir)
//    {
//        if(NMEvents.SimpleEvent.HELL.isActive()){
//            cir.setReturnValue(false);
//        }
//    }
}
