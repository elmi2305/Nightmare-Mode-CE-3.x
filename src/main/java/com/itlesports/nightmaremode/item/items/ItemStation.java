package com.itlesports.nightmaremode.item.items;

import com.itlesports.nightmaremode.block.blocks.templates.NMPlaceAsBlockItem;
import com.itlesports.nightmaremode.util.interfaces.INetherItem;
import net.minecraft.src.*;

public class ItemStation extends NMPlaceAsBlockItem {
    private final Block station;

    private ItemStation(Block block) {
        super(block.blockID - 256, block.blockID);
        station = block;
        setTextureName("nightmare:" + block.getUnlocalizedName().substring("tile.".length()));
        setCreativeTab(CreativeTabs.tabBrewing);
    }

    // use the original item id for placement, recipes, drops and pick block.
    public static void register(Block block, boolean nether) {
        block.setCreativeTab(null);
        Item.itemsList[block.blockID] = nether ? new NetherStation(block) : new ItemStation(block);
    }

    @Override public String getUnlocalizedName() { return station.getUnlocalizedName(); }
    @Override public String getUnlocalizedName(ItemStack stack) { return getUnlocalizedName(); }

    private static final class NetherStation extends ItemStation implements INetherItem {
        private NetherStation(Block block) { super(block); }
    }
}
