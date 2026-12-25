package com.itlesports.nightmaremode.util;

import net.minecraft.src.EnumChatFormatting;
import net.minecraft.src.ResourceLocation;

import java.util.Random;

public enum ChristmasPresentRarity {
    COMMON(0, 120, "Common", EnumChatFormatting.GREEN, 0x2E9E3C, 0xE63939, "nightmare:textures/entity/present_common.png"),
    UNCOMMON(1, 90, "Uncommon", EnumChatFormatting.AQUA, 0x2F8CE6, 0xE6F2FF, "nightmare:textures/entity/present_uncommon.png"),
    RARE(2, 60, "Rare", EnumChatFormatting.BLUE, 0x7A3BE6, 0xFFD83D, "nightmare:textures/entity/present_rare.png"),
    EPIC(3, 40, "Epic", EnumChatFormatting.RED, 0xD92626, 0xFFD83D, "nightmare:textures/entity/present_epic.png"),
    LEGENDARY(4, 25, "Legendary", EnumChatFormatting.LIGHT_PURPLE, 0xF5C22A, 0xFFFFFF, "nightmare:textures/entity/present_legendary.png"),
    MYTHICAL(5, 15, "Mythical", EnumChatFormatting.GOLD, 0x1A1826, 0x3DF5FF, "nightmare:textures/entity/present_mythical.png");

    private final int id;
    private final long lifetimeTicks;
    private final String displayName;
    private final EnumChatFormatting chatColor;
    private final int primaryColor;
    private final int ribbonColor;
    private final ResourceLocation texture;

    ChristmasPresentRarity(int id, int lifetimeMinutes, String displayName, EnumChatFormatting chatColor, int primaryColor, int ribbonColor, String texturePath) {
        this.id = id;
        this.lifetimeTicks = lifetimeMinutes * 60L * 20L;
        this.displayName = displayName;
        this.chatColor = chatColor;
        this.primaryColor = primaryColor;
        this.ribbonColor = ribbonColor;
        this.texture = new ResourceLocation(texturePath);
    }

    public int getId() {
        return this.id;
    }

    public long getLifetimeTicks() {
        return this.lifetimeTicks;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public EnumChatFormatting getChatColor() {
        return this.chatColor;
    }

    public int getPrimaryColor() {
        return this.primaryColor;
    }

    public int getRibbonColor() {
        return this.ribbonColor;
    }

    public ResourceLocation getTexture() {
        return this.texture;
    }

    public static ChristmasPresentRarity fromId(int id) {
        ChristmasPresentRarity[] vals = values();
        if (id < 0 || id >= vals.length) {
            return COMMON;
        }
        return vals[id];
    }

    public static ChristmasPresentRarity rollSpawnRarity(Random rand, boolean isNight) {
        int roll = rand.nextInt(1000);
        if (isNight) {
            if (roll < 480) return COMMON;      // 48.0%
            if (roll < 760) return UNCOMMON;    // 28.0%
            if (roll < 900) return RARE;        // 14.0%
            if (roll < 965) return EPIC;        // 6.5%
            if (roll < 992) return LEGENDARY;   // 2.7%
            return MYTHICAL;                    // 0.8%
        } else {
            if (roll < 640) return COMMON;      // 64.0%
            if (roll < 870) return UNCOMMON;    // 23.0%
            if (roll < 960) return RARE;        // 9.0%
            if (roll < 990) return EPIC;        // 3.0%
            if (roll < 998) return LEGENDARY;   // 0.8%
            return MYTHICAL;                    // 0.2%
        }
    }
}
