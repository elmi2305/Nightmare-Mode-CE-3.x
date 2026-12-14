package com.itlesports.nightmaremode.item.items;

import api.item.items.SeedItem;
import com.itlesports.nightmaremode.util.interfaces.INetherItem;

public final class NativeCropSeeds extends SeedItem implements INetherItem {
    public NativeCropSeeds(int id, int crop, String name) {
        super(id, crop);
        setTextureName("nightmare:" + name);
        setUnlocalizedName(name);
    }
}
