package com.itlesports.nightmaremode.block.blocks;

import api.item.util.ItemUtils;
import com.itlesports.nightmaremode.block.tileEntities.EventCondenserTileEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;

// tiered mob-farm automation collectors for blood orbs and eclipse drops.
public final class BlockEventCondenser extends BlockContainer {
    public enum Tier {
        BLOOD_BASE("ifhyBloodCondenser", false, 9, 8.0D, 0.01F),
        BLOOD_STEEL("ifhySteelBloodCondenser", false, 18, 14.0D, 0.04F),
        BLOOD_DARK("ifhyDarkBloodCondenser", false, 27, 20.0D, 0.10F),
        ECLIPSE_BASE("ifhyEclipseCondenser", true, 9, 8.0D, 0.02F),
        ECLIPSE_QUICKSILVER("ifhyQuicksilverEclipseCondenser", true, 18, 14.0D, 0.06F),
        ECLIPSE_PHASE("ifhyPhaseEclipseCondenser", true, 27, 20.0D, 0.12F);

        public final String key;
        public final boolean eclipse;
        public final int slots;
        public final double radius;
        public final float extractChance;

        Tier(String key, boolean eclipse, int slots, double radius, float extractChance) {
            this.key = key;
            this.eclipse = eclipse;
            this.slots = slots;
            this.radius = radius;
            this.extractChance = extractChance;
        }
    }

    public final Tier tier;
    @Environment(EnvType.CLIENT)
    private Icon topIcon;

    public BlockEventCondenser(int id, Tier tier) {
        super(id, Material.iron);
        this.tier = tier;
        this.setHardness(5.0F);
        this.setResistance(15.0F);
        this.setPicksEffectiveOn();
        this.setStepSound(soundMetalFootstep);
        this.setCreativeTab(CreativeTabs.tabRedstone);
        this.setUnlocalizedName(tier.key);
        this.setTextureName("nightmare:" + tier.key);
    }

    @Override public String getModId() { return "nightmare"; }
    @Override public TileEntity createNewTileEntity(World world) { return new EventCondenserTileEntity(); }
    @Override public int damageDropped(int meta) { return 0; }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float a, float b, float c) {
        if (world.isRemote) return true;
        if (world.getBlockTileEntity(x, y, z) instanceof EventCondenserTileEntity condenser) {
            player.displayGUIChest(condenser);
        }
        return true;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, int id, int meta) {
        if (!world.isRemote && world.getBlockTileEntity(x, y, z) instanceof EventCondenserTileEntity condenser) {
            for (int i = 0; i < condenser.getSizeInventory(); i++) {
                ItemStack stack = condenser.getStackInSlotOnClosing(i);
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
