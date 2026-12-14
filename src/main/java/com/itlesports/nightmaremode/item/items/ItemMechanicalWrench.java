package com.itlesports.nightmaremode.item.items;

import api.block.MechanicalBlock;
import btw.block.blocks.GearBoxBlock;
import btw.block.blocks.MillstoneBlock;
import com.itlesports.nightmaremode.block.blocks.CisternBlock;
import com.itlesports.nightmaremode.block.blocks.BlockCisternInterface;
import com.itlesports.nightmaremode.block.blocks.BlockCisternDrain;
import com.itlesports.nightmaremode.block.blocks.BlockCisternStirrer;
import com.itlesports.nightmaremode.item.items.template.NMItem;
import com.itlesports.nightmaremode.mechanical.MechanicalStressManager;
import com.itlesports.nightmaremode.agriculture.ChunkPollutionManager;
import net.minecraft.src.Block;
import net.minecraft.src.EntityPlayer;
import net.minecraft.src.ItemStack;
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
                || block instanceof BlockCisternDrain || block instanceof BlockCisternStirrer) {
            if (!world.isRemote) {
                block.onBlockActivated(world, x, y, z, player, 1, 0.5F, 0.5F, 0.5F);
                if (world.getBlockTileEntity(x, y, z) instanceof com.itlesports.nightmaremode.block.tileEntities.CisternTileEntity cistern) {
                    String heatName = switch (cistern.getHeatLevel()) {
                        case 1 -> "Warm (1)";
                        case 2 -> "Hot (2)";
                        case 3 -> "Intense (3)";
                        default -> "Ambient (0)";
                    };
                    player.addChatMessage("Cistern heat: " + heatName
                            + " | stirs: " + cistern.getStirProgress()
                            + " | fluid: " + com.itlesports.nightmaremode.block.tileEntities.CisternTileEntity.getFluidDisplayName(cistern.getFluid())
                            + (cistern.getCurrentRecipeDuration() > 0
                                ? " | progress: " + (cistern.getProcessingTime() * 100 / Math.max(1, cistern.getCurrentRecipeDuration())) + "%"
                                : ""));
                }
            }
            return true;
        }

        String pollution = ChunkPollutionManager.getSourceDescription(world, x, y, z);
        if (pollution != null && !world.isRemote) {
            player.addChatMessage(pollution);
        }

        if (MechanicalStressManager.isInspectableNetworkBlock(block)) {
            if (!world.isRemote) {
                MechanicalStressManager.StressReport report =
                        MechanicalStressManager.inspectNetwork(world, x, y, z);
                if (report.powered()) {
                    player.addChatMessage("Mechanical network: " + report.stress() + " / "
                            + report.capacity() + " SU | sources: " + report.sources()
                            + (report.overloaded() ? " | OVERLOADED" : ""));
                } else {
                    player.addChatMessage("Mechanical network: unpowered | connected load: "
                            + report.stress() + " SU");
                }
                if (block instanceof GearBoxBlock) {
                    MechanicalStressManager.GearboxStressReport gearbox =
                            MechanicalStressManager.inspectGearbox(world, x, y, z);
                    if (gearbox.powered()) {
                        player.addChatMessage("Gearbox stress: " + gearbox.stress() + " / "
                                + gearbox.limit() + " SU | local load: " + gearbox.localLoad()
                                + " | nearest source: " + gearbox.nearestSourceDistance() + " gearbox(es)"
                                + " | nearby sources: " + gearbox.supportingSources());
                    } else {
                        player.addChatMessage("Gearbox stress: unpowered | local load: "
                                + gearbox.localLoad() + " SU");
                    }
                }
            }
            return true;
        }

        if (pollution != null) return true;

        // always consume wrench clicks on millstones so the tool cannot be inserted
        if (block instanceof MillstoneBlock) return true;

        if (block instanceof MechanicalBlock) {
            if (!world.isRemote) {
                player.addChatMessage(block.getLocalizedName() + " stress cost: "
                        + MechanicalStressManager.getStressCost(block) + " SU");
            }
            return true;
        }
        return false;
    }
}
