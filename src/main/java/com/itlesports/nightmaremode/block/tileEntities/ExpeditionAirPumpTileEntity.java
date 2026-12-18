package com.itlesports.nightmaremode.block.tileEntities;

import com.itlesports.nightmaremode.block.NMBlocks;
import com.itlesports.nightmaremode.block.blocks.BlockExpeditionAirPump;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.item.items.ItemDivingGear;
import com.itlesports.nightmaremode.util.DivingTankAttachment;
import com.itlesports.nightmaremode.world.SandboxRules;
import net.minecraft.src.*;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.WeakHashMap;

// axle-driven air bank and local oxygen-field generator (never hand-crank powered).
public final class ExpeditionAirPumpTileEntity extends TileEntity {
    public static final int DOSE = 600;
    public static final int MAX = 4 * DOSE;
    public static final int PER_SECOND = 20;
    public static final int FIELD_AUTO_FILL_PER_SECOND = 120;
    public static final int OXYGEN_FIELD_RADIUS = 16;
    private static final double OXYGEN_FIELD_RADIUS_SQ = OXYGEN_FIELD_RADIUS * OXYGEN_FIELD_RADIUS;

    private static final WeakHashMap<World, Set<ExpeditionAirPumpTileEntity>> ACTIVE_PUMPS = new WeakHashMap<>();

    private int pressure;
    private long lastPulse = Long.MIN_VALUE;
    private boolean fieldActive;

    public int pressure() {
        return this.pressure;
    }

    public boolean isFieldActive() {
        return this.fieldActive;
    }

    public static boolean hasOxygenField(World world, double x, double y, double z) {
        if (world == null || world.isRemote) return false;
        Set<ExpeditionAirPumpTileEntity> pumps = ACTIVE_PUMPS.get(world);
        if (pumps == null || pumps.isEmpty()) return false;
        var it = pumps.iterator();
        while (it.hasNext()) {
            ExpeditionAirPumpTileEntity pump = it.next();
            if (pump.isInvalid() || pump.worldObj != world || !pump.fieldActive
                    || !world.blockExists(pump.xCoord, pump.yCoord, pump.zCoord)) {
                it.remove();
                continue;
            }
            double dx = (pump.xCoord + 0.5D) - x;
            double dy = (pump.yCoord + 0.5D) - y;
            double dz = (pump.zCoord + 0.5D) - z;
            if (dx * dx + dy * dy + dz * dz <= OXYGEN_FIELD_RADIUS_SQ) return true;
        }
        return false;
    }

    private void setFieldActive(boolean active) {
        if (this.worldObj == null || this.worldObj.isRemote) return;
        this.fieldActive = active;
        Set<ExpeditionAirPumpTileEntity> pumps = ACTIVE_PUMPS.computeIfAbsent(
                this.worldObj, ignored -> Collections.newSetFromMap(new IdentityHashMap<>()));
        if (active) pumps.add(this);
        else pumps.remove(this);

        if (this.worldObj.getBlockId(this.xCoord, this.yCoord, this.zCoord) == NMBlocks.expeditionAirPump.blockID) {
            int meta = this.worldObj.getBlockMetadata(this.xCoord, this.yCoord, this.zCoord);
            int next = active ? (meta | 1) : (meta & ~1);
            if (meta != next) {
                this.worldObj.setBlockMetadataWithNotify(this.xCoord, this.yCoord, this.zCoord, next, 2);
            }
        }
    }

    @Override
    public void invalidate() {
        this.setFieldActive(false);
        super.invalidate();
    }

    @Override
    public void updateEntity() {
        if (this.worldObj == null || this.worldObj.isRemote) return;
        boolean powered = BlockExpeditionAirPump.isAxlePowered(this.worldObj, this.xCoord, this.yCoord, this.zCoord);
        if (powered != this.fieldActive) {
            this.setFieldActive(powered);
        }
        if (!powered || this.pressure >= MAX) return;

        long tick = this.worldObj.getTotalWorldTime();
        if (tick <= this.lastPulse || Math.floorMod(tick + 31L * this.xCoord + this.zCoord, 20L) != 0) return;
        this.lastPulse = tick;
        this.pressure = Math.min(MAX, this.pressure + PER_SECOND);
        this.onInventoryChanged();
    }

    private static boolean validAirTag(NBTTagCompound nbt) {
        return nbt == null || !nbt.hasKey(ItemDivingGear.AIR_TAG)
                || (nbt.getTag(ItemDivingGear.AIR_TAG) instanceof NBTTagInt && nbt.getInteger(ItemDivingGear.AIR_TAG) >= 0);
    }

    private static boolean safeTank(ItemStack host) {
        if (host.getItemDamage() < 0 || !validAirTag(host.getTagCompound())) return false;
        if (!host.hasTagCompound() || !host.getTagCompound().hasKey(DivingTankAttachment.TAG)) {
            return host.getItem() instanceof ItemDivingGear;
        }
        if (!DivingTankAttachment.isChestplate(host)
                || !(host.getTagCompound().getTag(DivingTankAttachment.TAG) instanceof NBTTagCompound n)) {
            return false;
        }
        return n.getTag("id") instanceof NBTTagShort && n.getShort("id") == NMItems.divingTank.itemID
                && n.getTag("Damage") instanceof NBTTagShort && n.getShort("Damage") >= 0
                && n.getTag("Count") instanceof NBTTagByte && n.getByte("Count") == 1
                && (!n.hasKey("tag") || (n.getTag("tag") instanceof NBTTagCompound tags && validAirTag(tags)));
    }

    public static void refillWornTankInField(EntityPlayer player) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote || !player.isEntityAlive()) return;
        if (player.ticksExisted % 20 != 0) return;
        ItemStack worn = player.inventory.armorInventory[2];
        if (worn == null || !safeTank(worn)) return;
        ItemDivingGear gear = DivingTankAttachment.getGear(worn);
        if (gear == null) return;
        int room = gear.getAirCapacity() - DivingTankAttachment.getAir(worn);
        if (room <= 0) return;
        if (!hasOxygenField(player.worldObj, player.posX, player.posY + player.getEyeHeight(), player.posZ)) return;
        int added = Math.min(FIELD_AUTO_FILL_PER_SECOND, room);
        if (added <= 0 || !DivingTankAttachment.fill(worn, added)) return;
        player.inventory.onInventoryChanged();
        syncChestplate(player);
    }

    private static void syncChestplate(EntityPlayer player) {
        if (!(player instanceof EntityPlayerMP mp) || mp.inventoryContainer == null || mp.playerNetServerHandler == null) return;
        Slot slot = mp.inventoryContainer.getSlotFromInventory(mp.inventory, mp.inventory.mainInventory.length + 2);
        if (slot != null) {
            ItemStack stack = slot.getStack();
            if (slot.slotNumber >= 0 && slot.slotNumber < mp.inventoryContainer.inventoryItemStacks.size()) {
                mp.inventoryContainer.inventoryItemStacks.set(slot.slotNumber, stack == null ? null : stack.copy());
            }
            mp.playerNetServerHandler.sendPacketToPlayer(
                    new Packet103SetSlot(mp.inventoryContainer.windowId, slot.slotNumber, stack));
        }
    }

    public int dispense(EntityPlayer player) {
        if (this.pressure <= 0) return 0;
        int slot = player.inventory.currentItem;
        if (slot < 0 || slot >= 9 || !com.itlesports.nightmaremode.util.NMInventoryLocks.isMainInventorySlotUnlocked(player, slot)) {
            return 0;
        }
        ItemStack held = player.inventory.mainInventory[slot];
        if (held == null) {
            // allow topping up a worn diving tank / attached chestplate when empty-handed.
            ItemStack worn = player.inventory.armorInventory[2];
            if (worn == null || !safeTank(worn)) return 0;
            ItemDivingGear gear = DivingTankAttachment.getGear(worn);
            if (gear == null) return 0;
            int room = gear.getAirCapacity() - DivingTankAttachment.getAir(worn);
            int debit = Math.min(this.pressure, Math.min(DOSE, room));
            if (debit <= 0 || !DivingTankAttachment.fill(worn, debit)) return 0;
            this.pressure -= debit;
            this.onInventoryChanged();
            player.inventory.onInventoryChanged();
            syncChestplate(player);
            return debit;
        }
        if (held != player.getHeldItem() || held.stackSize != 1) return 0;

        int debit;
        if (held.itemID == NMItems.emptyAirFlask.itemID) {
            if (this.pressure < DOSE || held.getItemDamage() != 0 || held.hasTagCompound()) return 0;
            ItemStack filled = new ItemStack(NMItems.airFlask);
            if (SandboxRules.isSandbox(this.worldObj) && !SandboxRules.mayCreate(this.worldObj, filled)) return 0;
            player.inventory.setInventorySlotContents(slot, filled);
            debit = DOSE;
        } else {
            if (!safeTank(held)) return 0;
            ItemDivingGear gear = DivingTankAttachment.getGear(held);
            if (gear == null) return 0;
            int room = gear.getAirCapacity() - DivingTankAttachment.getAir(held);
            debit = Math.min(this.pressure, Math.min(DOSE, room));
            if (debit <= 0 || !DivingTankAttachment.fill(held, debit)) return 0;
        }
        this.pressure -= debit;
        this.onInventoryChanged();
        player.inventory.onInventoryChanged();
        return debit;
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setInteger("PumpPressure", this.pressure);
        nbt.setLong("PumpPulse", this.lastPulse);
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        this.pressure = 0;
        this.lastPulse = Long.MIN_VALUE;
        if (nbt.getTag("PumpPressure") instanceof NBTTagInt) {
            int value = nbt.getInteger("PumpPressure");
            if (value >= 0 && value <= MAX) this.pressure = value;
        }
        if (nbt.getTag("PumpPulse") instanceof NBTTagLong) {
            this.lastPulse = nbt.getLong("PumpPulse");
        }
    }
}
