package com.itlesports.nightmaremode.mixin.render;

import com.itlesports.nightmaremode.block.blocks.CisternBlock;
import com.itlesports.nightmaremode.block.tileEntities.CisternTileEntity;
import com.itlesports.nightmaremode.util.NMFields;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(RenderBlocks.class)
public class RenderBlocksMixin {
    @Shadow public IBlockAccess blockAccess;

    @Unique private BlockCauldron nightmareMode$renderingCauldron;
    @Unique private int nightmareMode$cauldronX;
    @Unique private int nightmareMode$cauldronY;
    @Unique private int nightmareMode$cauldronZ;

    @Inject(method = "renderBlockCauldron", at = @At("HEAD"))
    private void captureRenderedCauldron(BlockCauldron block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        this.nightmareMode$renderingCauldron = block;
        this.nightmareMode$cauldronX = x;
        this.nightmareMode$cauldronY = y;
        this.nightmareMode$cauldronZ = z;
    }

    @Inject(method = "renderBlockCauldron", at = @At("RETURN"))
    private void clearRenderedCauldron(BlockCauldron block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        this.nightmareMode$renderingCauldron = null;
    }

    @Redirect(method = "renderBlockCauldron", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/src/BlockCauldron;getCauldronIcon(Ljava/lang/String;)Lnet/minecraft/src/Icon;"))
    private Icon useCisternInterior(String part) {
        return nightmareMode$renderingCauldron instanceof CisternBlock cistern
                ? cistern.getInnerIcon() : BlockCauldron.getCauldronIcon(part);
    }

    @ModifyArgs(method = "renderBlockCauldron", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/Tessellator;setColorOpaque_F(FFF)V", ordinal = 2))
    private void clearCisternFluidTint(Args args) {
        if (!(this.nightmareMode$renderingCauldron instanceof CisternBlock) || this.blockAccess == null) {
            return;
        }

        TileEntity tile = this.blockAccess.getBlockTileEntity(this.nightmareMode$cauldronX, this.nightmareMode$cauldronY, this.nightmareMode$cauldronZ);
        if (!(tile instanceof CisternTileEntity)) {
            return;
        }

        CisternTileEntity cistern = (CisternTileEntity) tile;
        if (cistern.getFluid() == CisternTileEntity.FLUID_EMPTY && !cistern.getWaitingCompound().isEmpty()) {
            int rgb = com.itlesports.nightmaremode.crafting.recipe.types.CisternCompoundRecipe.tint(cistern.getWaitingCompound());
            args.set(0, (rgb >> 16 & 255) / 255F);
            args.set(1, (rgb >> 8 & 255) / 255F);
            args.set(2, (rgb & 255) / 255F);
        } else if (cistern.getFluid() != CisternTileEntity.FLUID_WATER) {
            args.set(0, 1.0F);
            args.set(1, 1.0F);
            args.set(2, 1.0F);
        }
    }

    @Redirect(method = "renderBlockCauldron", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/BlockFluid;getFluidIcon(Ljava/lang/String;)Lnet/minecraft/src/Icon;"))
    private Icon useCustomWaterTex(String texName) {
        Icon originalIcon = BlockFluid.getFluidIcon(texName);
        if (!(this.nightmareMode$renderingCauldron instanceof CisternBlock) || this.blockAccess == null) {
            return originalIcon;
        }

        TileEntity tile = this.blockAccess.getBlockTileEntity(this.nightmareMode$cauldronX, this.nightmareMode$cauldronY, this.nightmareMode$cauldronZ);
        if (!(tile instanceof CisternTileEntity)) {
            return originalIcon;
        }
        int fluid = ((CisternTileEntity) tile).getFluid();
        if(fluid == CisternTileEntity.FLUID_WATER){
            return originalIcon;
        }
        else if (fluid == CisternTileEntity.FLUID_SLURRY){
            return NMFields.ICON_SLURRY != null ? NMFields.ICON_SLURRY : originalIcon;
        }
        else if (fluid == CisternTileEntity.FLUID_BRINE){
            return NMFields.ICON_BRINE != null ? NMFields.ICON_BRINE : originalIcon;
        }
        else if (fluid == CisternTileEntity.FLUID_ACIDIC_WASH){
            return NMFields.ICON_ACID != null ? NMFields.ICON_ACID : originalIcon;
        }
        else if (fluid == CisternTileEntity.FLUID_LAVA){
            return BlockFluid.getFluidIcon("lava_still");
        }
        return originalIcon;
    }
}
