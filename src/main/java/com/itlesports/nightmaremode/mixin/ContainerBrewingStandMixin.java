package com.itlesports.nightmaremode.mixin;

import com.itlesports.nightmaremode.util.interfaces.CompoundBrewingAccess;
import com.itlesports.nightmaremode.crafting.recipe.types.CisternCompoundRecipe;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ContainerBrewingStand.class)
public abstract class ContainerBrewingStandMixin extends Container {
    @Shadow private TileEntityBrewingStand tileBrewingStand;
    @Unique private int sentUnits = -1;
    @Unique private int sentCompound = -1;
    @Unique private int sentFuel = -1;
    @Unique private int sentProgress = -1;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void addChemistryControls(InventoryPlayer inventory, TileEntityBrewingStand stand, CallbackInfo ci) {
        this.addSlotToContainer(this.chemistrySlot(stand, 4, 19, 29));
        this.addSlotToContainer(this.chemistrySlot(stand, 5, 139, 24));
        this.addSlotToContainer(this.chemistrySlot(stand, 6, 139, 44));
    }

    @Unique
    private Slot chemistrySlot(TileEntityBrewingStand stand, int slot, int x, int y) {
        return new Slot(stand, slot, x, y) {
            @Override public boolean isItemValid(ItemStack stack) { return stand.isItemValidForSlot(slot, stack); }
        };
    }

    @Inject(method = "onCraftGuiOpened", at = @At("TAIL"))
    private void sendChemicalState(ICrafting viewer, CallbackInfo ci) {
        CompoundBrewingAccess stand = (CompoundBrewingAccess)this.tileBrewingStand;
        viewer.sendProgressBarUpdate(this, 4, CisternCompoundRecipe.networkId(stand.nm$getCompound()));
        viewer.sendProgressBarUpdate(this, 1, stand.nm$getCompoundUnits());
        viewer.sendProgressBarUpdate(this, 2, stand.nm$getBlazeCharge());
        viewer.sendProgressBarUpdate(this, 3, stand.nm$getCompoundProgress());
    }

    @Inject(method = "detectAndSendChanges", at = @At("TAIL"))
    private void syncChemicalState(CallbackInfo ci) {
        CompoundBrewingAccess stand = (CompoundBrewingAccess)this.tileBrewingStand;
        int units = stand.nm$getCompoundUnits();
        int compound = CisternCompoundRecipe.networkId(stand.nm$getCompound());
        int fuel = stand.nm$getBlazeCharge();
        int progress = stand.nm$getCompoundProgress();
        for (Object listener : this.crafters) {
            ICrafting viewer = (ICrafting)listener;
            if (compound != this.sentCompound) viewer.sendProgressBarUpdate(this, 4, compound);
            if (units != this.sentUnits) viewer.sendProgressBarUpdate(this, 1, units);
            if (fuel != this.sentFuel) viewer.sendProgressBarUpdate(this, 2, fuel);
            if (progress != this.sentProgress) viewer.sendProgressBarUpdate(this, 3, progress);
        }
        this.sentUnits = units;
        this.sentCompound = compound;
        this.sentFuel = fuel;
        this.sentProgress = progress;
    }

    @Inject(method = "updateProgressBar", at = @At("TAIL"))
    private void receiveChemicalState(int field, int value, CallbackInfo ci) {
        ((CompoundBrewingAccess)this.tileBrewingStand).nm$updateCompoundDisplay(field, value);
    }

    @Override public boolean enchantItem(EntityPlayer player, int action) {
        if (action != 81 || !this.tileBrewingStand.isUseableByPlayer(player)) return false;
        ((CompoundBrewingAccess)this.tileBrewingStand).nm$requestEmptyCompound();
        return true;
    }
}
