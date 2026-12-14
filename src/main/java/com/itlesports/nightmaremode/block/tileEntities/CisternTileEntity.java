package com.itlesports.nightmaremode.block.tileEntities;

import btw.block.BTWBlocks;
import btw.block.blocks.CampfireBlock;
import api.block.TileEntityDataPacketHandler;
import api.item.items.FireStarterItem;
import api.item.items.ToolItem;
import api.item.util.ItemUtils;
import com.itlesports.nightmaremode.crafting.manager.CisternRecipeManager;
import com.itlesports.nightmaremode.crafting.recipe.types.CisternRecipe;
import com.itlesports.nightmaremode.crafting.recipe.types.CisternCompoundRecipe;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.util.MachineSpeedBonuses;
import com.itlesports.nightmaremode.util.interfaces.MachineSpeedAccess;
import net.minecraft.src.*;

import java.util.List;

public class CisternTileEntity extends TileEntity implements IInventory, TileEntityDataPacketHandler {
    public static final int FLUID_ANY = -1;
    public static final int FLUID_EMPTY = 0;
    public static final int FLUID_WATER = 1;
    public static final int FLUID_BRINE = 2;
    public static final int FLUID_SLURRY = 3;
    public static final int FLUID_ACIDIC_WASH = 4;
    public static final int FLUID_LAVA = 5;

    public static final int FIRST_INPUT_SLOT = 0;
    public static final int LAST_INPUT_SLOT = 8;
    public static final int FIRST_OUTPUT_SLOT = 9;
    public static final int LAST_OUTPUT_SLOT = 12;
    private static final int SLOT_COUNT = 13;
    private static final int INVENTORY_VERSION = 2;

    private final ItemStack[] contents = new ItemStack[SLOT_COUNT];
    private int fluid = FLUID_EMPTY;
    private int heatLevel;
    private int heatReserve;
    private int fractionalWork;
    private int processingTime;
    private int stirProgress;
    private int ticksExisted;
    private long lastAutomaticStirTick = Long.MIN_VALUE;

    private CisternRecipe currentRecipe;
    private String waitingCompound = "";
    private String activeCompound = "";

    @Override
    public void updateEntity() {
        if (this.worldObj == null || this.worldObj.isRemote) {
            return;
        }
        this.ticksExisted++;
        this.absorbFluidAbove();
        this.absorbItemEntitiesAbove();
        if(this.stirProgress > 0 && this.ticksExisted % 64 == 0){
            this.stirProgress--;
        }
        int heat = this.calculateHeatLevel();
        if (this.getBlockType() instanceof com.itlesports.nightmaremode.block.blocks.AlloyCisternBlock alloy) {
            if (heat >= this.heatLevel) this.heatReserve = alloy.tier.heatReserveTicks;
            else if (this.heatReserve > 0) {
                --this.heatReserve;
                heat = this.heatLevel;
            }
        }
        this.heatLevel = heat;
        if (this.tickChemistry()) return;
        CisternRecipe recipe = CisternRecipeManager.instance.getMatchingRecipe(
                this.contents,
                this.fluid,
                this.heatLevel,
                this.stirProgress,
                this.worldObj);
        if (recipe == null || !this.canAcceptOutputs(recipe)) {
            this.currentRecipe = null;
            this.processingTime = 0;
            this.syncState();
            return;
        }

        if (this.currentRecipe != recipe) {
            this.currentRecipe = recipe;
            this.processingTime = 0;
        }

        this.advanceProcessing();
        if (this.worldObj.rand.nextFloat() < MachineSpeedBonuses.get(this)) {
            ++this.processingTime;
        }

        if (this.processingTime >= recipe.getDuration()) {
            this.finishRecipe(recipe);
        }

        if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
            this.syncState();
        }
    }

    private boolean tickChemistry() {
        if (this.currentRecipe != null
                && !(this.currentRecipe instanceof CisternCompoundRecipe) && this.processingTime > 0) return false;
        CisternCompoundRecipe recipe = CisternRecipeManager.instance.getMatchingCompound(
                this.contents, this.fluid, this.worldObj, this.activeCompound, this.waitingCompound.isEmpty());
        if (recipe == null) {
            if (this.isChemistryRunning()) {
                this.activeCompound = "";
                this.currentRecipe = null;
                this.processingTime = 0;
            }
            return false;
        }
        if (this.heatLevel < recipe.getRequiredHeat() || this.stirProgress < recipe.getRequiredStir()) {
            return this.isChemistryRunning();
        }
        if (!this.isChemistryRunning()) {
            if (!recipe.producesCompound() && !this.canAcceptOutputs(recipe)) return false;
            this.processingTime = 0;
        }
        this.activeCompound = recipe.id();
        this.currentRecipe = recipe;
        int duration = recipe.getDuration();
        if (this.processingTime < duration) this.advanceProcessing();
        if (this.processingTime >= duration && (recipe.producesCompound() || this.canAcceptOutputs(recipe))) {
            this.activeCompound = "";
            if (recipe.producesCompound()) this.waitingCompound = recipe.compound();
            this.finishRecipe(recipe);
        } else if (this.ticksExisted % 20 == 0) {
            this.onInventoryChanged();
        }
        return true;
    }

    public String getWaitingCompound() { return this.waitingCompound; }
    public boolean isChemistryRunning() { return !this.activeCompound.isEmpty(); }

    public boolean clearWaitingCompound() {
        if (this.waitingCompound.isEmpty()) return false;
        this.waitingCompound = "";
        this.onInventoryChanged();
        return true;
    }

    public boolean addFluid(int fluid) {
        if (this.isChemistryRunning() || this.fluid != FLUID_EMPTY && this.fluid != fluid) {
            return false;
        }
        this.fluid = fluid;
        this.processingTime = 0;
        this.syncState();
        return true;
    }

    private void absorbFluidAbove() {
        if (this.fluid != FLUID_EMPTY) return;
        Material material = this.worldObj.getBlockMaterial(this.xCoord, this.yCoord + 1, this.zCoord);
        int dimension = this.worldObj.provider.dimensionId;
        boolean hardmode = com.itlesports.nightmaremode.util.NMUtils.getWorldProgress()
                > com.itlesports.nightmaremode.util.NMFields.PREHARDMODE;
        if (material == Material.water && dimension == 0) {
            this.addFluid(FLUID_WATER);
        } else if (material == Material.lava && (dimension == -1 || dimension == 0 && hardmode)) {
            this.addFluid(FLUID_LAVA);
        }
    }

    public int drainFluid() {
        int drained = this.fluid;
        this.fluid = FLUID_EMPTY;
        this.processingTime = 0;
        this.syncState();
        return drained;
    }

    public void stir(EntityPlayer p) {
        this.stirProgress = Math.min(this.stirProgress + 1, 255);
        p.addExhaustion(0.3f);
        this.syncState();
    }

    /** Adds one machine stir, with no player exhaustion or splash effects. */
    public boolean stirAutomatically() {
        if (this.worldObj == null || this.worldObj.isRemote || this.stirProgress >= 255) {
            return false;
        }
        long worldTick = this.worldObj.getTotalWorldTime();
        if (this.lastAutomaticStirTick == worldTick) {
            return false;
        }
        this.lastAutomaticStirTick = worldTick;
        ++this.stirProgress;
        this.syncState();
        return true;
    }

    public boolean insertInput(ItemStack stack) {
        if (!this.isItemValidForSlot(FIRST_INPUT_SLOT, stack)) {
            return false;
        }
        ItemStack one = stack.copy();
        one.stackSize = 1;

        return this.insertInputStack(one) > 0;
    }

    /**
     * inserts as much of the supplied stack as the nine input slots can hold.
     * the source stack is never mutated; callers can use the returned amount to
     * preserve a partially accepted EntityItem stack.
     */
    private int insertInputStack(ItemStack stack) {
        if (!this.isItemValidForSlot(FIRST_INPUT_SLOT, stack)) {
            return 0;
        }

        ItemStack remaining = stack.copy();
        int inserted = 0;

        for (int i = FIRST_INPUT_SLOT; i <= LAST_INPUT_SLOT; ++i) {
            ItemStack input = this.contents[i];
            if (input != null && input.isItemEqual(remaining) && ItemStack.areItemStackTagsEqual(input, remaining)) {
                int maxStackSize = Math.min(this.getInventoryStackLimit(), input.getMaxStackSize());
                int amount = Math.min(remaining.stackSize, maxStackSize - input.stackSize);
                if (amount > 0) {
                    input.stackSize += amount;
                    remaining.stackSize -= amount;
                    inserted += amount;
                }
            }
        }

        for (int i = FIRST_INPUT_SLOT; i <= LAST_INPUT_SLOT && remaining.stackSize > 0; ++i) {
            if (this.contents[i] == null) {
                int amount = Math.min(remaining.stackSize, Math.min(this.getInventoryStackLimit(), remaining.getMaxStackSize()));
                ItemStack input = remaining.copy();
                input.stackSize = amount;
                this.contents[i] = input;
                remaining.stackSize -= amount;
                inserted += amount;
            }
        }

        if (inserted > 0) {
            if (!this.isChemistryRunning() && stack.getItem() != NMItems.brewPowder
                    && stack.getItem() != com.itlesports.nightmaremode.agriculture.JourneyFlower.WHITEBELL.flower) {
                this.processingTime = 0;
            }
            this.onInventoryChanged();
        }
        return inserted;
    }

    public void ejectInputsAbove() {
        boolean changed = false;
        for (int slot = FIRST_INPUT_SLOT; slot <= LAST_INPUT_SLOT; ++slot) {
            ItemStack stack = this.contents[slot];
            if (stack == null) {
                continue;
            }
            ItemUtils.ejectStackFromBlockTowardsFacing(
                    this.worldObj, this.xCoord, this.yCoord, this.zCoord, stack.copy(), 1);
            this.contents[slot] = null;
            changed = true;
        }
        if (changed) {
            this.currentRecipe = null;
            this.processingTime = 0;
            this.onInventoryChanged();
        }
    }

    /** Drains the fluid and ejects every input and output through an attached drain. */
    public boolean drainAndEjectContents(int drainX, int drainY, int drainZ) {
        if (this.isChemistryRunning()) return false;
        boolean changed = this.fluid != FLUID_EMPTY;
        this.fluid = FLUID_EMPTY;
        for (int slot = 0; slot < this.contents.length; ++slot) {
            ItemStack stack = this.contents[slot];
            if (stack == null) {
                continue;
            }
            ItemUtils.ejectStackFromBlockTowardsFacing(
                    this.worldObj, drainX, drainY, drainZ, stack.copy(), 0);
            this.contents[slot] = null;
            changed = true;
        }
        if (changed) {
            this.currentRecipe = null;
            this.processingTime = 0;
            this.onInventoryChanged();
        }
        return changed;
    }

    /**
     * matches a hopper's collection zone: items crossing the cistern opening
     * are accepted into input slots only. Full or incompatible stacks remain
     * in the world, allowing dispensers to retry once space becomes available.
     */
    private void absorbItemEntitiesAbove() {
        AxisAlignedBB collectionZone = AxisAlignedBB.getAABBPool().getAABB(
                this.xCoord, this.yCoord + 1.0D, this.zCoord,
                this.xCoord + 1.0D, this.yCoord + 1.05D, this.zCoord + 1.0D);
        List entities = this.worldObj.getEntitiesWithinAABB(EntityItem.class, collectionZone);

        for (Object object : entities) {
            EntityItem itemEntity = (EntityItem) object;
            if (itemEntity.isDead) {
                continue;
            }

            ItemStack entityStack = itemEntity.getEntityItem();
            int inserted = this.insertInputStack(entityStack);
            if (inserted <= 0) {
                continue;
            }

            entityStack.stackSize -= inserted;
            if (entityStack.stackSize <= 0) {
                itemEntity.setDead();
            } else {
                itemEntity.setEntityItemStack(entityStack);
            }
            this.worldObj.playSoundEffect(this.xCoord + 0.5D, this.yCoord + 0.5D, this.zCoord + 0.5D,
                    "random.pop", 0.2F, 1.0F);
        }
    }

    public ItemStack removeFirstOutput() {
        for (int i = FIRST_OUTPUT_SLOT; i <= LAST_OUTPUT_SLOT; ++i) {
            if (this.contents[i] != null) {
                ItemStack stack = this.contents[i];
                this.contents[i] = null;
                this.onInventoryChanged();
                return stack;
            }
        }
        return null;
    }

    public int getFluid() {
        return this.fluid;
    }

    public int getHeatLevel() {
        return this.heatLevel;
    }

    public int getProcessingTime() {
        return this.processingTime;
    }

    public int getStirProgress() {
        return this.stirProgress;
    }

    public int getCurrentRecipeDuration() {
        return this.currentRecipe == null ? 0 : this.currentRecipe.getDuration();
    }

    public boolean hasOutputs() {
        for (int i = FIRST_OUTPUT_SLOT; i <= LAST_OUTPUT_SLOT; ++i) {
            if (this.contents[i] != null) {
                return true;
            }
        }
        return false;
    }

    public static String getFluidDisplayName(int fluid) {
        switch (fluid) {
            case FLUID_WATER:
                return "Water";
            case FLUID_BRINE:
                return "Brine";
            case FLUID_SLURRY:
                return "Slurry";
            case FLUID_ACIDIC_WASH:
                return "Acidic Wash";
            case FLUID_LAVA:
                return "Lava";
            case FLUID_EMPTY:
            default:
                return "Empty";
        }
    }

    public static int getFluidTint(int fluid) {
        switch (fluid) {
            case FLUID_BRINE:
                return 0x9DBD9A;
            case FLUID_SLURRY:
                return 0x7D7564;
            case FLUID_ACIDIC_WASH:
                return 0x96D66B;
            case FLUID_LAVA:
                return 0xFF6600;
            case FLUID_WATER:
            default:
                return 0x3F76E4;
        }
    }

    public float getDrainPollutionFactor() {
        return this.getBlockType() instanceof com.itlesports.nightmaremode.block.blocks.AlloyCisternBlock alloy
                ? alloy.tier.drainPollutionFactor : 1.0F;
    }

    private float getFailureReduction() {
        return this.getBlockType() instanceof com.itlesports.nightmaremode.block.blocks.AlloyCisternBlock alloy
                ? alloy.tier.failureReduction : 0.0F;
    }

    private void advanceProcessing() {
        if (this.processingTime == 0) this.fractionalWork = 0;
        ++this.processingTime;
        if (this.getBlockType() instanceof com.itlesports.nightmaremode.block.blocks.AlloyCisternBlock alloy) {
            this.fractionalWork += alloy.tier.bonusWorkPer20;
            while (this.fractionalWork >= 20) {
                ++this.processingTime;
                this.fractionalWork -= 20;
            }
        }
    }

    private void finishRecipe(CisternRecipe recipe) {
        recipe.consumeInputs(this.contents);
        this.insertOutputs(recipe.getOutputs(this.worldObj.rand, this.getFailureReduction()));
        this.fluid = recipe.consumesFluid() ? FLUID_EMPTY : recipe.getResultingFluid(this.fluid);
        this.processingTime = 0;
        this.currentRecipe = null;
        this.onInventoryChanged();
    }

    private boolean canAcceptOutputs(CisternRecipe recipe) {
        ItemStack[] simulated = new ItemStack[SLOT_COUNT];
        for (int i = 0; i < SLOT_COUNT; ++i) {
            simulated[i] = this.contents[i] == null ? null : this.contents[i].copy();
        }
        return this.insertOutputsInto(simulated, recipe.getPotentialOutputs(), false);
    }

    private void insertOutputs(ItemStack[] outputs) {
        this.insertOutputsInto(this.contents, outputs, true);
    }

    private boolean insertOutputsInto(ItemStack[] target, ItemStack[] outputs, boolean mutate) {
        for (ItemStack output : outputs) {
            ItemStack remaining = output.copy();
            for (int i = FIRST_OUTPUT_SLOT; i <= LAST_OUTPUT_SLOT && remaining.stackSize > 0; ++i) {
                ItemStack stack = target[i];
                if (stack != null && stack.isItemEqual(remaining) && ItemStack.areItemStackTagsEqual(stack, remaining)) {
                    int max = Math.min(this.getInventoryStackLimit(), stack.getMaxStackSize());
                    int move = Math.min(remaining.stackSize, max - stack.stackSize);
                    if (move > 0) {
                        if (mutate) {
                            stack.stackSize += move;
                        } else {
                            target[i].stackSize += move;
                        }
                        remaining.stackSize -= move;
                    }
                }
            }
            for (int i = FIRST_OUTPUT_SLOT; i <= LAST_OUTPUT_SLOT && remaining.stackSize > 0; ++i) {
                if (target[i] == null) {
                    target[i] = remaining.copy();
                    remaining.stackSize = 0;
                }
            }
            if (remaining.stackSize > 0) {
                return false;
            }
        }
        return true;
    }

    private int calculateHeatLevel() {
        int heat = 0;
        for (int x = this.xCoord - 1; x <= this.xCoord + 1; ++x) {
            for (int y = this.yCoord - 1; y <= this.yCoord; ++y) {
                for (int z = this.zCoord - 1; z <= this.zCoord + 1; ++z) {
                    if (x == this.xCoord && y == this.yCoord && z == this.zCoord) {
                        continue;
                    }
                    heat = Math.max(heat, this.getHeatForBlock(x, y, z));
                }
            }
        }
        return heat;
    }

    private int getHeatForBlock(int x, int y, int z) {
        int blockID = this.worldObj.getBlockId(x, y, z);
        if (blockID == BTWBlocks.stokedFire.blockID) {
            return 3;
        }
        if (blockID == Block.lavaStill.blockID || blockID == Block.lavaMoving.blockID) {
            return 3;
        }
        if (blockID == Block.fire.blockID) {
            return 2;
        }
        Block block = Block.blocksList[blockID];
        if (block instanceof CampfireBlock) {
            return ((CampfireBlock) block).fireLevel > 0 ? 1 : 0;
        }
        return 0;
    }

    private void syncState() {
        if (this.worldObj != null && !this.worldObj.isRemote) {
            this.worldObj.setBlockMetadataWithNotify(this.xCoord, this.yCoord, this.zCoord, this.fluid == FLUID_EMPTY && !waitingCompound.isEmpty() ? 3 : Math.min(this.fluid, 3), 2);
            this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
        }
    }

    @Override
    public int getSizeInventory() {
        return SLOT_COUNT;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return this.contents[slot];
    }

    @Override
    public ItemStack decrStackSize(int slot, int count) {
        ItemStack stack = this.contents[slot];
        if (stack == null) {
            return null;
        }
        if (stack.stackSize <= count) {
            this.contents[slot] = null;
            this.onInventoryChanged();
            return stack;
        }
        ItemStack split = stack.splitStack(count);
        if (stack.stackSize <= 0) {
            this.contents[slot] = null;
        }
        this.onInventoryChanged();
        return split;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        ItemStack stack = this.contents[slot];
        this.contents[slot] = null;
        return stack;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        this.contents[slot] = stack;
        if (stack != null && stack.stackSize > this.getInventoryStackLimit()) {
            stack.stackSize = this.getInventoryStackLimit();
        }
        this.onInventoryChanged();
    }

    @Override
    public String getInvName() {
        return "container.cistern";
    }

    @Override
    public boolean isInvNameLocalized() {
        return false;
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return this.worldObj.getBlockTileEntity(this.xCoord, this.yCoord, this.zCoord) == this
                && player.getDistanceSq(this.xCoord + 0.5D, this.yCoord + 0.5D, this.zCoord + 0.5D) <= 64.0D;
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        if (slot < FIRST_INPUT_SLOT || slot > LAST_INPUT_SLOT
                || stack == null || stack.stackSize <= 0) return false;
        if (this.fluid == FLUID_EMPTY && stack.getItem() != NMItems.brewPowder
                && stack.getItem() != com.itlesports.nightmaremode.agriculture.JourneyFlower.WHITEBELL.flower) return false;
        Item item = stack.getItem();
        return item != null && item.getCreativeTab() != CreativeTabs.tabTools
                && !(item instanceof ToolItem || item instanceof ItemTool || item instanceof ItemHoe
                || item instanceof ItemSword || item instanceof ItemBow || item instanceof ItemFishingRod
                || item instanceof ItemShears || item instanceof ItemFlintAndSteel || item instanceof FireStarterItem);
    }

    @Override
    public void openChest() {
    }

    @Override
    public void closeChest() {
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.fluid = tag.getInteger("Fluid");
        this.heatLevel = tag.getInteger("Heat");
        this.processingTime = tag.getInteger("Process");
        this.stirProgress = Math.min(255, Math.max(0, tag.getInteger("Stir")));
        this.currentRecipe = null;
        this.waitingCompound = tag.getString("WaitingCompound");
        this.activeCompound = tag.getString("ActiveCompound");
        for (int i = 0; i < this.contents.length; ++i) {
            this.contents[i] = null;
        }
        NBTTagList list = tag.getTagList("Items");
        int inventoryVersion = tag.hasKey("InventoryVersion") ? tag.getInteger("InventoryVersion") : 1;
        for (int i = 0; i < list.tagCount(); ++i) {
            NBTTagCompound itemTag = (NBTTagCompound) list.tagAt(i);
            int slot = itemTag.getByte("Slot") & 255;
            if (inventoryVersion < INVENTORY_VERSION && slot >= 2 && slot <= 5) {
                slot += 7;
            }
            if (slot < this.contents.length) {
                this.contents[slot] = ItemStack.loadItemStackFromNBT(itemTag);
            }
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger("Fluid", this.fluid);
        tag.setInteger("Heat", this.heatLevel);
        tag.setInteger("Process", this.processingTime);
        tag.setInteger("Stir", this.stirProgress);
        tag.setInteger("InventoryVersion", INVENTORY_VERSION);
        tag.setString("WaitingCompound", this.waitingCompound);
        tag.setString("ActiveCompound", this.activeCompound);
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < this.contents.length; ++i) {
            if (this.contents[i] != null) {
                NBTTagCompound itemTag = new NBTTagCompound();
                itemTag.setByte("Slot", (byte) i);
                this.contents[i].writeToNBT(itemTag);
                list.appendTag(itemTag);
            }
        }
        tag.setTag("Items", list);
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        this.writePacketNBT(tag);
        return new Packet132TileEntityData(this.xCoord, this.yCoord, this.zCoord, 1, tag);
    }

    @Override
    public void onInventoryChanged() {
        super.onInventoryChanged();
        this.syncState();
    }

    @Override
    public void readNBTFromPacket(NBTTagCompound tag) {
        ((MachineSpeedAccess)this).nm$getMachineSpeedState().read(tag);
        this.waitingCompound = tag.getString("WaitingCompound");
        this.fluid = tag.getInteger("Fluid");
        this.heatLevel = tag.getInteger("Heat");
        this.processingTime = tag.getInteger("Process");
        this.stirProgress = Math.min(255, Math.max(0, tag.getInteger("Stir")));
        this.worldObj.markBlockRangeForRenderUpdate(
                this.xCoord, this.yCoord, this.zCoord,
                this.xCoord, this.yCoord, this.zCoord);
    }

    private void writePacketNBT(NBTTagCompound tag) {
        ((MachineSpeedAccess)this).nm$getMachineSpeedState().write(tag);
        tag.setString("WaitingCompound", waitingCompound);
        tag.setInteger("Fluid", this.fluid);
        tag.setInteger("Heat", this.heatLevel);
        tag.setInteger("Process", this.processingTime);
        tag.setInteger("Stir", this.stirProgress);
    }
}
