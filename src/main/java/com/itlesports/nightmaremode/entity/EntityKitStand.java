package com.itlesports.nightmaremode.entity;

import api.entity.EntityWithCustomPacket;
import api.item.items.FireStarterItem;
import api.item.items.ToolItem;
import btw.item.items.ClubItem;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.item.items.ItemAR;
import com.itlesports.nightmaremode.item.items.ItemDrill;
import com.itlesports.nightmaremode.item.items.ItemHandBellows;
import com.itlesports.nightmaremode.item.items.ItemMechanicalWrench;
import com.itlesports.nightmaremode.item.items.ItemRPG;
import com.itlesports.nightmaremode.item.items.template.ItemKnife;
import com.itlesports.nightmaremode.util.NMInventoryLocks;
import net.minecraft.src.*;

// 18-slot kit & armor stand: row 1 (slots 0..8) swaps with unlocked hotbar; row 2 (slots 9..17) swaps worn armor.
public final class EntityKitStand extends EntityLiving implements IInventory, EntityWithCustomPacket {
    public static final int SIZE = 18;
    private final ItemStack[] slots = new ItemStack[SIZE];

    public EntityKitStand(World world) {
        super(world);
        setSize(0.5F, 1.975F);
    }

    @Override public Packet getSpawnPacketForThisEntity() { return new Packet24MobSpawn(this); }
    @Override public int getTrackerViewDistance() { return 80; }
    @Override public int getTrackerUpdateFrequency() { return 3; }
    @Override public boolean getTrackMotion() { return true; }
    @Override public boolean shouldServerTreatAsOversized() { return false; }
    @Override protected boolean canDespawn() { return false; }
    @Override public boolean allowLeashing() { return false; }
    @Override public boolean canBePushed() { return false; }
    @Override protected void collideWithNearbyEntities() {}
    @Override public boolean canBreatheUnderwater() { return true; }
    @Override protected void updateEntityActionState() {}
    @Override protected void updateAITasks() {}

    @Override
    public void onLivingUpdate() {
        // keep the frame aligned with placement yaw after gravity and interpolation.
        super.onLivingUpdate();
        renderYawOffset = rotationYawHead = rotationYaw;
    }

    @Override
    public void onInventoryChanged() {
        if (worldObj.isRemote) return;
        int heldSlot = findHeldGearSlot();
        setCurrentItemOrArmor(0, heldSlot < 0 ? null : slots[heldSlot].copy());
        for (int type = 0; type < 4; type++) {
            int slot = findArmorSlot(type);
            setCurrentItemOrArmor(4 - type, slot < 0 ? null : slots[slot].copy());
        }
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        if (worldObj.isRemote || !isUseableByPlayer(player)) return true;
        if (!player.isSneaking()) {
            ItemStack held = player.getCurrentEquippedItem();
            if (held != null && tryEquipFromHand(player, held)) {
                playSound("random.pop", 0.6F, 1.1F);
                return true;
            }
            player.displayGUIChest(this);
        } else {
            boolean changed = swapKitWith(player);
            if (changed) playSound("random.pop", 0.6F, 1.1F);
            player.sendChatToPlayer(ChatMessageComponent.createFromTranslationKey(
                    changed ? "armorstand.swapped" : "armorstand.empty"));
        }
        return true;
    }

    private boolean tryEquipFromHand(EntityPlayer player, ItemStack held) {
        int handSlot = player.inventory.currentItem;
        if (handSlot < 0 || handSlot >= 9
                || !NMInventoryLocks.isMainInventorySlotUnlocked(player, handSlot)
                || player.inventory.mainInventory[handSlot] != held) {
            return false;
        }
        if (held.getItem() instanceof ItemArmor armor) {
            int targetSlot = findArmorSlot(armor.armorType);
            if (targetSlot < 0) targetSlot = findEmptyArmorHome(armor.armorType);
            if (targetSlot < 0) return false;
            return equipIntoSlot(player, handSlot, held, targetSlot);
        }
        if (isHandGear(held)) {
            int targetSlot = findHeldGearSlot();
            if (targetSlot < 0) {
                if (this.slots[0] == null) {
                    targetSlot = 0;
                } else {
                    for (int i = 1; i < 9; i++) {
                        if (this.slots[i] == null) {
                            targetSlot = i;
                            break;
                        }
                    }
                    if (targetSlot < 0) targetSlot = 0;
                }
            }
            return equipIntoSlot(player, handSlot, held, targetSlot);
        }
        return false;
    }

    private boolean equipIntoSlot(EntityPlayer player, int handSlot, ItemStack held, int targetSlot) {
        ItemStack existing = this.slots[targetSlot];
        if (held.stackSize == 1) {
            this.slots[targetSlot] = held;
            player.inventory.mainInventory[handSlot] = existing;
        } else {
            this.slots[targetSlot] = held.splitStack(1);
            if (existing != null && !player.inventory.addItemStackToInventory(existing)) {
                player.dropPlayerItem(existing);
            }
        }
        this.onInventoryChanged();
        player.inventory.onInventoryChanged();
        if (player instanceof EntityPlayerMP mp && mp.inventoryContainer != null) {
            mp.inventoryContainer.detectAndSendChanges();
        }
        return true;
    }

    private int lastHit = -100;

    @Override
    public boolean attackEntityFrom(DamageSource source, float damage) {
        if (worldObj.isRemote || isDead) return false;
        boolean creative = false;
        if (source.getEntity() instanceof EntityPlayer player) {
            if (!player.capabilities.allowEdit) return false;
            creative = player.capabilities.isCreativeMode;
            if (!creative && ticksExisted - lastHit > 10) {
                lastHit = ticksExisted;
                playSound("dig.wood", 0.7F, 1.2F);
                return true;
            }
        } else if (!source.isExplosion() && source != DamageSource.lava && source != DamageSource.outOfWorld) {
            return false;
        }
        setDead();
        if (!creative) entityDropItem(new ItemStack(NMItems.armorStand), 0.25F);
        for (int i = 0; i < SIZE; i++) {
            ItemStack stack = slots[i];
            slots[i] = null;
            if (stack != null) entityDropItem(stack, 0.5F);
        }
        playSound("dig.wood", 1.0F, 0.8F);
        return true;
    }

    private boolean swapKitWith(EntityPlayer player) {
        if (player == null) return false;
        boolean changed = false;

        // swap row 1 (0..8) with unlocked hotbar slots.
        for (int i = 0; i < 9; i++) {
            if (!NMInventoryLocks.isMainInventorySlotUnlocked(player, i)) continue;
            ItemStack playerStack = player.inventory.mainInventory[i];
            ItemStack standStack = this.slots[i];
            if (playerStack == null && standStack == null) continue;
            player.inventory.mainInventory[i] = standStack;
            this.slots[i] = playerStack;
            changed = true;
        }

        // swap worn armor (armorInventory[3]=helmet..[0]=boots) with matching armor in row 2 (slots 9..17).
        // default armor positions: 9=helmet (armorType 0), 10=chest (1), 11=legs (2), 12=boots (3).
        for (int armorType = 0; armorType < 4; armorType++) {
            int wornIdx = 3 - armorType;
            ItemStack worn = player.inventory.armorInventory[wornIdx];
            int standSlot = findArmorSlot(armorType);
            if (standSlot < 0 && worn != null) {
                standSlot = findEmptyArmorHome(armorType);
            }
            if (standSlot < 0) continue;
            ItemStack stored = this.slots[standSlot];
            if (worn == null && stored == null) continue;
            player.inventory.armorInventory[wornIdx] = stored;
            this.slots[standSlot] = worn;
            changed = true;
        }

        if (changed) {
            this.onInventoryChanged();
            player.inventory.onInventoryChanged();
        }
        return changed;
    }

    private int findArmorSlot(int armorType) {
        int preferred = 9 + armorType;
        if (isMatchingArmor(this.slots[preferred], armorType)) return preferred;
        for (int i = 9; i < SIZE; i++) {
            if (isMatchingArmor(this.slots[i], armorType)) return i;
        }
        return -1;
    }

    private int findEmptyArmorHome(int armorType) {
        int preferred = 9 + armorType;
        if (this.slots[preferred] == null) return preferred;
        for (int i = 9; i < SIZE; i++) {
            if (this.slots[i] == null) return i;
        }
        return -1;
    }

    private static boolean isMatchingArmor(ItemStack stack, int armorType) {
        return stack != null && stack.stackSize == 1 && stack.getItem() instanceof ItemArmor armor && armor.armorType == armorType;
    }

    private int findHeldGearSlot() {
        if (isHandGear(this.slots[0])) return 0;
        for (int i = 1; i < 9; i++) {
            if (isHandGear(this.slots[i])) return i;
        }
        return -1;
    }

    private static boolean isHandGear(ItemStack stack) {
        if (stack == null || stack.stackSize <= 0) return false;
        Item item = stack.getItem();
        if (item == null || item instanceof ItemArmor) return false;
        return item instanceof ItemSword
                || item instanceof ToolItem
                || item instanceof ItemTool
                || item instanceof ItemHoe
                || item instanceof ItemShears
                || item instanceof ItemBow
                || item instanceof ItemFishingRod
                || item instanceof ClubItem
                || item instanceof ItemKnife
                || item instanceof ItemMechanicalWrench
                || item instanceof ItemFlintAndSteel
                || item instanceof FireStarterItem
                || item instanceof ItemDrill
                || item instanceof ItemHandBellows
                || item instanceof ItemAR
                || item instanceof ItemRPG;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nbt) {
        super.writeEntityToNBT(nbt);
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < SIZE; i++) {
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
    public void readEntityFromNBT(NBTTagCompound nbt) {
        super.readEntityFromNBT(nbt);
        for (int i = 0; i < SIZE; i++) this.slots[i] = null;
        NBTTagList list = nbt.getTagList("Items");
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound tag = (NBTTagCompound) list.tagAt(i);
            int slot = tag.getByte("Slot") & 255;
            if (slot < SIZE) {
                this.slots[slot] = ItemStack.loadItemStackFromNBT(tag);
            }
        }
        onInventoryChanged();
    }

    @Override public int getSizeInventory() { return SIZE; }
    @Override public ItemStack getStackInSlot(int slot) { return slot >= 0 && slot < SIZE ? this.slots[slot] : null; }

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
        onInventoryChanged();
        return stack;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        if (slot < 0 || slot >= SIZE) return;
        this.slots[slot] = stack;
        if (stack != null && stack.stackSize > this.getInventoryStackLimit()) {
            stack.stackSize = this.getInventoryStackLimit();
        }
        this.onInventoryChanged();
    }

    @Override public String getInvName() { return "container.ifhyArmorStand"; }
    @Override public boolean isInvNameLocalized() { return false; }
    @Override public int getInventoryStackLimit() { return 64; }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return !isDead && player.worldObj == worldObj && player.getDistanceSqToEntity(this) <= 64.0D;
    }

    @Override public void openChest() {}
    @Override public void closeChest() {}
    @Override public boolean isItemValidForSlot(int slot, ItemStack stack) { return true; }
}
