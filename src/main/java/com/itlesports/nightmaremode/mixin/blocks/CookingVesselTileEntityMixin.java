package com.itlesports.nightmaremode.mixin.blocks;

import api.inventory.InventoryUtils;
import btw.item.BTWItems;
import net.minecraft.src.IInventory;
import org.spongepowered.asm.mixin.injection.Redirect;
import btw.block.tileentity.CookingVesselTileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.src.ItemStack;

@Mixin(CookingVesselTileEntity.class)
public class CookingVesselTileEntityMixin {
    @Redirect(method = "doesContainExplosives", remap = false, at = @At(value = "INVOKE",
            target = "Lapi/inventory/InventoryUtils;getFirstOccupiedStackOfItem(Lnet/minecraft/src/IInventory;I)I"))
    private int allowHellfireDust(IInventory vessel, int itemId) {
        return itemId == BTWItems.hellfireDust.itemID ? -1 : InventoryUtils.getFirstOccupiedStackOfItem(vessel, itemId);
    }

    @Shadow(remap = false) protected ItemStack[] contents;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void expandVesselInventory(CallbackInfo ci) {
        this.contents = java.util.Arrays.copyOf(this.contents, 27);
    }

    @Inject(method = "getSizeInventory", at = @At("RETURN"), cancellable = true)
    private void useAllVesselSlots(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(27);
    }

    @Shadow(remap = false) protected int stokedCooldownCounter;

    @org.spongepowered.asm.mixin.Unique
    private int journeyWork(int base) {
        CookingVesselTileEntity tile = (CookingVesselTileEntity)(Object)this;
        if (tile.worldObj == null) return base;
        if (base == 48000 && tile.getBlockType() instanceof com.itlesports.nightmaremode.block.blocks.AlloyCrucibleBlock crucible) {
            return crucible.requiredWork(base);
        }
        if (tile.getBlockType() instanceof com.itlesports.nightmaremode.block.blocks.AlloyCauldronBlock cauldron) {
            return cauldron.requiredWork(base);
        }
        return base;
    }

    @ModifyConstant(method = "performNormalFireUpdate", constant = @Constant(intValue = 4350),remap = false)
    private int lowerCookTimeNormal(int constant){
        return journeyWork(24000);
    }
    @ModifyConstant(method = "performStokedFireUpdate", constant = @Constant(intValue = 4350),remap = false)
    private int lowerCookTimeStoked(int constant){
        return journeyWork(48000);
    }

    @ModifyConstant(method = "updateEntity", constant = @Constant(intValue = 4350))
    private int lowerCookTimeVisually(int constant){
        if(this.stokedCooldownCounter > 0){
            return journeyWork(48000);
        }
        return journeyWork(24000);
    }
}
