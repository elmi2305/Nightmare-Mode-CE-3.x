package com.itlesports.nightmaremode.block.blocks;

import com.itlesports.nightmaremode.block.tileEntities.BatchGovernorTileEntity;
import com.itlesports.nightmaremode.item.items.ItemMechanicalWrench;
import com.itlesports.nightmaremode.util.BatchDrive;
import com.itlesports.nightmaremode.network.InspectionChat;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;

public final class BlockBatchGovernor extends BlockContainer {
    @Environment(EnvType.CLIENT)
    private Icon faceIcon;
    @Environment(EnvType.CLIENT)
    private Icon doneIcon;

    public BlockBatchGovernor(int id) {
        super(id, Material.iron);
        this.setHardness(3.0F);
        this.setResistance(8.0F);
        this.setPicksEffectiveOn();
        this.setStepSound(soundMetalFootstep);
        this.setCreativeTab(CreativeTabs.tabRedstone);
        this.setUnlocalizedName("ifhyBatchGovernor");
        this.setTextureName("nightmare:ifhyBatchGovernor");
    }

    @Override
    public String getModId() {
        return "nightmare";
    }

    @Override
    public TileEntity createNewTileEntity(World world) {
        return new BatchGovernorTileEntity();
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int face, float hitX, float hitY, float hitZ, int metadata) {
        return BatchDrive.direction(face);
    }

    @Override
    public boolean canProvidePower() {
        return true;
    }

    @Override
    public int isProvidingWeakPower(IBlockAccess world, int x, int y, int z, int side) {
        return (world.getBlockMetadata(x, y, z) & 8) == 0 ? 0 : 15;
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
        ItemStack held = player.getHeldItem();
        boolean wrench = held != null && held.getItem() instanceof ItemMechanicalWrench;
        if (held != null && !wrench) return false;
        if (world.isRemote) return true;
        if (!(world.getBlockTileEntity(x, y, z) instanceof BatchGovernorTileEntity governor)) return true;

        if (wrench) {
            ChatMessageComponent stats = new ChatMessageComponent();
            if (!player.isSneaking()) {
                governor.turn();
                stats.addKey("governor.turn").addText("\n");
            }
            stats.addKey("governor.facing." + (world.getBlockMetadata(x, y, z) & 3))
                    .addText("\n").addFormatted("governor.link." + governor.link(), governor.count(), governor.goal());
            InspectionChat.send(player, stats);
        } else if (player.isSneaking()) {
            governor.reset(side == 1);
        }
        return true;
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void registerIcons(IconRegister register) {
        super.registerIcons(register);
        this.faceIcon = register.registerIcon("nightmare:ifhyBatchGovernorFace");
        this.doneIcon = register.registerIcon("nightmare:ifhyBatchGovernorDone");
    }

    @Override
    @Environment(EnvType.CLIENT)
    public Icon getIcon(int side, int meta) {
        if (side == BatchDrive.front(meta + 2)) return this.faceIcon;
        return (meta & 8) != 0 ? this.doneIcon : this.blockIcon;
    }
}
