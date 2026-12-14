package com.itlesports.nightmaremode.mixin.render;

import btw.block.blocks.SawBlock;
import com.itlesports.nightmaremode.block.blocks.AlloySawBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(SawBlock.class)
public class AlloySawIconsMixin {
    @ModifyArg(method = "registerIcons", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/src/IconRegister;registerIcon(Ljava/lang/String;)Lnet/minecraft/src/Icon;"), index = 0, require = 4)
    private String useAlloySawPart(String original) {
        if (!((Object)this instanceof AlloySawBlock saw)) return original;
        String base = "nightmare:" + saw.tier.key;
        return switch (original) {
            case "btw:saw_front" -> base + "Front";
            case "btw:saw_back" -> base + "Back";
            case "btw:saw_blade" -> base + "Blade";
            case "btw:saw_blade_powered" -> base + "BladePowered";
            default -> original;
        };
    }
}
