package com.itlesports.nightmaremode.expansion;

import btw.community.nightmaremode.NightmareMode;
import com.itlesports.nightmaremode.agriculture.JourneyFlower;
import com.itlesports.nightmaremode.crafting.manager.BrewingStandRecipeManager;
import com.itlesports.nightmaremode.crafting.recipe.types.CompoundBrewingRecipe;
import com.itlesports.nightmaremode.item.NMItems;
import com.itlesports.nightmaremode.skill.NMSkillNodes;
import com.itlesports.nightmaremode.skill.SkillLockedCrafting;
import net.minecraft.src.*;

import static com.itlesports.nightmaremode.crafting.recipe.types.CisternCompoundRecipe.*;

/** Ordinary glass-bottle products; the existing permanent infusion recipe transfers the brewer's mark. */
public final class ExpeditionInfusions {
    private static final String MARK = "nmExpeditionBrew";
    private static final String MINER = "miner";
    private static final String FIREWALKER = "firewalker";
    private static final String RIME = "rime";
    private static final String WAYFARER = "wayfarer";

    private ExpeditionInfusions() {}

    public static void register() {
        add("miner_angler", MINER, NIGHT_BASE, NMItems.anglerfish, new ItemStack(NMItems.quartzDust), null);
        add("miner_glow", MINER, NIGHT_BASE, JourneyFlower.GLOW_FLOWER.flower, new ItemStack(NMItems.quartzDust), null);
        hot("dry_leaf", JourneyFlower.DRY_LEAF.flower);
        hot("magma_blossom", JourneyFlower.MAGMA_BLOSSOM.flower);
        add("rime_relief", RIME, POTION_BASE, JourneyFlower.RIME_BELL.flower, new ItemStack(Item.snowball), null);
        add("wayfarer", WAYFARER, POTION_BASE, JourneyFlower.WATERLEAF.flower,
                new ItemStack(JourneyFlower.PINKBELL.flower), new ItemStack(Item.feather));
    }

    private static void hot(String suffix, Item herb) {
        add("firewalker_ice_" + suffix, FIREWALKER, FIRE_BASE, herb, new ItemStack(Block.ice), null);
        add("firewalker_snow_" + suffix, FIREWALKER, FIRE_BASE, herb, new ItemStack(Item.snowball), null);
    }

    private static void add(String id, String kind, String base, Item ingredient, ItemStack modifier, ItemStack reagent) {
        ItemStack brew = new ItemStack(Item.potion, 1, MINER.equals(kind) ? 8198 : (FIREWALKER.equals(kind) || RIME.equals(kind)) ? 8195 : 8194);
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString(MARK, kind);
        tag.setTag("CustomPotionEffects", effects(kind));
        brew.setTagCompound(tag);
        brew.setItemName(label(brew));
        CompoundBrewingRecipe recipe = new CompoundBrewingRecipe("journey_" + id, base, brew,
                new ItemStack(ingredient), modifier, reagent, new ItemStack(Item.glassBottle));
        BrewingStandRecipeManager.instance.addRecipe(recipe);
        SkillLockedCrafting.requireWorldSkills(recipe, NMSkillNodes.BRING_BREW_POWDER_8);
    }

    private static NBTTagList effects(String kind) {
        NBTTagList list = new NBTTagList();
        if (MINER.equals(kind)) {
            effect(list, Potion.digSpeed);
            effect(list, Potion.nightVision);
        } else if (FIREWALKER.equals(kind) || RIME.equals(kind)) effect(list, Potion.fireResistance);
        else if (WAYFARER.equals(kind)) effect(list, Potion.moveSpeed);
        return list;
    }

    private static void effect(NBTTagList list, Potion potion) {
        list.appendTag(new PotionEffect(potion.id, 1800, 0).writeCustomPotionEffectToNBT(new NBTTagCompound()));
    }

    private static String mark(ItemStack stack) {
        return stack == null || !stack.hasTagCompound() ? "" : stack.getTagCompound().getString(MARK);
    }

    public static String label(ItemStack stack) {
        return switch (mark(stack)) {
            case MINER -> "Miner's Tonic";
            case FIREWALKER -> "Firewalker's Draft";
            case RIME -> "Heat-Relief Tonic";
            case WAYFARER -> "Wayfarer's Draught";
            default -> null;
        };
    }

    public static void transfer(ItemStack source, ItemStack result) {
        if (label(source) == null || source.getItem() != Item.potion || result == null || !result.hasTagCompound()
                || (result.getItem() != NMItems.steelBottle && result.getItem() != NMItems.phaseSteelBottle)) return;
        String kind = mark(source);
        result.getTagCompound().setString(MARK, kind);
        result.getTagCompound().setTag("WaterInfusion", effects(kind));
    }

    public static void sip(ItemStack vessel, EntityPlayer player) {
        if (player.worldObj.isRemote) return;
        switch (mark(vessel)) {
            case FIREWALKER, RIME -> {
                player.setData(NightmareMode.FIREWALKER, 1800);
                if (RIME.equals(mark(vessel)) && player.getData(NightmareMode.TEMPERATURE) > 0)
                    player.setData(NightmareMode.TEMPERATURE, 0);
            }
            case WAYFARER -> player.setData(NightmareMode.WAYFARER, 1800);
        }
    }

    public static void tick(EntityPlayer player) {
        if (player.worldObj.isRemote) return;
        int fire = player.getData(NightmareMode.FIREWALKER);
        int step = player.getData(NightmareMode.WAYFARER);
        if (fire > 0) player.setData(NightmareMode.FIREWALKER, player.isPotionActive(Potion.fireResistance) ? fire - 1 : 0);
        if (step > 0) player.setData(NightmareMode.WAYFARER, player.isPotionActive(Potion.moveSpeed) ? step - 1 : 0);
    }

    public static boolean cooling(EntityPlayer player) {
        return player.getData(NightmareMode.FIREWALKER) > 0 && player.isPotionActive(Potion.fireResistance);
    }

    public static boolean lightStep(EntityPlayer player) {
        return player.getData(NightmareMode.WAYFARER) > 0 && player.isPotionActive(Potion.moveSpeed);
    }
}
