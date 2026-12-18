package com.itlesports.nightmaremode.block.tileEntities;

import com.itlesports.nightmaremode.block.blocks.BlockSolarCabinet;
import com.itlesports.nightmaremode.expansion.IndustrialPorts;
import com.itlesports.nightmaremode.item.NMItems;
import net.minecraft.src.*;

public final class SolarCabinetTileEntity extends TileEntity implements IndustrialPorts {
    public static final int MAX_BATCH = 4;
    public static final int SECONDS = 60;
    public static final int DIAMOND_SECONDS = 40;

    public boolean isDiamond() {
        return this.worldObj != null && this.getBlockType() instanceof BlockSolarCabinet cab && cab.diamond;
    }

    public int secondsRequired() {
        return this.isDiamond() ? DIAMOND_SECONDS : SECONDS;
    }

    private static final int[] INPUT = {0};
    private static final int[] OUTPUT = {1};
    private static final int[] NONE = {};

    private final ItemStack[] slots = new ItemStack[2];
    private int inputId = -1;
    private int batch;
    private int credited;
    private long lastCreditTick = Long.MIN_VALUE;

    public int batch() {
        return this.batch;
    }

    public int credited() {
        return this.credited;
    }

    public static Item findDryOutput(ItemStack stack) {
        if (stack == null || stack.stackSize <= 0 || stack.getItemDamage() != 0 || stack.hasTagCompound()) return null;
        if (stack.itemID == NMItems.washedHemp.itemID) return NMItems.driedHemp;
        if (stack.itemID == NMItems.plantFiber.itemID) return NMItems.driedPlantFiber;
        if (stack.itemID == NMItems.wetFusedPlantSheet.itemID) return NMItems.plantSheet;
        return null;
    }

    public boolean isWorkingNow() {
        if (this.worldObj == null) return false;
        if (!this.isDiamond()) {
            if (this.worldObj.provider.dimensionId != 0) return false;
            if (!this.worldObj.isDaytime() || this.worldObj.isRaining() || this.worldObj.isThundering()) return false;
            if (this.yCoord < 255 && !this.worldObj.canBlockSeeTheSky(this.xCoord, this.yCoord + 1, this.zCoord)) return false;
        }
        return BlockSolarCabinet.isAxlePowered(this.worldObj, this.xCoord, this.yCoord, this.zCoord);
    }

    @Override
    public void updateEntity() {
        if (this.worldObj == null || this.worldObj.isRemote || this.slots[0] == null) return;
        long tick = this.worldObj.getTotalWorldTime();
        if (tick == this.lastCreditTick || Math.floorMod(tick + 31L * this.xCoord + this.zCoord, 20L) != 0) return;

        Item outputItem = findDryOutput(this.slots[0]);
        if (outputItem == null) {
            this.resetIfInvalid();
            return;
        }
        if (this.batch != 0 && (this.inputId != this.slots[0].itemID || this.slots[0].stackSize < this.batch)) {
            this.reset();
        }
        if (!this.isWorkingNow()) return;

        int room = this.outputRoom(outputItem);
        if (room == 0 || room < this.batch) return;
        if (this.batch == 0) {
            this.batch = Math.min(MAX_BATCH, Math.min(room, this.slots[0].stackSize));
            this.inputId = this.slots[0].itemID;
        }

        this.lastCreditTick = tick;
        if (++this.credited >= this.secondsRequired()) {
            int produced = this.batch;
            this.slots[0].stackSize -= produced;
            if (this.slots[0].stackSize <= 0) this.slots[0] = null;
            if (this.slots[1] == null) this.slots[1] = new ItemStack(outputItem, produced);
            else this.slots[1].stackSize += produced;
            this.reset();
        }
        this.onInventoryChanged();
    }

    private int outputRoom(Item outputItem) {
        ItemStack out = this.slots[1];
        int limit = Math.min(this.getInventoryStackLimit(), outputItem.getItemStackLimit());
        if (out == null) return limit;
        if (out.itemID != outputItem.itemID || out.getItemDamage() != 0 || out.hasTagCompound()) return 0;
        return Math.max(0, limit - out.stackSize);
    }

    private void reset() {
        this.batch = 0;
        this.credited = 0;
        this.inputId = -1;
    }

    private void resetIfInvalid() {
        if (this.batch > 0 && (findDryOutput(this.slots[0]) == null
                || this.slots[0].itemID != this.inputId || this.slots[0].stackSize < this.batch)) {
            this.reset();
            this.onInventoryChanged();
        }
    }

    public int insertFrom(ItemStack held) {
        if (findDryOutput(held) == null) return 0;
        ItemStack in = this.slots[0];
        if (in != null && (in.itemID != held.itemID || in.getItemDamage() != 0 || in.hasTagCompound())) return 0;
        int limit = Math.min(this.getInventoryStackLimit(), held.getMaxStackSize());
        int moved = Math.min(held.stackSize, Math.max(0, limit - (in == null ? 0 : in.stackSize)));
        if (moved <= 0) return 0;
        if (in == null) this.slots[0] = held.splitStack(moved);
        else {
            in.stackSize += moved;
            held.stackSize -= moved;
        }
        this.onInventoryChanged();
        return moved;
    }

    public boolean takeTo(EntityPlayer player, int slot) {
        ItemStack stored = this.getStackInSlot(slot);
        if (stored == null) return false;
        if (player.capabilities.isCreativeMode && player.inventory.getFirstEmptyStack() < 0) return false;
        ItemStack transfer = stored.copy();
        player.inventory.addItemStackToInventory(transfer);
        int moved = stored.stackSize - transfer.stackSize;
        if (moved <= 0) return false;
        this.decrStackSize(slot, moved);
        player.inventory.onInventoryChanged();
        return true;
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setInteger("TrayInput", this.inputId);
        nbt.setInteger("TrayCount", this.batch);
        nbt.setInteger("DrySeconds", this.credited);
        nbt.setLong("LastDryPulse", this.lastCreditTick);
        for (int i = 0; i < 2; i++) {
            if (this.slots[i] != null) nbt.setCompoundTag("Slot" + i, this.slots[i].writeToNBT(new NBTTagCompound()));
            else nbt.removeTag("Slot" + i);
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        this.lastCreditTick = nbt.getTag("LastDryPulse") instanceof NBTTagLong ? nbt.getLong("LastDryPulse") : Long.MIN_VALUE;
        for (int i = 0; i < 2; i++) {
            String key = "Slot" + i;
            this.slots[i] = nbt.getTag(key) instanceof NBTTagCompound tag ? ItemStack.loadItemStackFromNBT(tag) : null;
            if (this.slots[i] != null) {
                this.slots[i].stackSize = Math.min(this.slots[i].stackSize,
                        Math.min(this.getInventoryStackLimit(), this.slots[i].getMaxStackSize()));
                if (this.slots[i].stackSize <= 0) this.slots[i] = null;
            }
        }
        this.reset();
        if (!(nbt.getTag("TrayCount") instanceof NBTTagInt) || !(nbt.getTag("DrySeconds") instanceof NBTTagInt)
                || !(nbt.getTag("TrayInput") instanceof NBTTagInt)) return;
        int count = nbt.getInteger("TrayCount");
        int elapsed = nbt.getInteger("DrySeconds");
        if (count >= 1 && count <= MAX_BATCH && elapsed >= 1 && elapsed < SECONDS
                && findDryOutput(this.slots[0]) != null
                && this.slots[0].itemID == nbt.getInteger("TrayInput") && this.slots[0].stackSize >= count) {
            this.batch = count;
            this.credited = elapsed;
            this.inputId = this.slots[0].itemID;
        }
    }

    @Override public int getSizeInventory() { return this.slots.length; }
    @Override public ItemStack getStackInSlot(int slot) { return slot >= 0 && slot < 2 ? this.slots[slot] : null; }

    @Override
    public ItemStack decrStackSize(int slot, int count) {
        ItemStack stack = this.getStackInSlot(slot);
        if (stack == null || count <= 0) return null;
        ItemStack result = stack.splitStack(Math.min(count, stack.stackSize));
        if (stack.stackSize <= 0) this.slots[slot] = null;
        if (slot == 0) this.resetIfInvalid();
        this.onInventoryChanged();
        return result;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        ItemStack stack = this.getStackInSlot(slot);
        return stack == null ? null : this.decrStackSize(slot, stack.stackSize);
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        if (slot < 0 || slot >= 2) return;
        if (stack != null) {
            stack.stackSize = Math.min(stack.stackSize, Math.min(this.getInventoryStackLimit(), stack.getMaxStackSize()));
            if (stack.stackSize <= 0) stack = null;
        }
        this.slots[slot] = stack;
        if (slot == 0) this.resetIfInvalid();
        this.onInventoryChanged();
    }

    @Override public String getInvName() { return "tile.ifhySolarCabinet.name"; }
    @Override public boolean isInvNameLocalized() { return false; }
    @Override public int getInventoryStackLimit() { return 64; }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return this.worldObj != null && this.worldObj.getBlockTileEntity(this.xCoord, this.yCoord, this.zCoord) == this
                && player.getDistanceSq(this.xCoord + 0.5D, this.yCoord + 0.5D, this.zCoord + 0.5D) <= 64.0D;
    }

    @Override public void openChest() {}
    @Override public void closeChest() {}
    @Override public boolean isItemValidForSlot(int slot, ItemStack stack) { return slot == 0 && findDryOutput(stack) != null; }
    @Override public int[] getSlotsForFace(int side) { return side == 0 ? OUTPUT : side >= 1 && side <= 5 ? INPUT : NONE; }
    @Override public boolean canInsertItem(int slot, ItemStack stack, int side) { return side >= 1 && side <= 5 && this.isItemValidForSlot(slot, stack); }
    @Override public boolean canExtractItem(int slot, ItemStack stack, int side) { return side == 0 && slot == 1 && stack != null; }
}
