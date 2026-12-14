package com.itlesports.nightmaremode.item.items;

import btw.block.tileentity.HopperTileEntity;
import btw.item.BTWItems;
import btw.item.BTWTags;
import com.itlesports.nightmaremode.agriculture.JourneyFlower;
import com.itlesports.nightmaremode.block.NMBlocks;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.item.items.template.NMItem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.src.*;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/** Non-transforming inlet screens. Do not add to Filtering.hopperFilters:
 * BTW validates that its combined tag is the exact union of seven processing filters. */
public final class WorkshopFilter extends NMItem {
    public enum Kind { SLAG, ORE, BOTANY }
    private final Kind kind;
    private final String path;
    @Environment(EnvType.CLIENT) private Icon installedIcon;

    public WorkshopFilter(int id, String name, Kind kind) {
        super(id);
        this.kind = kind;
        this.path = "nightmare:" + name;
        setUnlocalizedName(name);
        setTextureName(path);
        setCreativeTab(CreativeTabs.tabRedstone);
        setMaxStackSize(1);
    }

    @Environment(EnvType.CLIENT)
    public void registerScreen(IconRegister icons) {
        installedIcon = icons.registerIcon(path);
    }

    @Override @Environment(EnvType.CLIENT)
    public Icon getHopperFilterIcon() {
        return installedIcon;
    }

    public static WorkshopFilter installed(HopperTileEntity hopper) {
        ItemStack screen = hopper.getStackInSlot(18);
        return screen != null && screen.stackSize == 1 && screen.getItem() instanceof WorkshopFilter f ? f : null;
    }

    public static boolean accepts(HopperTileEntity hopper, ItemStack stack) {
        WorkshopFilter screen = installed(hopper);
        return screen == null || screen.allows(stack);
    }

    public boolean allows(ItemStack stack) {
        if (stack == null || stack.stackSize < 1 || stack.getItem() == null) return false;
        Item item = stack.getItem();
        return switch (kind) {
            case SLAG -> item == NMItems.refinementWaste || item == NMItems.failedDiamondRefinement
                    || item == NMItems.failedCobaltPrecipitation
                    || item == NMItems.ash || item == BTWItems.dung;
            case ORE -> Catalog.minerals.contains(item) || BTWTags.ores.test(stack, true)
                    || BTWTags.rawOres.test(stack, true) || BTWTags.metalIngots.test(stack, true)
                    || BTWTags.nuggets.test(stack, true);
            case BOTANY -> item instanceof NativeCropSeeds || Catalog.plants.contains(item)
                    || BTWTags.seeds.test(stack, true) || BTWTags.saplings.test(stack, true)
                    || BTWTags.flowers.test(stack, true);
        };
    }

    /** Resolve once after item and block bootstrap; no fuzzy matching of localized names. */
    private static final class Catalog {
        static final Set<Item> minerals = Collections.newSetFromMap(new IdentityHashMap<>());
        static final Set<Item> plants = Collections.newSetFromMap(new IdentityHashMap<>());
        static {
            Collections.addAll(minerals, BTWItems.goldOrePile, BTWItems.ironOrePile, BTWItems.coalDust,
                    BTWItems.hellfireDust, BTWItems.soulDust, Item.redstone, Item.glowstone,
                    NMItems.nickelRawRock, NMItems.nickelCrushedRock, NMItems.lithiumRaw, NMItems.diamondBearingRock,
                    NMItems.crackedDiamondBearingRock, NMItems.rawPlatinum, NMItems.rawAzureStone,
                    NMItems.rawMercuryCrystal, NMItems.tungstenChunk, NMItems.pureTungstenChunk,
                    NMItems.vulcaniteIngot, NMItems.borealiteIngot,
                    NMItems.rawVulcanite, NMItems.rawBorealite, NMItems.tempersteelIngot,
                    NMItems.crushedTungsten, NMItems.aetherChunk, NMItems.netherrackChunk, NMItems.quartzDust,
                    NMItems.tungstenDust, NMItems.tungstenPowder, NMItems.mercuryPowder, NMItems.enderDust,
                    NMItems.enderShellPowder, NMItems.crystalPowder, NMItems.endstonePowder, NMItems.obsidianPowder,
                    NMItems.washedEmeraldPowder, NMItems.tungstenNugget, NMItems.aetherNugget,
                    NMItems.carbonIronNugget, NMItems.platinumIngot, NMItems.refinedDiamondIngot,
                    NMItems.bloodIngot, NMItems.darkIngot, NMItems.aetherIngot, NMItems.carbonPlate,
                    NMItems.cobaltIngot, NMItems.cobaltPlate, NMItems.nickelIngot, NMItems.nickelPlate,
                    NMItems.tungstenIngot, NMItems.tungstenPlate, NMItems.phaseSteelIngot, NMItems.phaseSteelPlate,
                    NMItems.carbonIronIngot, NMItems.carbonIronPlate, NMItems.reinforcedIronIngot, NMItems.reinforcedIronPlate,
                    NMItems.quartzglassIngot, NMItems.quartzglassPlate, NMItems.verdantIngot, NMItems.verdantPlate,
                    NMItems.blackglassIngot, NMItems.blackglassPlate, NMItems.coresteelIngot, NMItems.coresteelPlate,
                    NMItems.deadzoneAlloyIngot, NMItems.deadzoneAlloyPlate, NMItems.signalAlloyIngot, NMItems.signalAlloyPlate,
                    NMItems.azureCeramicIngot, NMItems.azureCeramicPlate, NMItems.prismaticIngot, NMItems.prismaticPlate,
                    NMItems.sealedQuicksilverIngot, NMItems.sealedQuicksilverPlate, NMItems.endstoneIngot, NMItems.endstonePlate);
            for (Block ore : new Block[]{NMBlocks.steelOre, NMBlocks.nickelOre, NMBlocks.lithiumOre, NMBlocks.potashOre,
                    NMBlocks.vulcaniteOre, NMBlocks.borealiteOre,
                    NMBlocks.tungstenOre, NMBlocks.aquamarineOre, NMBlocks.denseNetherrackCoreOre, NMBlocks.deadzoneShardOre,
                    NMBlocks.mercuryOre, NMBlocks.platinumOre, NMBlocks.nickelOreNode, NMBlocks.lithiumOreNode,
                    NMBlocks.coalOreNode, NMBlocks.tungstenOreNode, NMBlocks.mercuryOreNode, NMBlocks.denseNetherrackCoreNode}) {
                if (ore != null) minerals.add(Item.itemsList[ore.blockID]);
            }
            Collections.addAll(plants, BTWItems.hemp, BTWItems.hempFibers, NMItems.washedHemp, NMItems.plantFiber,
                    NMItems.driedPlantFiber, NMItems.paleRootSeeds, NMItems.grassSeeds, NMItems.soulPetals);
            for (JourneyFlower flower : JourneyFlower.values()) {
                plants.add(flower.flower);
                plants.add(flower.seeds);
            }
        }
    }
}
