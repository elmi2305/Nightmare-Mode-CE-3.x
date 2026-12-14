package com.itlesports.nightmaremode.block.tileEntities;

import com.itlesports.nightmaremode.expansion.IndustrialPorts;
import net.minecraft.src.*;

public abstract class IndustrialTile extends TileEntity implements IndustrialPorts {
    protected static final int[] NONE = {}, FIRST = {0}, SECOND = {1};
    protected final ItemStack[] inventory;
    private final String name;

    protected IndustrialTile(String name, int size) {
        this.name = "tile.ifhy" + name + ".name";
        inventory = new ItemStack[size];
    }

    public abstract boolean use(EntityPlayer player);

    protected boolean feed(EntityPlayer player, int max) {
        int accepted = IndustrialPorts.insert(this, 2, player.getCurrentEquippedItem(), max);
        if (accepted <= 0) return false;
        if (!player.capabilities.isCreativeMode) player.inventory.decrStackSize(player.inventory.currentItem, accepted);
        return true;
    }

    protected boolean collect(EntityPlayer player, int slot) {
        ItemStack stack = getStackInSlotOnClosing(slot);
        if (stack == null) return false;
        if (!player.inventory.addItemStackToInventory(stack) && stack.stackSize > 0) player.dropPlayerItem(stack);
        return true;
    }

    protected void message(EntityPlayer player, String line) {
        player.sendChatToPlayer(new ChatMessageComponent().addText(line));
    }

    protected void active(boolean on) {
        int meta = worldObj.getBlockMetadata(xCoord, yCoord, zCoord);
        int updated = on ? meta | 8 : meta & 7;
        if (meta != updated) worldObj.setBlockMetadataWithNotify(xCoord, yCoord, zCoord, updated, 3);
    }

    public void release() {
        if (worldObj == null || worldObj.isRemote) return;
        for (int i = 0; i < inventory.length; i++) {
            ItemStack stack = getStackInSlotOnClosing(i);
            if (stack != null) worldObj.spawnEntityInWorld(new EntityItem(worldObj, xCoord+.5, yCoord+.5, zCoord+.5, stack));
        }
    }

    @Override public int getSizeInventory() { return inventory.length; }
    @Override public int getInventoryStackLimit() { return 64; }
    @Override public String getInvName() { return name; }
    @Override public boolean isInvNameLocalized() { return true; }
    @Override public void openChest() {}
    @Override public void closeChest() {}
    @Override public boolean isUseableByPlayer(EntityPlayer player) { return false; }
    @Override public ItemStack getStackInSlot(int i) { return inventory[i]; }
    @Override public void setInventorySlotContents(int i, ItemStack stack) {
        inventory[i] = stack;
        onInventoryChanged();
    }
    @Override public ItemStack getStackInSlotOnClosing(int i) {
        ItemStack old = inventory[i];
        if (old != null) setInventorySlotContents(i, null);
        return old;
    }
    @Override public ItemStack decrStackSize(int slot, int count) {
        ItemStack stack = inventory[slot];
        if (stack == null || count <= 0) return null;
        if (count >= stack.stackSize) return getStackInSlotOnClosing(slot);
        ItemStack taken = stack.splitStack(count);
        onInventoryChanged();
        return taken;
    }
    @Override public int[] getSlotsForFace(int side) { return side == 0 ? NONE : FIRST; }
    @Override public boolean isItemValidForSlot(int slot, ItemStack stack) { return false; }
    @Override public boolean canInsertItem(int slot, ItemStack stack, int face) {
        return face != 0 && isItemValidForSlot(slot, stack);
    }
    @Override public boolean canExtractItem(int slot, ItemStack stack, int face) { return false; }
    @Override public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        for (int i=0; i<inventory.length; i++)
            if (inventory[i] != null) tag.setCompoundTag("Bin" + i, inventory[i].writeToNBT(new NBTTagCompound()));
    }
    @Override public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        for (int i=0; i<inventory.length; i++)
            inventory[i] = tag.hasKey("Bin" + i) ? ItemStack.loadItemStackFromNBT(tag.getCompoundTag("Bin" + i)) : null;
    }
}
