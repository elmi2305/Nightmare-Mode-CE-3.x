package com.itlesports.nightmaremode.block.tileEntities;

import btw.block.tileentity.HopperTileEntity;
import com.itlesports.nightmaremode.item.items.WorkshopFilter;
import com.itlesports.nightmaremode.util.interfaces.IChuteTransferFilter;
import com.itlesports.nightmaremode.util.interfaces.CompoundBrewingAccess;
import com.itlesports.nightmaremode.crafting.manager.BrewingStandRecipeManager;
import net.minecraft.src.AxisAlignedBB;
import net.minecraft.src.Entity;
import net.minecraft.src.EntityMinecart;
import net.minecraft.src.IInventory;
import net.minecraft.src.Item;
import net.minecraft.src.ItemStack;
import net.minecraft.src.TileEntity;

import java.util.List;

public class ChuteHopperTileEntity extends HopperTileEntity {
    private static IChuteTransferFilter transferFilter = IChuteTransferFilter.ALLOW_ALL;

    public static void setTransferFilter(IChuteTransferFilter filter) {
        transferFilter = filter == null ? IChuteTransferFilter.ALLOW_ALL : filter;
    }

    @Override
    public void updateEntity() {
        if (this.worldObj == null || this.worldObj.isRemote) {
            return;
        }

        boolean active = this.worldObj.isBlockIndirectlyGettingPowered(this.xCoord, this.yCoord, this.zCoord);
        this.mechanicalPowerIndicator = active ? 1 : 0;
        if (!active) {
            return;
        }

        IInventory target = this.findInventoryAt(this.yCoord - 1);
        if (target != null && this.moveFirstAvailableItem(this, target)) {
            return;
        }

        IInventory source = this.findInventoryAt(this.yCoord + 1);
        if (source != null) {
            this.moveFirstAvailableItem(source, this);
        }
    }

    private IInventory findInventoryAt(int y) {
        TileEntity tileEntity = this.worldObj.getBlockTileEntity(this.xCoord, y, this.zCoord);
        if (tileEntity instanceof BrewingInterfaceTileEntity brewingInterface) return brewingInterface.getStand();
        if (tileEntity instanceof IInventory inventory) {
            return inventory;
        }

        AxisAlignedBB bounds = AxisAlignedBB.getAABBPool().getAABB(
                this.xCoord, y, this.zCoord,
                this.xCoord + 1, y + 1, this.zCoord + 1);
        List carts = this.worldObj.getEntitiesWithinAABB(EntityMinecart.class, bounds);
        for (Object object : carts) {
            if (object instanceof Entity entity
                    && entity.boundingBox.intersectsWith(bounds)
                    && object instanceof IInventory inventory) {
                return inventory;
            }
        }
        return null;
    }

    private boolean moveFirstAvailableItem(IInventory source, IInventory target) {
        int sourceLimit = source instanceof HopperTileEntity ? 18 : source instanceof CisternInterfaceTileEntity
                ? CisternInterfaceTileEntity.OUTPUT_SLOTS : source.getSizeInventory();
        int targetLimit = target instanceof HopperTileEntity ? 18 : target.getSizeInventory();

        for (int sourceSlot = 0; sourceSlot < sourceLimit; ++sourceSlot) {
            ItemStack sourceStack = source.getStackInSlot(sourceSlot);
            if (sourceStack == null || sourceStack.stackSize <= 0
                    || !this.canExtractFrom(source, sourceSlot, sourceStack)
                    || !transferFilter.canTransfer(sourceStack, source, target)) {
                continue;
            }

            ItemStack transferStack = sourceStack.copy();
            transferStack.stackSize = 1;
            if (!this.insertSingleItem(target, transferStack, targetLimit)) {
                continue;
            }

            source.decrStackSize(sourceSlot, 1);
            source.onInventoryChanged();
            target.onInventoryChanged();
            this.worldObj.playAuxSFX(2231, this.xCoord, this.yCoord, this.zCoord, 0);
            return true;
        }
        return false;
    }

    private boolean canExtractFrom(IInventory source, int sourceSlot, ItemStack stack) {
        if (source instanceof com.itlesports.nightmaremode.expansion.IndustrialPorts ports) {
            return ports.canExtractItem(sourceSlot, stack, 0);
        }
        if (source instanceof CompoundBrewingAccess stand) {
            return stand.nm$isFinishedOutput(sourceSlot);
        }
        if (source instanceof TileEntityHammerAnvil anvil && !anvil.canExtractItem(sourceSlot, stack, 0)) return false;
        return !(source instanceof TerrainExtractorTileEntity)
                || sourceSlot == 2
                || stack.itemID == Item.bucketWater.itemID;
    }

    private boolean insertSingleItem(IInventory target, ItemStack transferStack, int targetLimit) {
        if (target instanceof HopperTileEntity hopper && !WorkshopFilter.accepts(hopper, transferStack)) return false;
        if (target instanceof com.itlesports.nightmaremode.expansion.IndustrialPorts ports) {
            return com.itlesports.nightmaremode.expansion.IndustrialPorts.insert(ports, 1, transferStack, 1) == 1;
        }
        for (int targetSlot = 0; targetSlot < targetLimit; ++targetSlot) {
            ItemStack targetStack = target.getStackInSlot(targetSlot);
            if (targetStack != null
                    && targetStack.isItemEqual(transferStack)
                    && ItemStack.areItemStackTagsEqual(targetStack, transferStack)
                    && targetStack.stackSize < Math.min(targetStack.getMaxStackSize(), target.getInventoryStackLimit())
                    && this.canInsertInto(target, targetSlot, transferStack)) {
                ++targetStack.stackSize;
                return true;
            }
        }

        for (int targetSlot = 0; targetSlot < targetLimit; ++targetSlot) {
            if (target.getStackInSlot(targetSlot) == null
                    && this.canInsertInto(target, targetSlot, transferStack)) {
                target.setInventorySlotContents(targetSlot, transferStack);
                return true;
            }
        }
        return false;
    }

    private boolean canInsertInto(IInventory target, int slot, ItemStack stack) {
        if (target instanceof CompoundBrewingAccess stand) {
            if (!target.isItemValidForSlot(slot, stack)) return false;
            if (slot == 4) return true;
            if (slot < 3 && target.getStackInSlot(slot) != null) return false;
            return BrewingStandRecipeManager.instance.canRouteToSlot(target, stand.nm$getCompound(), slot, stack);
        }
        return target.isItemValidForSlot(slot, stack)
                && (!(target instanceof TileEntityHammerAnvil anvil) || anvil.canInsertItem(slot, stack, 1));
    }

    @Override
    public boolean canCurrentFilterProcessItem(ItemStack itemStack) {
        return WorkshopFilter.accepts(this, itemStack);
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return slot == 18 ? stack != null && stack.getItem() instanceof WorkshopFilter
                : slot >= 0 && slot < 18 && WorkshopFilter.accepts(this, stack);
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        if (slot == 18 && stack != null && !(stack.getItem() instanceof WorkshopFilter)) {
            return;
        }
        super.setInventorySlotContents(slot, stack);
    }
}
