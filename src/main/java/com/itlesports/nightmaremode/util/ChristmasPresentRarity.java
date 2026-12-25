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
        int roll = rand.nextInt(100);
        if (isNight) {
            if (roll < 24) return COMMON;
            if (roll < 49) return UNCOMMON;
            if (roll < 71) return RARE;
            if (roll < 86) return EPIC;
            if (roll < 96) return LEGENDARY;
            return MYTHICAL;
        } else {
            if (roll < 46) return COMMON;
            if (roll < 72) return UNCOMMON;
            if (roll < 87) return RARE;
            if (roll < 95) return EPIC;
            if (roll < 99) return LEGENDARY;
            return MYTHICAL;
        }
    }
}
