package com.itlesports.nightmaremode.mixin;

import com.itlesports.nightmaremode.crafting.BrewingStandRecipeHelper;
import com.itlesports.nightmaremode.crafting.manager.BrewingStandRecipeManager;
import com.itlesports.nightmaremode.crafting.recipe.types.BrewingStandRecipe;
import com.itlesports.nightmaremode.crafting.recipe.types.CisternCompoundRecipe;
import com.itlesports.nightmaremode.crafting.recipe.types.CompoundBrewingRecipe;
import com.itlesports.nightmaremode.expansion.IndustrialPorts;
import com.itlesports.nightmaremode.skill.SkillLockedCrafting;
import com.itlesports.nightmaremode.util.interfaces.CompoundBrewingAccess;
import net.minecraft.src.NBTTagCompound;
import net.minecraft.src.World;
import com.itlesports.nightmaremode.skill.SkillHandler;
import net.minecraft.src.EntityPlayer;
import net.minecraft.src.Item;
import net.minecraft.src.ItemStack;
import net.minecraft.src.TileEntity;
import net.minecraft.src.TileEntityBrewingStand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TileEntityBrewingStand.class)
public abstract class TileEntityBrewingStandMixin implements CompoundBrewingAccess, IndustrialPorts {
    @Unique private static final int[] bottleSlots = {0, 1, 2};
    @Unique private static final int[] hopperInputs = {0, 1, 2, 3, 4, 5, 6};
    @Shadow private ItemStack[] brewingItemStacks;
    @Shadow private int brewTime;

    @Unique private int nightmareMode$customIngredientMetadata = Integer.MIN_VALUE;
    @Unique private float nightmareMode$customBrewTimeMultiplier = -1.0F;

    @Unique private String chemical = "";
    @Unique private int chemicalUnits;
    @Unique private int blazeCharge;
    @Unique private int compoundProgress;
    @Unique private int compoundDuration = 400;
    @Unique private int finishedSlots;
    @Unique private boolean emptySignal;
    @Unique private boolean emptyRequested;
    @Unique private CompoundBrewingRecipe activeCompoundRecipe;
    @Unique private int previousBottleMask;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void addCompoundSlots(CallbackInfo ci) {
        this.brewingItemStacks = new ItemStack[7];
    }

    @Inject(method = "updateEntity", at = @At("HEAD"), cancellable = true)
    private void processCompoundRecipe(CallbackInfo ci) {
        TileEntity stand = (TileEntity)(Object)this;
        World world = stand.worldObj;
        if (world == null || world.isRemote) return;
        boolean powered = world.getIndirectPowerLevelTo(stand.xCoord, stand.yCoord, stand.zCoord - 1, 2) > 0
                || world.getIndirectPowerLevelTo(stand.xCoord, stand.yCoord, stand.zCoord + 1, 3) > 0
                || world.getIndirectPowerLevelTo(stand.xCoord - 1, stand.yCoord, stand.zCoord, 4) > 0
                || world.getIndirectPowerLevelTo(stand.xCoord + 1, stand.yCoord, stand.zCoord, 5) > 0;
        if (powered != this.emptySignal) {
            this.emptySignal = powered;
            if (powered) this.nm$requestEmptyCompound();
            stand.onInventoryChanged();
        }

        ItemStack ingredient = this.brewingItemStacks[3];
        if (!BrewingStandRecipeManager.instance.isCompoundIngredient(ingredient)) {
            this.compoundProgress = 0;
            this.activeCompoundRecipe = null;
            this.finishRequestedEmpty();
            return;
        }
        this.brewTime = 0;
        CompoundBrewingRecipe recipe = this.findCompoundRecipe(world);
        if (recipe == null || this.blazeCharge == 0 && !this.hasBlazeRod()) {
            this.compoundProgress = 0;
            this.activeCompoundRecipe = null;
        } else {
            if (recipe != this.activeCompoundRecipe) this.compoundProgress = 0;
            this.activeCompoundRecipe = recipe;
            this.compoundDuration = com.itlesports.nightmaremode.util.EasyBalance.processingTicks(
                    Math.max(1, Math.round(400.0F * recipe.getBrewingTimeMultiplier() / (1.0F + com.itlesports.nightmaremode.util.MachineSpeedBonuses.get(stand)))));
            if (++this.compoundProgress >= this.compoundDuration) {
                this.finishCompoundRecipe(stand, recipe);
                this.compoundProgress = 0;
                this.activeCompoundRecipe = null;
            }
        }
        this.finishRequestedEmpty();
        int mask = ((TileEntityBrewingStand)(Object)this).getFilledSlots();
        if (this.previousBottleMask != mask || world.getBlockMetadata(stand.xCoord, stand.yCoord, stand.zCoord) != mask) {
            this.previousBottleMask = mask;
            world.setBlockMetadataWithNotify(stand.xCoord, stand.yCoord, stand.zCoord, mask, 2);
        }
        ci.cancel();
    }

    @Unique
    private CompoundBrewingRecipe findCompoundRecipe(World world) {
        for (int slot = 0; slot < 3; ++slot) {
            CompoundBrewingRecipe recipe = BrewingStandRecipeManager.instance.getCompoundRecipe(this.chemical,
                    this.brewingItemStacks[3], this.brewingItemStacks[5], this.brewingItemStacks[6], this.brewingItemStacks[slot]);
            if (recipe != null && this.chemicalUnits >= recipe.cost() && !SkillLockedCrafting.isWorldLocked(world, recipe)) {
                return recipe;
            }
        }
        return null;
    }

    @Unique
    private boolean hasBlazeRod() {
        ItemStack fuel = this.brewingItemStacks[4];
        return fuel != null && fuel.itemID == Item.blazeRod.itemID && fuel.stackSize > 0;
    }

    @Unique
    private void finishCompoundRecipe(TileEntity stand, CompoundBrewingRecipe recipe) {
        int brewed = 0;
        for (int slot = 0; slot < 3; ++slot) {
            ItemStack input = this.brewingItemStacks[slot];
            if (input == null || input.stackSize != 1 || !recipe.matchesBottleInput(input)) continue;
            ItemStack output = recipe.getOutput();
            this.brewingItemStacks[slot] = output;
            this.finishedSlots |= 1 << slot;
            if (output.itemID == Item.potion.itemID) ++brewed;
        }
        if (brewed > 0) {
            SkillHandler.incrementPotionsBrewed(stand.worldObj.getClosestPlayer(
                    stand.xCoord + 0.5D, stand.yCoord + 0.5D, stand.zCoord + 0.5D, 8.0D), brewed);
        }
        if (this.blazeCharge == 0) {
            this.decrementCompoundSlot(4);
            this.blazeCharge = 8;
        }
        --this.blazeCharge;
        this.chemicalUnits -= recipe.cost();
        if (this.chemicalUnits == 0) this.chemical = "";
        this.decrementCompoundSlot(3);
        if (recipe.modifier() != null) this.decrementCompoundSlot(5);
        if (recipe.reagent() != null) this.decrementCompoundSlot(6);
        stand.onInventoryChanged();
    }

    @Unique
    private void decrementCompoundSlot(int index) {
        if (--this.brewingItemStacks[index].stackSize <= 0) this.brewingItemStacks[index] = null;
    }

    @Unique
    private void finishRequestedEmpty() {
        if (!this.emptyRequested || this.compoundProgress > 0) return;
        this.chemical = "";
        this.chemicalUnits = 0;
        this.emptyRequested = false;
        ((TileEntity)(Object)this).onInventoryChanged();
    }

    @Override
    public boolean nm$acceptCompoundBatch(String compound) {
        if (this.emptyRequested || this.chemicalUnits > CisternCompoundRecipe.STAND_CAPACITY - CisternCompoundRecipe.BATCH_UNITS
                || this.chemicalUnits > 0 && !this.chemical.equals(compound)) return false;
        this.chemical = compound;
        this.chemicalUnits += CisternCompoundRecipe.BATCH_UNITS;
        ((TileEntity)(Object)this).onInventoryChanged();
        return true;
    }

    @Override public String nm$getCompound() { return this.chemical; }
    @Override public int nm$getCompoundUnits() { return this.chemicalUnits; }
    @Override public int nm$getBlazeCharge() { return this.blazeCharge; }
    @Override public int nm$getCompoundProgress() { return this.compoundProgress * 400 / this.compoundDuration; }
    @Override public boolean nm$isFinishedOutput(int slot) {
        return slot >= 0 && slot < 3 && (this.finishedSlots & (1 << slot)) != 0
                && this.brewingItemStacks[slot] != null
                && (this.brewTime <= 0 || BrewingStandRecipeManager.instance.getMatchingRecipe(
                        this.brewingItemStacks[3], this.brewingItemStacks[slot]) == null)
                && (this.activeCompoundRecipe == null
                || !this.activeCompoundRecipe.matchesBottleInput(this.brewingItemStacks[slot]));
    }

    @Override
    public void nm$updateCompoundDisplay(int field, int value) {
        if (field == 1) this.chemicalUnits = value;
        else if (field == 2) this.blazeCharge = value;
        else if (field == 3) this.compoundProgress = value * this.compoundDuration / 400;
        else if (field == 4) this.chemical = CisternCompoundRecipe.fromNetworkId(value);
    }

    @Override
    public void nm$requestEmptyCompound() {
        if (this.chemicalUnits == 0) return;
        this.emptyRequested = true;
        this.finishRequestedEmpty();
    }

    @Inject(method = "readFromNBT", at = @At("TAIL"))
    private void readCompoundBrew(NBTTagCompound tag, CallbackInfo ci) {
        this.chemical = tag.getString("NmCompound");
        this.chemicalUnits = Math.max(0, Math.min(CisternCompoundRecipe.STAND_CAPACITY, tag.getInteger("NmCompoundUnits")));
        if (this.chemicalUnits == 0 || this.chemical.isEmpty()) {
            this.chemical = "";
            this.chemicalUnits = 0;
        }
        this.blazeCharge = Math.max(0, Math.min(8, tag.getInteger("NmBlazeCharge")));
        this.finishedSlots = tag.getInteger("NmFinishedBottles") & 7;
        this.emptyRequested = tag.getBoolean("NmEmptyCompound");
        this.emptySignal = tag.getBoolean("NmEmptySignal");
    }

    @Inject(method = "writeToNBT", at = @At("TAIL"))
    private void writeCompoundBrew(NBTTagCompound tag, CallbackInfo ci) {
        tag.setString("NmCompound", this.chemical);
        tag.setInteger("NmCompoundUnits", this.chemicalUnits);
        tag.setInteger("NmBlazeCharge", this.blazeCharge);
        tag.setInteger("NmFinishedBottles", this.finishedSlots);
        tag.setBoolean("NmEmptyCompound", this.emptyRequested);
        tag.setBoolean("NmEmptySignal", this.emptySignal);
    }

    @Inject(method = "setInventorySlotContents", at = @At("HEAD"))
    private void forgetReplacedOutput(int slot, ItemStack replacement, CallbackInfo ci) {
        if (slot >= 0 && slot < 3 && !ItemStack.areItemStacksEqual(this.brewingItemStacks[slot], replacement)) {
            this.finishedSlots &= ~(1 << slot);
        }
    }

    @Inject(method = "decrStackSize", at = @At("HEAD"), cancellable = true)
    private void splitCompoundSlot(int slot, int count, CallbackInfoReturnable<ItemStack> cir) {
        if (slot < 0 || slot >= this.brewingItemStacks.length) return;
        ItemStack stack = this.brewingItemStacks[slot];
        if (stack != null && stack.stackSize > count) {
            cir.setReturnValue(stack.splitStack(count));
        } else if (slot < 3) {
            this.finishedSlots &= ~(1 << slot);
        }
    }

    @Inject(method = "getAccessibleSlotsFromSide", at = @At("HEAD"), cancellable = true, remap = false)
    private void exposeCompoundAutomationSlots(int side, CallbackInfoReturnable<int[]> cir) {
        if (side == 1) cir.setReturnValue(new int[]{3, 4, 5, 6});
    }

    @Override public int[] getSlotsForFace(int side) {
        return side == 0 ? bottleSlots : hopperInputs;
    }

    @Override public int limitForSlot(int slot) {
        return slot < 3 ? 1 : this.getInventoryStackLimit();
    }

    @Inject(method = "canExtractItem", at = @At("HEAD"), cancellable = true)
    private void extractFinishedBrews(int slot, ItemStack stack, int side, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(this.nm$isFinishedOutput(slot));
    }

    @Inject(method = "canInsertItem", at = @At("HEAD"), cancellable = true)
    private void routeBrewingInputs(int slot, ItemStack stack, int side, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(slot >= 0 && slot < this.brewingItemStacks.length && this.isItemValidForSlot(slot, stack)
                && (slot >= 3 || this.brewingItemStacks[slot] == null)
                && (slot == 4 || BrewingStandRecipeManager.instance.canRouteToSlot(this, this.chemical, slot, stack)));
    }

    @ModifyConstant(method = "updateEntity", constant = @Constant(intValue = 400))
    private int reduceBrewTime(int constant){
        float multiplier = BrewingStandRecipeManager.instance.getBatchTimeMultiplier(
                this.brewingItemStacks[3], this.getBottleSlots());
        if (multiplier <= 0.0F) {
            this.nightmareMode$customIngredientMetadata = Integer.MIN_VALUE;
            this.nightmareMode$customBrewTimeMultiplier = -1.0F;
            multiplier = 1.0F;
        } else {
            this.nightmareMode$customIngredientMetadata = this.brewingItemStacks[3].getItemDamage();
            this.nightmareMode$customBrewTimeMultiplier = multiplier;
        }
        return com.itlesports.nightmaremode.util.EasyBalance.processingTicks(BrewingStandRecipeHelper.getBrewTime((TileEntityBrewingStand)(Object)this, multiplier));
    }

    @Inject(method = "updateEntity", at = @At("HEAD"))
    private void restartCustomBrewWhenIngredientChanges(CallbackInfo ci) {
        if (this.brewTime <= 0 || this.nightmareMode$customIngredientMetadata == Integer.MIN_VALUE) {
            return;
        }

        ItemStack ingredient = this.brewingItemStacks[3];
        float multiplier = BrewingStandRecipeManager.instance.getBatchTimeMultiplier(ingredient, this.getBottleSlots());
        if (ingredient == null
                || ingredient.getItemDamage() != this.nightmareMode$customIngredientMetadata
                || multiplier <= 0.0F
                || Float.compare(multiplier, this.nightmareMode$customBrewTimeMultiplier) != 0) {
            this.brewTime = 0;
            this.nightmareMode$customIngredientMetadata = Integer.MIN_VALUE;
            this.nightmareMode$customBrewTimeMultiplier = -1.0F;
        }
    }

    @Inject(method = "canBrew", at = @At("HEAD"), cancellable = true)
    private void canBrewCustomRecipe(CallbackInfoReturnable<Boolean> cir) {
        ItemStack ingredient = this.brewingItemStacks[3];
        cir.setReturnValue(ingredient != null && ingredient.stackSize > 0
                && BrewingStandRecipeManager.instance.hasMatchingRecipe(ingredient, this.getBottleSlots()));
    }

    @Inject(method = "brewPotions", at = @At("HEAD"), cancellable = true)
    private void brewCustomRecipe(CallbackInfo ci) {
        ItemStack ingredient = this.brewingItemStacks[3];
        if (!BrewingStandRecipeManager.instance.hasMatchingRecipe(ingredient, this.getBottleSlots())) {
            ci.cancel();
            return;
        }

        for (int slot = 0; slot < 3; ++slot) {
            BrewingStandRecipe recipe = BrewingStandRecipeManager.instance.getMatchingRecipe(ingredient, this.brewingItemStacks[slot]);
            if (recipe != null) {
                this.brewingItemStacks[slot] = recipe.getOutput();
                this.finishedSlots |= 1 << slot;
            }
        }
        this.consumeIngredient(ingredient);
        this.nightmareMode$customIngredientMetadata = Integer.MIN_VALUE;
        this.nightmareMode$customBrewTimeMultiplier = -1.0F;
        ci.cancel();
    }

    @Inject(method = "isItemValidForSlot", at = @At("HEAD"), cancellable = true)
    private void allowCustomBrewingInputs(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (stack == null) {
            cir.setReturnValue(false);
            return;
        }
        if (slot == 4) {
            cir.setReturnValue(stack.itemID == Item.blazeRod.itemID);
            return;
        }
        if (stack.itemID == Item.blazeRod.itemID) {
            cir.setReturnValue(false);
            return;
        }
        if (slot >= 3 && (stack.itemID == Item.potion.itemID || stack.itemID == Item.glassBottle.itemID)) {
            cir.setReturnValue(false);
            return;
        }
        if (slot == 6) {
            cir.setReturnValue(BrewingStandRecipeManager.instance.isCompoundReagent(stack));
            return;
        }
        if (slot == 5) {
            cir.setReturnValue(BrewingStandRecipeManager.instance.isCompoundModifier(stack));
            return;
        }
        if (slot == 3) {
            cir.setReturnValue(BrewingStandRecipeManager.instance.isIngredient(stack));
        } else if (slot >= 0 && slot < 3 && BrewingStandRecipeManager.instance.isBottleInput(stack)) {
            cir.setReturnValue(true);
        }
    }

    @Unique
    private ItemStack[] getBottleSlots() {
        return new ItemStack[]{this.brewingItemStacks[0], this.brewingItemStacks[1], this.brewingItemStacks[2]};
    }

    @Unique
    private void consumeIngredient(ItemStack ingredient) {
        if (Item.itemsList[ingredient.itemID].hasContainerItem()) {
            this.brewingItemStacks[3] = new ItemStack(Item.itemsList[ingredient.itemID].getContainerItem());
        } else {
            --ingredient.stackSize;
            if (ingredient.stackSize <= 0) {
                this.brewingItemStacks[3] = null;
            }
        }
    }

}
