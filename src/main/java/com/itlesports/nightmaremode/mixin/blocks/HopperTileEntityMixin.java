package com.itlesports.nightmaremode.mixin.blocks;

import api.item.tag.Tag;
import com.itlesports.nightmaremode.expansion.IndustrialPorts;
import api.inventory.InventoryUtils;
import com.itlesports.nightmaremode.item.items.FilteredHandover;
import com.itlesports.nightmaremode.item.items.WorkshopFilter;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import btw.block.BTWBlocks;
import btw.block.blocks.HopperBlock;
import btw.block.tileentity.HopperTileEntity;
import btw.item.Filtering;
import com.itlesports.nightmaremode.block.tileEntities.HellforgeTileEntity;
import com.itlesports.nightmaremode.block.tileEntities.BrewingInterfaceTileEntity;
import com.itlesports.nightmaremode.block.tileEntities.TungstenForgeTileEntity;
import com.itlesports.nightmaremode.block.tileEntities.TileEntityHammerAnvil;
import net.minecraft.src.Block;
import net.minecraft.src.FurnaceRecipes;
import net.minecraft.src.IInventory;
import net.minecraft.src.ItemStack;
import net.minecraft.src.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.util.Optional;

@Mixin(HopperTileEntity.class)
public abstract class HopperTileEntityMixin extends TileEntity {
    @Redirect(method = "updateEntity", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/src/World;getBlockId(III)I"))
    private int releaseFilteredSoulsInsteadOfFillingUrns(net.minecraft.src.World world, int x, int y, int z) {
        int id = world.getBlockId(x, y, z);
        // treat the urn as absent for soul filtering; leave the placed urn and normal filtering intact.
        return id == BTWBlocks.aestheticNonOpaque.blockID && x == this.xCoord
                && y == this.yCoord - 1 && z == this.zCoord ? 0 : id;
    }

    @Shadow public abstract ItemStack decrStackSize(int iSlot, int iAmount);
    @Shadow public abstract ItemStack getStackInSlot(int iSlot);
    @Shadow public abstract boolean canCurrentFilterProcessItem(ItemStack stack);

    @Unique
    private static IndustrialPorts hopperPorts(TileEntity tile) {
        if (tile instanceof BrewingInterfaceTileEntity port) return port.getHopperInventory();
        return tile instanceof IndustrialPorts station ? station : null;
    }

    @Inject(method = "canCurrentFilterProcessItem", at = @At("HEAD"), cancellable = true, remap = false)
    private void applyWorkshopInsert(ItemStack incoming, CallbackInfoReturnable<Boolean> cir) {
        WorkshopFilter screen = WorkshopFilter.installed((HopperTileEntity)(Object)this);
        if (screen != null) cir.setReturnValue(screen.allows(incoming));
    }

    @Inject(method = "attemptToEjectStackFromInv", at = @At("HEAD"), cancellable = true, remap = false)
    private void insertIntoAutomaticAnvil(CallbackInfo ci) {
        TileEntity target = this.worldObj.getBlockTileEntity(this.xCoord, this.yCoord - 1, this.zCoord);
        if (target instanceof HopperTileEntity hopper && FilteredHandover.handles(hopper)) {
            int start = this.worldObj.rand.nextInt(18);
            for (int offset = 0; offset < 18; offset++) {
                int source = (start + offset) % 18;
                int accepted = FilteredHandover.insert(hopper, this.getStackInSlot(source));
                if (accepted <= 0) continue;
                this.decrStackSize(source, accepted);
                this.worldObj.playAuxSFX(2231, this.xCoord, this.yCoord, this.zCoord, 0);
                break;
            }
            ci.cancel();
            return;
        }
        IndustrialPorts station = hopperPorts(target);
        if (station != null || target instanceof BrewingInterfaceTileEntity) {
            ci.cancel();
            if (station == null) return;
            int start = this.worldObj.rand.nextInt(18);
            for (int n = 0; n < 18; n++) {
                int source = (start + n) % 18;
                int accepted = IndustrialPorts.insert(station, 1, this.getStackInSlot(source), 8);
                if (accepted <= 0) continue;
                this.decrStackSize(source, accepted);
                this.worldObj.playAuxSFX(2231, this.xCoord, this.yCoord, this.zCoord, 0);
                break;
            }
            return;
        }
        if (!(target instanceof TileEntityHammerAnvil anvil)) return;
        // btw's generic insertion does not honor inventory slot filters.
        int first = this.worldObj.rand.nextInt(18);
        for (int offset = 0; offset < 18; ++offset) {
            int slot = (first + offset) % 18;
            ItemStack stack = this.getStackInSlot(slot);
            if (stack == null) continue;
            int moved = anvil.insertFromHopper(stack, 8);
            if (moved <= 0) continue;
            this.decrStackSize(slot, moved);
            this.worldObj.playAuxSFX(2231, this.xCoord, this.yCoord, this.zCoord, 0);
            break;
        }
        ci.cancel();
    }


    @Inject(method = "attemptToEjectStackFromInv", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/World;getBlockTileEntity(III)Lnet/minecraft/src/TileEntity;"), locals = LocalCapture.CAPTURE_FAILHARD, cancellable = true)
    private void governHellforge(CallbackInfo ci, int iStackIndex, ItemStack invStack, int iEjectStackSize, ItemStack ejectStack, int iTargetI, int iTargetJ, int iTargetK, boolean bEjectIntoWorld, int iTargetBlockID, Block targetBlock) {
        TileEntity targetTileEntity = this.worldObj.getBlockTileEntity(iTargetI, iTargetJ, iTargetK);
        if (targetTileEntity instanceof HellforgeTileEntity hellforge) {
            ItemStack input = hellforge.getStackInSlot(0);
            ejectStack.stackSize = 1; // caps it to 1 so it transfers 1 item at a time
            if (input == null && (hellforge instanceof TungstenForgeTileEntity
                    ? hellforge.canInsertItem(0, ejectStack, 1) : this.isItemValidForSmelting(ejectStack))) {
                hellforge.setInventorySlotContents(0, ejectStack.copy());
                this.decrStackSize(iStackIndex, 1);
                this.worldObj.playAuxSFX(2231, this.xCoord, this.yCoord, this.zCoord, 0);
                hellforge.onInventoryChanged();
            }
            ci.cancel();
        }
    }

    @Inject(method = "updateEntity", at = @At("TAIL"))
    private void extractFromHellforgeWhenPowered(CallbackInfo ci) {
        if (this.worldObj.isRemote
                || this.worldObj.getTotalWorldTime() % 3L != 0L
                || !((HopperBlock)BTWBlocks.hopper).isBlockOn(
                        this.worldObj, this.xCoord, this.yCoord, this.zCoord)) {
            return;
        }

        TileEntity tileAbove = this.worldObj.getBlockTileEntity(this.xCoord, this.yCoord + 1, this.zCoord);
        IndustrialPorts ports = hopperPorts(tileAbove);
        if (ports != null) {
            for (int slot : ports.getSlotsForFace(0)) {
                ItemStack stack = ports.getStackInSlot(slot);
                if (stack == null || !ports.canExtractItem(slot, stack, 0) || !this.canCurrentFilterProcessItem(stack)) continue;
                int count = Math.min(8, stack.stackSize);
                ItemStack offered = stack.copy();
                offered.stackSize = count;
                boolean all = InventoryUtils.addItemStackToInventoryInSlotRange((IInventory)(Object)this, offered, 0, 17);
                int moved = all ? count : count - offered.stackSize;
                if (moved <= 0) continue;
                ports.decrStackSize(slot, moved);
                ports.onInventoryChanged();
                this.worldObj.playAuxSFX(2231, this.xCoord, this.yCoord, this.zCoord, 0);
                break;
            }
            return;
        }
        if (!(tileAbove instanceof HellforgeTileEntity)
                && !(tileAbove instanceof TileEntityHammerAnvil anvil && anvil.isAutomatic())) {
            return;
        }

        IInventory source = (IInventory)tileAbove;

        ItemStack output = source.getStackInSlot(2);
        if (output == null || !this.canCurrentFilterProcessItem(output)) {
            return;
        }

        int transferLimit = Math.min(8, output.stackSize);
        ItemStack transfer = output.copy();
        transfer.stackSize = transferLimit;
        boolean fullyInserted = InventoryUtils.addItemStackToInventoryInSlotRange(
                (IInventory)(Object)this, transfer, 0, 17);
        int transferred = fullyInserted ? transferLimit : transferLimit - transfer.stackSize;
        if (transferred > 0) {
            source.decrStackSize(2, transferred);
            this.worldObj.playAuxSFX(2231, this.xCoord, this.yCoord, this.zCoord, 0);
        }
    }


    @Unique
    protected boolean isItemValidForSmelting(ItemStack stack) {
        if (stack == null) {
            return false;
        } else {
            ItemStack var1 = FurnaceRecipes.smelting().getSmeltingResult(stack.getItem().itemID);
            return var1 != null;
        }
    }
}
