package com.itlesports.nightmaremode.item.items;

import api.block.MechanicalBlock;
import btw.block.blocks.GearBoxBlock;
import btw.block.blocks.MillstoneBlock;
import com.itlesports.nightmaremode.agriculture.ChunkPollutionManager;
import com.itlesports.nightmaremode.block.blocks.BlockBatchGovernor;
import com.itlesports.nightmaremode.block.blocks.BlockCisternDrain;
import com.itlesports.nightmaremode.block.blocks.BlockCisternInterface;
import com.itlesports.nightmaremode.block.blocks.BlockCisternStirrer;
import com.itlesports.nightmaremode.block.blocks.CisternBlock;
import com.itlesports.nightmaremode.block.tileEntities.ExpeditionAirPumpTileEntity;
import com.itlesports.nightmaremode.block.tileEntities.SolarCabinetTileEntity;
import com.itlesports.nightmaremode.item.items.template.NMItem;
import com.itlesports.nightmaremode.mechanical.MechanicalStressManager;
import com.itlesports.nightmaremode.network.InspectionChat;
import net.minecraft.src.Block;
import net.minecraft.src.ChatMessageComponent;
import net.minecraft.src.EntityPlayer;
import net.minecraft.src.ItemStack;
import net.minecraft.src.TileEntity;
import net.minecraft.src.World;

public class ItemMechanicalWrench extends NMItem {
    public ItemMechanicalWrench(int itemId) {
        super(itemId);
        this.setMaxStackSize(1);
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
                             int side, float clickX, float clickY, float clickZ) {
        return inspect(player, world, x, y, z);
    }

    public static boolean inspect(EntityPlayer player, World world, int x, int y, int z) {
        Block block = Block.blocksList[world.getBlockId(x, y, z)];
        if (block == null) return false;

        if (block instanceof CisternBlock || block instanceof BlockCisternInterface
                || block instanceof BlockCisternDrain || block instanceof BlockCisternStirrer
                || block instanceof BlockBatchGovernor) {
            if (!world.isRemote) block.onBlockActivated(world, x, y, z, player, 1, 0.5F, 0.5F, 0.5F);
            return true;
        }

        if (MechanicalStressManager.isInspectableNetworkBlock(block)) {
            if (!world.isRemote) {
                MechanicalStressManager.StressReport report = MechanicalStressManager.inspectNetwork(world, x, y, z);
                String text = report.powered()
                        ? "Mechanical network: " + report.stress() + " / " + report.capacity() + " SU | sources: "
                                + report.sources() + (report.overloaded() ? " | OVERLOADED" : "")
                        : "Mechanical network: unpowered | connected load: " + report.stress() + " SU";
                if (block instanceof GearBoxBlock) {
                    MechanicalStressManager.GearboxStressReport gearbox = MechanicalStressManager.inspectGearbox(world, x, y, z);
                    text += gearbox.powered()
                            ? "\nGearbox stress: " + gearbox.stress() + " / " + gearbox.limit() + " SU | local load: "
                                    + gearbox.localLoad() + " | nearest source: " + gearbox.nearestSourceDistance()
                                    + " gearbox(es) | nearby sources: " + gearbox.supportingSources()
                            : "\nGearbox stress: unpowered | local load: " + gearbox.localLoad() + " SU";
                }
                InspectionChat.send(player, text);
            }
            return true;
        }

        String pollution = ChunkPollutionManager.getSourceDescription(world, x, y, z);
        if (pollution != null || block instanceof MechanicalBlock || block instanceof MillstoneBlock) {
            if (world.isRemote) return true;
            ChatMessageComponent stats = new ChatMessageComponent();
            TileEntity tile = world.getBlockTileEntity(x, y, z);
            if (tile instanceof SolarCabinetTileEntity cabinet) {
                int inputs = cabinet.getStackInSlot(0) == null ? 0 : cabinet.getStackInSlot(0).stackSize;
                int outputs = cabinet.getStackInSlot(1) == null ? 0 : cabinet.getStackInSlot(1).stackSize;
                String key = cabinet.isWorkingNow() ? "solar.status.active"
                        : cabinet.isDiamond() ? "solar.status.idle.diamond" : "solar.status.idle";
                stats.addFormatted(key, inputs, outputs, cabinet.credited(), cabinet.secondsRequired()).addText("\n");
            } else if (tile instanceof ExpeditionAirPumpTileEntity pump) {
                stats.addFormatted(pump.isFieldActive() ? "airpump.gauge.active" : "airpump.gauge.idle",
                        pump.pressure(), ExpeditionAirPumpTileEntity.MAX, ExpeditionAirPumpTileEntity.OXYGEN_FIELD_RADIUS)
                        .addText("\n");
            }
            if (pollution != null) stats.addText(pollution);
            if (block instanceof MechanicalBlock) {
                if (pollution != null) stats.addText("\n");
                stats.addText(block.getLocalizedName() + " stress cost: " + MechanicalStressManager.getStressCost(block) + " SU");
            }
            InspectionChat.send(player, stats);
            return true;
        }
        return false;
    }
}
