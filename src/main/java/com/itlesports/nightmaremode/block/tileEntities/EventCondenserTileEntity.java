package com.itlesports.nightmaremode.block.tileEntities;

import btw.community.nightmaremode.NightmareMode;
import com.itlesports.nightmaremode.block.blocks.BlockEventCondenser;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.item.NMTags;
import com.itlesports.nightmaremode.item.items.bloodItems.ItemBloodOrb;
import com.itlesports.nightmaremode.util.NMFields;
import com.itlesports.nightmaremode.util.NMUtils;
import net.minecraft.src.*;

import java.util.*;

// collects nearby event drops (blood orbs / eclipse shards) and passively extracts them from automated mob kills in radius.
public final class EventCondenserTileEntity extends TileEntity implements com.itlesports.nightmaremode.expansion.IndustrialPorts {
    private static final WeakHashMap<World, Set<EventCondenserTileEntity>> ACTIVE = new WeakHashMap<>();
    private final ItemStack[] slots = new ItemStack[27];
    private boolean registered;

    private BlockEventCondenser.Tier tier() {
        if (this.worldObj != null && this.getBlockType() instanceof BlockEventCondenser block) return block.tier;
        return BlockEventCondenser.Tier.BLOOD_BASE;
    }

    private void ensureRegistered() {
        if (this.registered || this.worldObj == null || this.worldObj.isRemote) return;
        this.registered = true;
        ACTIVE.computeIfAbsent(this.worldObj, ignored -> Collections.newSetFromMap(new IdentityHashMap<>())).add(this);
    }

    @Override
    public void invalidate() {
        if (this.registered && this.worldObj != null) {
            Set<EventCondenserTileEntity> set = ACTIVE.get(this.worldObj);
            if (set != null) set.remove(this);
            this.registered = false;
        }
        super.invalidate();
    }

    @Override
    public void updateEntity() {
        if (this.worldObj == null || this.worldObj.isRemote) return;
        this.ensureRegistered();
        if (this.worldObj.getTotalWorldTime() % 10L != 0L) return;

        // vacuum nearby dropped blood orbs or eclipse shards inside radius.
        BlockEventCondenser.Tier t = this.tier();
        double r = t.radius;
        AxisAlignedBB box = AxisAlignedBB.getAABBPool().getAABB(
                this.xCoord - r, this.yCoord - r, this.zCoord - r,
                this.xCoord + 1 + r, this.yCoord + 1 + r, this.zCoord + 1 + r);
        for (Object obj : this.worldObj.getEntitiesWithinAABB(EntityItem.class, box)) {
            if (!(obj instanceof EntityItem entity) || entity.isDead) continue;
            ItemStack stack = entity.getEntityItem();
            if (!isCollectibleFor(t, stack)) continue;
            int moved = this.insert(stack);
            if (moved > 0) {
                stack.stackSize -= moved;
                if (stack.stackSize <= 0) entity.setDead();
                else entity.setEntityItemStack(stack);
            }
        }
    }

    private static boolean isCollectibleFor(BlockEventCondenser.Tier tier, ItemStack stack) {
        if (stack == null || stack.stackSize <= 0) return false;
        int id = stack.itemID;
        if (!tier.eclipse) {
            return NMItems.bloodOrb != null && id == NMItems.bloodOrb.itemID;
        }
        return NMTags.eclipseDrops.test(stack)
                || (NMItems.starOfTheBloodGod != null && id == NMItems.starOfTheBloodGod.itemID);
    }

    // called on hostile mob death: nearest valid blood condenser (during blood moon) and nearest valid eclipse condenser (during eclipse, outside the End) each get one extraction roll.
    public static void onHostileKilled(EntityLivingBase mob) {
        if (mob == null || mob.worldObj == null || mob.worldObj.isRemote || !(mob instanceof IMob)) return;
        World world = mob.worldObj;
        boolean bloodMoonActive = NMUtils.getIsBloodMoon();
        boolean eclipseActive = NMUtils.getIsEclipse()
                && world.provider.dimensionId != 1
                && (NightmareMode.totalEclipse || NMUtils.getWorldProgress() > NMFields.POSTWITHER);
        if (!bloodMoonActive && !eclipseActive) return;

        Set<EventCondenserTileEntity> set = ACTIVE.get(world);
        if (set == null || set.isEmpty()) return;

        EventCondenserTileEntity bestBlood = null;
        double bestBloodDist = Double.MAX_VALUE;
        EventCondenserTileEntity bestEclipse = null;
        double bestEclipseDist = Double.MAX_VALUE;

        Iterator<EventCondenserTileEntity> it = set.iterator();
        while (it.hasNext()) {
            EventCondenserTileEntity te = it.next();
            if (te.isInvalid() || te.worldObj != world || !world.blockExists(te.xCoord, te.yCoord, te.zCoord)) {
                it.remove();
                continue;
            }
            BlockEventCondenser.Tier t = te.tier();
            double dx = (te.xCoord + 0.5D) - mob.posX;
            double dy = (te.yCoord + 0.5D) - mob.posY;
            double dz = (te.zCoord + 0.5D) - mob.posZ;
            double distSq = dx * dx + dy * dy + dz * dz;
            if (distSq > t.radius * t.radius) continue;
            if (!t.eclipse) {
                if (bloodMoonActive && distSq < bestBloodDist) { bestBloodDist = distSq; bestBlood = te; }
            } else if (eclipseActive) {
                if (distSq < bestEclipseDist) { bestEclipseDist = distSq; bestEclipse = te; }
            }
        }

        if (bestBlood != null && NMItems.bloodOrb != null
                && world.rand.nextFloat() < bestBlood.tier().extractChance * ItemBloodOrb.dropRate(world)) {
            bestBlood.insert(new ItemStack(NMItems.bloodOrb, 1));
        }
        if (bestEclipse != null && NMItems.darksunFragment != null
                && world.rand.nextFloat() < bestEclipse.tier().extractChance) {
            // keep the shard roll intact and supply the other eclipse ingredients
            // even when the farm kills without a player. boss stars stay pickup-only.
            if (bestEclipse.insert(new ItemStack(NMItems.darksunFragment, 1)) > 0) {
                List<ItemStack> drops = NMTags.eclipseDrops.getItems();
                bestEclipse.insert(drops.get(world.rand.nextInt(drops.size())).copy());
            }
        }
    }

    public int insert(ItemStack source) {
        if (source == null || source.stackSize <= 0) return 0;
        int limit = this.getSizeInventory();
        int remaining = source.stackSize;
        int maxStack = Math.min(this.getInventoryStackLimit(), source.getMaxStackSize());
        for (int i = 0; i < limit && remaining > 0; i++) {
            ItemStack slot = this.slots[i];
            if (slot != null && slot.isItemEqual(source) && ItemStack.areItemStackTagsEqual(slot, source)
                    && slot.stackSize < maxStack) {
                int add = Math.min(remaining, maxStack - slot.stackSize);
                slot.stackSize += add;
                remaining -= add;
            }
        }
        for (int i = 0; i < limit && remaining > 0; i++) {
            if (this.slots[i] == null) {
                int add = Math.min(remaining, maxStack);
                ItemStack copy = source.copy();
                copy.stackSize = add;
                this.slots[i] = copy;
                remaining -= add;
            }
        }
        int moved = source.stackSize - remaining;
        if (moved > 0) this.onInventoryChanged();
        return moved;
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < this.slots.length; i++) {
            if (this.slots[i] != null) {
                NBTTagCompound tag = new NBTTagCompound();
                tag.setByte("Slot", (byte) i);
                this.slots[i].writeToNBT(tag);
                list.appendTag(tag);
            }
        }
        nbt.setTag("Items", list);
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        Arrays.fill(this.slots, null);
        NBTTagList list = nbt.getTagList("Items");
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound tag = (NBTTagCompound) list.tagAt(i);
            int idx = tag.getByte("Slot") & 255;
            if (idx < this.slots.length) this.slots[idx] = ItemStack.loadItemStackFromNBT(tag);
        }
    }

    @Override public int getSizeInventory() { return this.tier().slots; }
    @Override public ItemStack getStackInSlot(int slot) { return slot >= 0 && slot < this.getSizeInventory() ? this.slots[slot] : null; }

    @Override
    public ItemStack decrStackSize(int slot, int count) {
        ItemStack stack = this.getStackInSlot(slot);
        if (stack == null || count <= 0) return null;
        ItemStack result = stack.splitStack(Math.min(count, stack.stackSize));
        if (stack.stackSize <= 0) this.slots[slot] = null;
        this.onInventoryChanged();
        return result;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        ItemStack stack = this.getStackInSlot(slot);
        if (stack == null) return null;
        this.slots[slot] = null;
        return stack;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        if (slot < 0 || slot >= this.getSizeInventory()) return;
        this.slots[slot] = stack;
        if (stack != null && stack.stackSize > this.getInventoryStackLimit()) {
            stack.stackSize = this.getInventoryStackLimit();
        }
        this.onInventoryChanged();
    }

    @Override public String getInvName() { return "tile." + this.tier().key + ".name"; }
    @Override public boolean isInvNameLocalized() { return false; }
    @Override public int getInventoryStackLimit() { return 64; }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return this.worldObj != null && this.worldObj.getBlockTileEntity(this.xCoord, this.yCoord, this.zCoord) == this
                && player.getDistanceSq(this.xCoord + 0.5D, this.yCoord + 0.5D, this.zCoord + 0.5D) <= 64.0D;
    }

    @Override public void openChest() {}
    @Override public void closeChest() {}
    @Override public boolean isItemValidForSlot(int slot, ItemStack stack) { return false; }

    @Override
    public int[] getSlotsForFace(int side) {
        int n = this.getSizeInventory();
        int[] out = new int[n];
        for (int i = 0; i < n; i++) out[i] = i;
        return out;
    }

    @Override public boolean canInsertItem(int slot, ItemStack stack, int side) { return false; }
    @Override public boolean canExtractItem(int slot, ItemStack stack, int side) { return side == 0 && stack != null; }
}
