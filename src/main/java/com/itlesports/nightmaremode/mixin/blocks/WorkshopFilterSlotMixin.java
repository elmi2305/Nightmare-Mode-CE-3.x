package com.itlesports.nightmaremode.mixin.blocks;

import btw.inventory.slot.SlotHopperFilter;
import com.itlesports.nightmaremode.block.tileEntities.ChuteHopperTileEntity;
import com.itlesports.nightmaremode.item.items.WorkshopFilter;
import net.minecraft.src.ItemStack;
import net.minecraft.src.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SlotHopperFilter.class)
public abstract class WorkshopFilterSlotMixin {
    @Inject(method = "isItemValid", at = @At("HEAD"), cancellable = true)
    private void allowWorkshopInsert(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (stack != null && stack.getItem() instanceof WorkshopFilter) cir.setReturnValue(true);
        else if (((Slot)(Object)this).inventory instanceof ChuteHopperTileEntity) cir.setReturnValue(false);
    }
}
