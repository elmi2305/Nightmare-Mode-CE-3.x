package com.itlesports.nightmaremode.crafting.recipe.types;

import net.minecraft.src.ItemStack;

public final class CisternCompoundRecipe extends CisternRecipe {
    public static final int BATCH_UNITS = 4;
    public static final int STAND_CAPACITY = 12;
    public static final String POTION_BASE = "potion_base";
    public static final String NIGHT_BASE = "night_base";
    public static final String FIRE_BASE = "fire_base";
    public static final String BITTER_BASE = "bitter_base";

    public static final String ETCHING_BATH = "etching_bath";
    public static final String CARBON_SUSPENSION = "carbon_suspension";

    private final String id;
    private final String compound;
    private String bath = "";

    public CisternCompoundRecipe inBath(String input) {
        if (input == null || networkId(input) == 0 || producesCompound()) {
            throw new IllegalArgumentException("Expected a known bath for a material recipe");
        }
        this.bath = input;
        return this;
    }

    public String requiredBath() { return this.bath; }
    public boolean acceptsBath(String held) { return this.bath.isEmpty() || this.bath.equals(held); }

    public CisternCompoundRecipe(String compound, ItemStack[] inputs, int fluid, int heat, int stirs, int duration) {
        this(compound, compound, inputs, fluid, heat, stirs, duration, new ItemStack[0]);
    }

    public CisternCompoundRecipe(String id, ItemStack[] inputs, int fluid, int heat, int stirs, int duration,
                                 ItemStack[] outputs) {
        this(id, "", inputs, fluid, heat, stirs, duration, outputs);
    }

    private CisternCompoundRecipe(String id, String compound, ItemStack[] inputs, int fluid, int heat, int stirs,
                                  int duration, ItemStack[] outputs) {
        super(inputs, fluid, heat, stirs, duration, outputs);
        this.id = id;
        this.compound = compound;
        this.setConsumesFluid();
    }

    public static CisternCompoundRecipe alternative(String id, String compound, ItemStack[] inputs,
                                                     int fluid, int heat, int stirs, int duration) {
        return new CisternCompoundRecipe(id, compound, inputs, fluid, heat, stirs, duration, new ItemStack[0]);
    }

    public String id() { return this.id; }
    public String compound() { return this.compound; }
    public boolean producesCompound() { return !this.compound.isEmpty(); }

    public static String displayName(String compound) {
        return switch (compound) {
            case POTION_BASE -> "Potion Base";
            case NIGHT_BASE -> "Night Base";
            case FIRE_BASE -> "Fire Base";
            case BITTER_BASE -> "Bitter Base";
            case ETCHING_BATH -> "Etching Bath";
            case CARBON_SUSPENSION -> "Carbon Suspension";
            default -> "Empty";
        };
    }

    public static int tint(String compound) {
        return switch (compound) {
            case NIGHT_BASE -> 0x7e79ce;
            case FIRE_BASE -> 0xf58347;
            case BITTER_BASE -> 0x91ab55;
            case ETCHING_BATH -> 0x53bab0;
            case CARBON_SUSPENSION -> 0x666483;
            default -> 0x67bdb7;
        };
    }

    public static int networkId(String compound) {
        return switch (compound) {
            case POTION_BASE -> 1;
            case NIGHT_BASE -> 2;
            case FIRE_BASE -> 3;
            case BITTER_BASE -> 4;
            case ETCHING_BATH -> 5;
            case CARBON_SUSPENSION -> 6;
            default -> 0;
        };
    }

    public static String fromNetworkId(int id) {
        return switch (id) {
            case 1 -> POTION_BASE;
            case 2 -> NIGHT_BASE;
            case 3 -> FIRE_BASE;
            case 4 -> BITTER_BASE;
            case 5 -> ETCHING_BATH;
            case 6 -> CARBON_SUSPENSION;
            default -> "";
        };
    }
}
