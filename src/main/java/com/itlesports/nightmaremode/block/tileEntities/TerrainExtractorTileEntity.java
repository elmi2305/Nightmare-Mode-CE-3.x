package com.itlesports.nightmaremode.block.tileEntities;

import com.itlesports.nightmaremode.agriculture.ChunkAttribute;
import com.itlesports.nightmaremode.agriculture.ChunkAttributeManager;
import com.itlesports.nightmaremode.agriculture.ChunkAttributes;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.skill.NMSkillNodes;
import com.itlesports.nightmaremode.skill.SkillHandler;
import com.itlesports.nightmaremode.skill.SkillNode;
import net.minecraft.src.*;

public class TerrainExtractorTileEntity extends TileEntity implements com.itlesports.nightmaremode.expansion.IndustrialPorts {
    public static final int PROCESS_TICKS = 600;
    private static final float ATTRIBUTE_DRAIN_PER_SECOND = 0.008F;
    private final ItemStack[] inventory = new ItemStack[3];
    private int fuelTicks;
    private int processTicks;
    private int fieldMilli;
    private int fieldType;
    private boolean clientDeep;
    private int quarters;
    public void setDeep(boolean value) { clientDeep=value; }
    public boolean deep() {
        return worldObj == null ? clientDeep
                : getBlockType() instanceof com.itlesports.nightmaremode.block.blocks.DeepCoreExtractorBlock;
    }
    private void advanceDeep(ChunkAttribute attribute, ChunkAttributes fields) {
        if (!com.itlesports.nightmaremode.block.NMBlocks.deepCoreExtractor.isInputtingMechanicalPower(
                worldObj,xCoord,yCoord,zCoord)) return;
        int duration=com.itlesports.nightmaremode.util.EasyBalance.processingTicks(PROCESS_TICKS);
        float cost=(duration/20)*ATTRIBUTE_DRAIN_PER_SECOND*.70F;
        if (fields.get(attribute)<cost) return;
        // Seven quarter-ticks of work; carry the excess so four cycles never accumulate rounding drift.
        quarters+=7;
        processTicks+=quarters/4;
        quarters%=4;
        if (processTicks>=duration) {
            processTicks-=duration;
            fields.consume(attribute,cost);
            this.fieldMilli=Math.round(fields.get(attribute)*1000F);
            produce(attribute);
        }
        if (worldObj.getTotalWorldTime()%20L==0) onInventoryChanged();
    }

    @Override
    public void updateEntity() {
        if (this.worldObj == null || this.worldObj.isRemote) return;
        ChunkAttribute attribute = this.getAttribute();
        SkillNode progression = requiredSkill(this.worldObj.getBlockMetadata(this.xCoord, this.yCoord, this.zCoord) % 5);
        if (progression != null && !SkillHandler.isWorldUnlocked(this.worldObj, progression)) return;
        ChunkAttributes fields = ChunkAttributeManager.get(this.worldObj, this.xCoord, this.zCoord);
        this.fieldMilli = Math.round(fields.get(attribute) * 1000.0F);
        if (!this.hasValidSubstrate() || fields.get(attribute) < ATTRIBUTE_DRAIN_PER_SECOND || !this.canOutput(attribute)) {
            this.processTicks = 0;
            return;
        }
        if (deep()) {
            advanceDeep(attribute,fields);
            return;
        }
        if (this.fuelTicks <= 0 && !this.consumeFuel()) {
            this.processTicks = 0;
            return;
        }
        --this.fuelTicks;
        ++this.processTicks;
        if (this.processTicks % 20 == 0) {
            fields.consume(attribute, ATTRIBUTE_DRAIN_PER_SECOND);
            this.worldObj.getChunkFromChunkCoords(this.xCoord >> 4, this.zCoord >> 4).setChunkModified();
            this.fieldMilli = Math.round(fields.get(attribute) * 1000.0F);
        }
        if (this.processTicks >= com.itlesports.nightmaremode.util.EasyBalance.processingTicks(PROCESS_TICKS)) {
            this.processTicks = 0;
            this.produce(attribute);
        }
    }

    public static SkillNode requiredSkill(int type) {
        return type == 1 ? NMSkillNodes.BRING_NITROGEN_CRYSTAL_16 : null;
    }

    private boolean hasValidSubstrate() {
        for (int depth = 1; depth <= 3; ++depth) {
            int id = this.worldObj.getBlockId(this.xCoord, this.yCoord - depth, this.zCoord);
            if (id != Block.dirt.blockID && id != Block.grass.blockID && id != Block.sand.blockID
                    && id != Block.gravel.blockID) return false;
        }
        return true;
    }

    private ChunkAttribute getAttribute() {
        return switch (this.worldObj.getBlockMetadata(this.xCoord, this.yCoord, this.zCoord) % 5) {
            case 0 -> ChunkAttribute.POTASSIUM;
            case 1 -> ChunkAttribute.NITROGEN;
            case 2 -> ChunkAttribute.MOISTURE;
            case 3 -> ChunkAttribute.POROSITY;
            default -> ChunkAttribute.ACIDITY;
        };
    }

    private ItemStack getResult(ChunkAttribute attribute) {
        return switch (attribute) {
            case POTASSIUM -> new ItemStack(NMItems.potassiumCrystal);
            case NITROGEN -> new ItemStack(NMItems.nitrogenCrystal);
            case MOISTURE -> new ItemStack(Item.bucketWater);
            case POROSITY -> new ItemStack(NMItems.porosityAggregate);
            case ACIDITY -> new ItemStack(NMItems.acidCrystal);
        };
    }

    private boolean canOutput(ChunkAttribute attribute) {
        if (attribute == ChunkAttribute.MOISTURE
                && (this.inventory[1] == null || this.inventory[1].itemID != Item.bucketEmpty.itemID)) return false;
        ItemStack result = this.getResult(attribute);
        ItemStack output = this.inventory[2];
        return output == null || output.isItemEqual(result)
                && output.stackSize + result.stackSize <= Math.min(output.getMaxStackSize(), this.getInventoryStackLimit());
    }

    private void produce(ChunkAttribute attribute) {
        if (attribute == ChunkAttribute.MOISTURE && --this.inventory[1].stackSize <= 0) this.inventory[1] = null;
        ItemStack result = this.getResult(attribute);
        if (this.inventory[2] == null) this.inventory[2] = result;
        else this.inventory[2].stackSize += result.stackSize;
        this.onInventoryChanged();
    }

    private boolean consumeFuel() {
        ItemStack fuel = this.inventory[0];
        if (fuel == null || fuel.itemID != Item.coal.itemID) return false;
        if (--fuel.stackSize <= 0) this.inventory[0] = null;
        this.fuelTicks = com.itlesports.nightmaremode.world.BalanceProfile.isEasy() ? 3200 : 1600;
        this.onInventoryChanged();
        return true;
    }

    public int getFuelTicks() { return this.fuelTicks; }
    public int getProcessTicks() { return this.processTicks; }
    public int getFieldMilli() { return this.fieldMilli; }
    public float getMonitoredValue() {
        return ChunkAttributeManager.get(this.worldObj, this.xCoord, this.zCoord).get(this.getAttribute());
    }
    public void setFuelTicks(int value) { this.fuelTicks = value; }
    public void setProcessTicks(int value) { this.processTicks = value; }
    public void setFieldMilli(int value) { this.fieldMilli = value; }
    public int getFieldType() {
        return this.worldObj == null ? this.fieldType : this.worldObj.getBlockMetadata(this.xCoord, this.yCoord, this.zCoord) % 5;
    }
    public void setFieldType(int value) { this.fieldType = value; }
    public String getFieldName() {
        return com.itlesports.nightmaremode.block.blocks.BlockTerrainExtractor.TYPES[this.getFieldType()];
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger("FuelTicks", this.fuelTicks);
        tag.setInteger("QuarterTicks", quarters);
        tag.setInteger("ProcessTicks", this.processTicks);
        NBTTagList items = new NBTTagList();
        for (int slot = 0; slot < this.inventory.length; ++slot) {
            if (this.inventory[slot] == null) continue;
            NBTTagCompound item = new NBTTagCompound();
            item.setByte("Slot", (byte)slot);
            this.inventory[slot].writeToNBT(item);
            items.appendTag(item);
        }
        tag.setTag("Items", items);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.fuelTicks = tag.getInteger("FuelTicks");
        quarters=MathHelper.clamp_int(tag.getInteger("QuarterTicks"),0,3);
        this.processTicks = tag.getInteger("ProcessTicks");
        NBTTagList items = tag.getTagList("Items");
        for (int i = 0; i < items.tagCount(); ++i) {
            NBTTagCompound item = (NBTTagCompound)items.tagAt(i);
            int slot = item.getByte("Slot") & 255;
            if (slot < this.inventory.length) this.inventory[slot] = ItemStack.loadItemStackFromNBT(item);
        }
    }

    @Override public int getSizeInventory() { return this.inventory.length; }
    @Override public ItemStack getStackInSlot(int slot) { return this.inventory[slot]; }
    @Override public ItemStack decrStackSize(int slot, int count) {
        ItemStack stack = this.inventory[slot];
        if (stack == null) return null;
        if (stack.stackSize <= count) { this.inventory[slot] = null; return stack; }
        ItemStack result = stack.splitStack(count);
        if (stack.stackSize <= 0) this.inventory[slot] = null;
        return result;
    }
    @Override public ItemStack getStackInSlotOnClosing(int slot) { ItemStack stack = this.inventory[slot]; this.inventory[slot] = null; return stack; }
    @Override public void setInventorySlotContents(int slot, ItemStack stack) {
        this.inventory[slot] = stack;
        if (stack != null && stack.stackSize > this.getInventoryStackLimit()) stack.stackSize = this.getInventoryStackLimit();
        this.onInventoryChanged();
    }
    @Override public String getInvName() { return "container.ifhyTerrainExtractor"; }
    @Override public boolean isInvNameLocalized() { return true; }
    @Override public int getInventoryStackLimit() { return 64; }
    @Override public boolean isUseableByPlayer(EntityPlayer player) {
        return this.worldObj == null || this.worldObj.getBlockTileEntity(this.xCoord, this.yCoord, this.zCoord) == this
                && player.getDistanceSq(this.xCoord + 0.5D, this.yCoord + 0.5D, this.zCoord + 0.5D) <= 64.0D;
    }
    @Override public void openChest() {}
    @Override public void closeChest() {}
    @Override public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return slot == 0 && !deep() && stack != null && stack.itemID == Item.coal.itemID
                || slot == 1 && stack != null && stack.itemID == Item.bucketEmpty.itemID;
    }
    @Override public int[] getSlotsForFace(int side) {
        return side==1 ? new int[]{0,1} : side==0 ? new int[]{2} : new int[]{0,1,2};
    }
    @Override public boolean canInsertItem(int slot, ItemStack stack, int face) {
        return face!=0 && isItemValidForSlot(slot,stack) && (slot!=1 || getFieldType()==2);
    }
    @Override public boolean canExtractItem(int slot, ItemStack stack, int face) {
        return face!=1 && slot==2;
    }
}
