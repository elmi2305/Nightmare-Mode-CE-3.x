package com.itlesports.nightmaremode.block.blocks;

import api.block.MechanicalBlock;
import api.block.util.MechPowerUtils;
import api.item.util.ItemUtils;
import com.itlesports.nightmaremode.block.tileEntities.SolarCabinetTileEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;

public final class BlockSolarCabinet extends BlockContainer implements MechanicalBlock {
    public final boolean diamond;
    @Environment(EnvType.CLIENT)
    private Icon topIcon;

    public BlockSolarCabinet(int id) {
        this(id, false);
    }

    public BlockSolarCabinet(int id, boolean diamond) {
        super(id, Material.iron);
        this.diamond = diamond;
        this.setHardness(diamond ? 4.5F : 3.0F);
        this.setResistance(diamond ? 12.0F : 8.0F);
        this.setPicksEffectiveOn();
        this.setStepSound(soundMetalFootstep);
        this.setCreativeTab(CreativeTabs.tabRedstone);
        String key = diamond ? "ifhyDiamondSolarCabinet" : "ifhySolarCabinet";
        this.setUnlocalizedName(key);
        this.setTextureName("nightmare:" + key);
    }

    @Override
    public String getModId() {
        return "nightmare";
    }

    @Override
    public TileEntity createNewTileEntity(World world) {
        return new SolarCabinetTileEntity();
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @Override
    public boolean canInputMechanicalPower() {
        return true;
    }

    @Override
    public boolean canOutputMechanicalPower() {
        return false;
    }

    @Override
    public boolean canInputAxlePowerToFacing(World world, int x, int y, int z, int face) {
        // top stays unobstructed for sunlight; bottom or horizontal sides accept axle power.
        return face == 0 || (face >= 2 && face <= 5);
    }

    public static boolean isAxlePowered(World world, int x, int y, int z) {
        if (world == null) return false;
        if (y > 0 && world.blockExists(x, y - 1, z) && MechPowerUtils.isBlockPoweredByAxleToSide(world, x, y, z, 0)) {
            return true;
        }
        int[] sides = {2, 3, 4, 5};
        int[] dx = {0, 0, -1, 1};
        int[] dz = {-1, 1, 0, 0};
        for (int i = 0; i < sides.length; i++) {
            if (world.blockExists(x + dx[i], y, z + dz[i])
                    && MechPowerUtils.isBlockPoweredByAxleToSide(world, x, y, z, sides[i])) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isInputtingMechanicalPower(World world, int x, int y, int z) {
        return isAxlePowered(world, x, y, z);
    }

    @Override
    public boolean isOutputtingMechanicalPower(World world, int x, int y, int z) {
        return false;
    }

    @Override
    public void overpower(World world, int x, int y, int z) {
        if (world.isRemote || !world.blockExists(x, y, z) || world.getBlockId(x, y, z) != this.blockID) return;
        this.dropBlockAsItem(world, x, y, z, 0, 0);
        world.setBlockToAir(x, y, z);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
        if (world.isRemote) return true;
        if (!(world.getBlockTileEntity(x, y, z) instanceof SolarCabinetTileEntity cabinet)) return false;
        ItemStack held = player.getHeldItem();
        if (held != null) {
            int moved = cabinet.insertFrom(held);
            if (moved > 0) {
                if (held.stackSize <= 0) {
                    player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
                }
                player.inventory.onInventoryChanged();
                return true;
            }
            return false;
        }
        if (player.isSneaking()) {
            if (cabinet.takeTo(player, 0)) return true;
        } else if (cabinet.takeTo(player, 1)) {
            return true;
        }
        int inCount = cabinet.getStackInSlot(0) == null ? 0 : cabinet.getStackInSlot(0).stackSize;
        int outCount = cabinet.getStackInSlot(1) == null ? 0 : cabinet.getStackInSlot(1).stackSize;
        String key = cabinet.isWorkingNow() ? "solar.status.active"
                : this.diamond ? "solar.status.idle.diamond" : "solar.status.idle";
        player.sendChatToPlayer(ChatMessageComponent.createFromTranslationWithSubstitutions(
                key, inCount, outCount, cabinet.credited(), cabinet.secondsRequired()));
        return true;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, int id, int meta) {
        if (!world.isRemote && world.getBlockTileEntity(x, y, z) instanceof SolarCabinetTileEntity cabinet) {
            for (int slot = 0; slot < cabinet.getSizeInventory(); slot++) {
                ItemStack stack = cabinet.getStackInSlotOnClosing(slot);
                if (stack != null && stack.stackSize > 0) {
                    ItemUtils.ejectStackFromBlockTowardsFacing(world, x, y, z, stack, 1);
                }
            }
        }
        super.breakBlock(world, x, y, z, id, meta);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void registerIcons(IconRegister register) {
        super.registerIcons(register);
        this.topIcon = register.registerIcon(this.getTextureName() + "Top");
    }

    @Override
    @Environment(EnvType.CLIENT)
    public Icon getIcon(int side, int meta) {
        return side == 1 ? this.topIcon : this.blockIcon;
    }
}
