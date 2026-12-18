package com.itlesports.nightmaremode.block.tileEntities;

import com.itlesports.nightmaremode.crafting.manager.BrewingStandRecipeManager;
import com.itlesports.nightmaremode.crafting.recipe.types.BrewingStandRecipe;
import com.itlesports.nightmaremode.crafting.recipe.types.CisternCompoundRecipe;
import com.itlesports.nightmaremode.crafting.recipe.types.CompoundBrewingRecipe;
import com.itlesports.nightmaremode.skill.SkillHandler;
import com.itlesports.nightmaremode.skill.SkillLockedCrafting;
import com.itlesports.nightmaremode.util.EasyBalance;
import com.itlesports.nightmaremode.util.MachineSpeedBonuses;
import com.itlesports.nightmaremode.util.interfaces.CompoundBrewingAccess;
import net.minecraft.src.*;
import com.itlesports.nightmaremode.nmgui.ContainerColumn;

/** Six single inputs; supplies and fuel are charged in groups of three. */
public final class AlchemicalColumnTileEntity extends IndustrialTile implements CompoundBrewingAccess, MachineSpeedBonuses.CompoundStation {
    private static final int[] INPUTS={9,6,7,8,0,1,2,3,4,5}, OUTPUTS={0,1,2,3,4,5};
    private static final int BATCH=6*CisternCompoundRecipe.BATCH_UNITS, MAX=6*CisternCompoundRecipe.STAND_CAPACITY;
    private int doses, charges, progress, duration=200, finished;
    private String compound="", recipeId="";

    public AlchemicalColumnTileEntity() { super("AlchemicalColumn",10); }
    @Override public int[] getSlotsForFace(int side) { return side==0 ? OUTPUTS : INPUTS; }
    @Override public int limitForSlot(int slot) { return slot<6 ? 1 : 64; }
    @Override public boolean canExtractItem(int slot,ItemStack stack,int face) { return face==0 && nm$isFinishedOutput(slot); }
    @Override public void setInventorySlotContents(int slot,ItemStack stack) {
        if (slot<6) finished &= ~(1<<slot);
        super.setInventorySlotContents(slot,stack);
    }
    @Override public boolean isItemValidForSlot(int slot,ItemStack s) {
        if (s==null || s.stackSize<=0 || slot<0 || slot>=10) return false;
        if (slot==9) return s.itemID==Item.blazeRod.itemID;
        if (slot<6 && inventory[slot]!=null) return false;
        BrewingStandRecipeManager m=BrewingStandRecipeManager.instance;
        if (doses==0 && m.isBottleInput(s) &&
                (m.isCompoundIngredient(s) || m.isCompoundModifier(s) || m.isCompoundReagent(s))) return false;
        for (BrewingStandRecipe entry:m.getRecipes()) {
            if (!(entry instanceof CompoundBrewingRecipe r) || doses>0 && !r.acceptsBath(compound)) continue;
            ItemStack a=slot==6?s:inventory[6], b=slot==7?s:inventory[7], c=slot==8?s:inventory[8];
            if (a!=null && !r.matchesIngredient(a) || b!=null && !r.matchesModifier(b)
                    || c!=null && !r.matchesReagent(c) || slot<6 && !r.matchesBottleInput(s)) continue;
            boolean compatible=true;
            for (int i:OUTPUTS)
                if (inventory[i]!=null && !nm$isFinishedOutput(i) && !r.matchesBottleInput(inventory[i])) compatible=false;
            if (compatible) return true;
        }
        return false;
    }

    private boolean hasFuel() {
        ItemStack s=inventory[9];
        return s!=null && s.stackSize>0 && s.itemID==Item.blazeRod.itemID;
    }

    private CompoundBrewingRecipe current() {
        if (inventory[6]==null || charges==0 && !hasFuel()) return null;
        for (int i=6;i<=8;i++) if (inventory[i]!=null && inventory[i].stackSize<=0) return null;
        for (int i:OUTPUTS) if (!nm$isFinishedOutput(i) && inventory[i]!=null) {
            CompoundBrewingRecipe r=BrewingStandRecipeManager.instance.getCompoundRecipe(compound,
                    inventory[6],inventory[7],inventory[8],inventory[i]);
            if (r!=null && doses>=r.cost() && !SkillLockedCrafting.isWorldLocked(worldObj,r)) return r;
        }
        return null;
    }

    @Override protected void active(boolean on) {
        // each arm shows one pair of vessel sockets.
        int metadata = on ? 8 : 0;
        for (int i = 0; i < 6; i++) {
            if (inventory[i] != null) metadata |= 1 << (i % 3);
        }
        if (metadata != worldObj.getBlockMetadata(xCoord, yCoord, zCoord)) {
            worldObj.setBlockMetadataWithNotify(xCoord, yCoord, zCoord, metadata, 2);
        }
    }

    @Override public void updateEntity() {
        if (worldObj.isRemote) return;
        CompoundBrewingRecipe r=current();
        if (r==null) {
            if (!recipeId.isEmpty()) { recipeId=""; progress=0; onInventoryChanged(); }
            active(false);
            return;
        }
        if (!recipeId.equals(r.id())) { progress=0; recipeId=r.id(); }
        int standard=EasyBalance.processingTicks(Math.max(1,Math.round(400F*r.getBrewingTimeMultiplier()/
                (1F+MachineSpeedBonuses.get(this)))));
        duration=Math.max(1,(standard+1)/2);
        active(true);
        if (++progress>=duration) {
            finish(r);
            recipeId="";
            progress=0;
        }
        onInventoryChanged();
    }
    private void finish(CompoundBrewingRecipe r) {
        int groups=Math.min(2,inventory[6].stackSize);
        if (r.modifier()!=null) groups=Math.min(groups,inventory[7].stackSize);
        if (r.reagent()!=null) groups=Math.min(groups,inventory[8].stackSize);
        if (!hasFuel()) groups=Math.min(groups,charges);
        // each group pays the same cost as one stand run, even if only partly filled.
        if (r.cost()>0) groups=Math.min(groups,doses/r.cost());
        int count=0, potions=0, limit=3*groups;
        for (int i:OUTPUTS) {
            if (count>=limit || nm$isFinishedOutput(i) || inventory[i]==null || inventory[i].stackSize!=1
                    || !r.matchesBottleInput(inventory[i])) continue;
            inventory[i]=r.getOutput();
            finished|=1<<i;
            ++count;
            if (inventory[i].itemID==Item.potion.itemID) ++potions;
        }
        if (count==0) return;
        int used=(count+2)/3;
        if (charges<used) { decrStackSize(9,1); charges+=8; }
        charges-=used;
        decrStackSize(6,used);
        if (r.modifier()!=null) decrStackSize(7,used);
        if (r.reagent()!=null) decrStackSize(8,used);
        doses-=used*r.cost();
        if (doses==0) compound="";
        if (potions!=0) SkillHandler.incrementPotionsBrewed(worldObj.getClosestPlayer(
                xCoord+.5,yCoord+.5,zCoord+.5,8),potions);
    }

    @Override public boolean isUseableByPlayer(EntityPlayer player) {
        return worldObj != null && worldObj.getBlockTileEntity(xCoord,yCoord,zCoord) == this
                && player.getDistanceSq(xCoord + .5, yCoord + .5, zCoord + .5) <= 64;
    }

    @Override public boolean use(EntityPlayer player) {
        if (player instanceof EntityPlayerMP server && isUseableByPlayer(player)) {
            btw.BTWMod.serverOpenCustomInterface(server, new ContainerColumn(player.inventory, this), ContainerColumn.ID);
        }
        return true;
    }

    public int capacity() { return MAX; }

    public int displayValue(int field) {
        return switch (field) {
            case 0 -> CisternCompoundRecipe.networkId(compound);
            case 1 -> doses;
            case 2 -> charges;
            default -> nm$getCompoundProgress();
        };
    }

    @Override public boolean nm$acceptCompoundBatch(String s) {
        if (s==null || s.isEmpty() || doses>MAX-BATCH || doses!=0 && !compound.equals(s)) return false;
        compound=s; doses+=BATCH; onInventoryChanged();
        return true;
    }
    @Override public String nm$getCompound() { return compound; }
    @Override public int nm$getCompoundUnits() { return (doses+5)/6; }
    @Override public int nm$getBlazeCharge() { return charges; }
    @Override public int nm$getCompoundProgress() { return progress*400/Math.max(1,duration); }
    @Override public boolean nm$isFinishedOutput(int slot) {
        return slot>=0 && slot<6 && inventory[slot]!=null && (finished & 1<<slot)!=0;
    }
    @Override public void nm$updateCompoundDisplay(int field,int value) {
        switch (field) {
            case 0 -> compound = CisternCompoundRecipe.fromNetworkId(value);
            case 1 -> doses = value;
            case 2 -> charges = value;
            case 3 -> { progress = value; duration = 400; }
        }
    }
    @Override public void nm$requestEmptyCompound() {
        if (progress==0) { compound=""; doses=0; onInventoryChanged(); }
    }
    @Override public void writeToNBT(NBTTagCompound t) {
        super.writeToNBT(t);
        t.setString("Compound",compound); t.setInteger("Doses",doses); t.setInteger("Blaze",charges);
        t.setInteger("Done",finished); t.setString("Active",recipeId); t.setInteger("Brew",progress);
    }
    @Override public void readFromNBT(NBTTagCompound t) {
        super.readFromNBT(t);
        compound=t.getString("Compound");
        doses=compound.isEmpty()?0:Math.max(0,Math.min(MAX,t.getInteger("Doses")));
        if (doses==0) compound="";
        charges=Math.max(0,Math.min(8,t.getInteger("Blaze")));
        finished=t.getInteger("Done") & 63;
        recipeId=t.getString("Active"); progress=Math.max(0,Math.min(36000,t.getInteger("Brew")));
    }
}
