package com.itlesports.nightmaremode.mixin.gui;

import btw.inventory.BTWContainers;
import com.itlesports.nightmaremode.block.tileEntities.TileEntityDisenchantmentTable;
import com.itlesports.nightmaremode.nmgui.ContainerDisenchantment;
import com.itlesports.nightmaremode.nmgui.ContainerDisenchantmentGui;
import com.itlesports.nightmaremode.nmgui.ContainerMinerDrill;
import com.itlesports.nightmaremode.nmgui.GuiMinerDrill;
import com.itlesports.nightmaremode.block.tileEntities.MinerDrillTileEntity;
import com.itlesports.nightmaremode.block.tileEntities.TerrainExtractorTileEntity;
import com.itlesports.nightmaremode.nmgui.ContainerTerrainExtractor;
import com.itlesports.nightmaremode.nmgui.GuiTerrainExtractor;
import com.itlesports.nightmaremode.block.tileEntities.EnderAssemblerTileEntity;
import com.itlesports.nightmaremode.nmgui.ContainerEnderAssembler;
import com.itlesports.nightmaremode.nmgui.GuiEnderAssembler;
import com.itlesports.nightmaremode.block.tileEntities.VoidExtractorTileEntity;
import com.itlesports.nightmaremode.nmgui.ContainerVoidExtractor;
import com.itlesports.nightmaremode.nmgui.GuiVoidExtractor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(BTWContainers.class)
public class BTWContainersMixin {
    @Environment(EnvType.CLIENT)
    @Inject(method = "getAssociatedGui", at = @At("HEAD"),cancellable = true)
    private static void registerAnvilGuiUsingBTWMod(EntityClientPlayerMP p, int containerID, CallbackInfoReturnable<GuiContainer> cir){
        if (containerID == com.itlesports.nightmaremode.nmgui.ContainerColumn.ID) {
            cir.setReturnValue(new com.itlesports.nightmaremode.nmgui.GuiColumn(p.inventory,
                    new com.itlesports.nightmaremode.block.tileEntities.AlchemicalColumnTileEntity()));
            return;
        }
        if(containerID == ContainerDisenchantment.ID){
            cir.setReturnValue(new ContainerDisenchantmentGui(p.inventory, new TileEntityDisenchantmentTable()));
        }
        if (containerID == com.itlesports.nightmaremode.nmgui.ContainerAutoAnvil.ID) {
            cir.setReturnValue(new com.itlesports.nightmaremode.nmgui.GuiAutoAnvil(p.inventory,
                    new com.itlesports.nightmaremode.block.tileEntities.TileEntityHammerAnvil()));
        }
        if (containerID == com.itlesports.nightmaremode.nmgui.ContainerPhaseAnvil.ID) {
            cir.setReturnValue(new com.itlesports.nightmaremode.nmgui.GuiPhaseAnvil(p.inventory,
                    new com.itlesports.nightmaremode.block.tileEntities.TileEntityHammerAnvil()));
        }
        if (containerID == ContainerMinerDrill.ID) {
            cir.setReturnValue(new GuiMinerDrill(p.inventory, new MinerDrillTileEntity()));
        }
        if (containerID == ContainerTerrainExtractor.ID) {
            cir.setReturnValue(new GuiTerrainExtractor(p.inventory, new TerrainExtractorTileEntity()));
        }
        if (containerID == ContainerEnderAssembler.ID) {
            cir.setReturnValue(new GuiEnderAssembler(p.inventory, new EnderAssemblerTileEntity()));
        }
        if (containerID == ContainerVoidExtractor.ID) {
            cir.setReturnValue(new GuiVoidExtractor(p.inventory, new VoidExtractorTileEntity()));
        }
    }
}
