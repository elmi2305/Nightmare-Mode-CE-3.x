package com.itlesports.nightmaremode.item;

import btw.crafting.recipe.RecipeManager;
import btw.item.BTWTags;
import com.itlesports.nightmaremode.item.items.ItemAlloyArmor;
import com.itlesports.nightmaremode.item.items.ItemAlloyAxe;
import com.itlesports.nightmaremode.item.items.ItemAlloyHoe;
import com.itlesports.nightmaremode.item.items.ItemAlloyPickaxe;
import com.itlesports.nightmaremode.item.items.ItemAlloyScythe;
import com.itlesports.nightmaremode.item.items.ItemAlloyShovel;
import com.itlesports.nightmaremode.item.items.ItemAlloySword;
import com.itlesports.nightmaremode.item.items.ItemLateGameMaterial;
import com.itlesports.nightmaremode.skill.NMSkillNodes;
import com.itlesports.nightmaremode.skill.SkillNode;
import com.itlesports.nightmaremode.skill.SkillRecipeGates;
import com.itlesports.nightmaremode.skill.SkillLockedCrafting;
import com.itlesports.nightmaremode.util.ArmorSetHelper;
import net.minecraft.src.Block;
import net.minecraft.src.CreativeTabs;
import net.minecraft.src.DamageSource;
import net.minecraft.src.EntityFireball;
import net.minecraft.src.EntityLivingBase;
import net.minecraft.src.EnumToolMaterial;
import net.minecraft.src.Item;
import net.minecraft.src.ItemStack;

import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Supplier;

public enum JourneyAlloys {
    COBALT("Cobalt", 2648, 3606, 0, () -> ingot(NMItems.cobaltIngot), () -> NMItems.cobaltPlate,
            () -> NMSkillNodes.BRING_COBALT_PLATE_8, ToolTier.DIAMOND, 4200, 1.22F, 5.5F, 12),
    PLATINUM("Platinum", 4070, 3902, 0, () -> ingot(NMItems.platinumIngot), () -> NMItems.platinumIngot,
            () -> NMSkillNodes.BRING_PLATINUM_INGOT_4, ToolTier.DIAMOND, 1350, 0.92F, 5.0F, 16),
    NICKEL("Nickel", 4071, 3908, 0, () -> ingot(NMItems.nickelIngot), () -> NMItems.nickelPlate,
            () -> NMSkillNodes.BRING_NICKEL_PLATE_4, ToolTier.IRON, 700, 1.12F, 3.5F, 10),
    CARBON_IRON("CarbonIron", 4072, 3914, 0, () -> ingot(NMItems.carbonIronIngot), () -> NMItems.carbonIronPlate,
            () -> NMSkillNodes.BRING_CARBON_IRON_PLATE_8, ToolTier.IRON, 1050, 0.92F, 4.5F, 5),
    REINFORCED_IRON("ReinforcedIron", 4073, 3920, 0, () -> ingot(NMItems.reinforcedIronIngot), () -> NMItems.reinforcedIronPlate,
            () -> NMSkillNodes.BRING_REINFORCED_IRON_PLATE_32, ToolTier.IRON, 2100, 0.85F, 4.75F, 8),
    TUNGSTEN("Tungsten", 4074, -1, 0, () -> ingot(NMItems.tungstenIngot), () -> NMItems.tungstenPlate,
            () -> NMSkillNodes.BRING_TUNGSTEN_PLATE_8, ToolTier.IRON, 3200, 1.0F, 4.5F, 14),
    QUARTZGLASS("Quartzglass", 4075, 3926, 0, () -> ingot(NMItems.quartzglassIngot), () -> NMItems.quartzglassPlate,
            () -> NMSkillNodes.BRING_QUARTZGLASS_PLATE_8, ToolTier.IRON, 550, 1.40F, 3.75F, 14),
    VERDANT("Verdant", 4076, 3932, Tool.PICKAXE.flag | Tool.SWORD.flag, () -> ingot(NMItems.verdantIngot), () -> NMItems.verdantPlate,
            () -> NMSkillNodes.BRING_VERDANT_PLATE_4, ToolTier.IRON, 4000, 0.76F, 5.0F, 30),
    BLACKGLASS("Blackglass", 4077, 3938, Tool.SWORD.flag | Tool.SCYTHE.flag, () -> ingot(NMItems.blackglassIngot), () -> NMItems.blackglassPlate,
            () -> NMSkillNodes.BRING_BLACKGLASS_PLATE_4, ToolTier.DIAMOND, 7000, 0.78F, 5.5F, 6),
    CORESTEEL("Coresteel", 4078, 3944, Tool.PICKAXE.flag | Tool.AXE.flag | Tool.SHOVEL.flag | Tool.SWORD.flag,
            () -> ingot(NMItems.coresteelIngot), () -> NMItems.coresteelPlate, () -> NMSkillNodes.BRING_CORESTEEL_PLATE_8,
            ToolTier.DIAMOND, 18000, 1.0F, 6.0F, 10),
    DEADZONE("DeadzoneAlloy", 4079, 3950, Tool.SWORD.flag | Tool.SCYTHE.flag,
            () -> ingot(NMItems.deadzoneAlloyIngot), () -> NMItems.deadzoneAlloyPlate, () -> NMSkillNodes.BRING_DEADZONE_ALLOY_PLATE_8,
            ToolTier.SOULFORGE, 42000, 1.15F, 7.5F, 8),
    SIGNAL("SignalAlloy", 4080, 3956, 0, () -> ingot(NMItems.signalAlloyIngot), () -> NMItems.signalAlloyPlate,
            () -> NMSkillNodes.BRING_SIGNAL_ALLOY_PLATE_8, ToolTier.IRON, 1050, 1.23F, 4.0F, 12),
    AZURE("AzureCeramic", 4081, 3962, 0, () -> ingot(NMItems.azureCeramicIngot), () -> NMItems.azureCeramicPlate,
            () -> NMSkillNodes.BRING_AZURE_CERAMIC_PLATE_8, ToolTier.IRON, 600, 1.38F, 4.0F, 22),
    PRISMATIC("Prismatic", 4082, 3968, 0, () -> ingot(NMItems.prismaticIngot), () -> NMItems.prismaticPlate,
            () -> NMSkillNodes.BRING_PRISMATIC_PLATE_8, ToolTier.IRON, 1200, 1.08F, 4.5F, 26),
    PHASE_STEEL("PhaseSteel", 4083, 3974, Tool.PICKAXE.flag | Tool.AXE.flag | Tool.SHOVEL.flag | Tool.HOE.flag | Tool.SWORD.flag,
            () -> ingot(NMItems.phaseSteelIngot), () -> NMItems.phaseSteelPlate, () -> NMSkillNodes.BRING_PHASE_STEEL_PLATE_8,
            ToolTier.SOULFORGE, 36000, 1.35F, 8.0F, 16),
    QUICKSILVER("SealedQuicksilver", 4084, 3980, Tool.PICKAXE.flag | Tool.AXE.flag | Tool.SHOVEL.flag,
            () -> ingot(NMItems.sealedQuicksilverIngot), () -> NMItems.sealedQuicksilverPlate,
            () -> NMSkillNodes.BRING_SEALED_QUICKSILVER_PLATE_4, ToolTier.DIAMOND, 24000, 2.0F, 4.75F, 18),
    ENDSTONE("EndstoneCeramic", 4085, 3986, Tool.SWORD.flag,
            () -> ingot(NMItems.endstoneIngot), () -> NMItems.endstonePlate, () -> NMSkillNodes.BRING_ENDSTONE_CERAMIC_PLATE_8,
            ToolTier.SOULFORGE, 20000, 0.74F, 8.0F, 6),
    DARK("Dark", 4086, 3992, 0, () -> ingot(NMItems.darkIngot), () -> NMItems.darkIngot,
            () -> NMSkillNodes.BRING_DARK_INGOT_8, ToolTier.SOULFORGE, 32000, 0.88F, 8.0F, 12),
    REFINED_DIAMOND("RefinedDiamond", -1, 3998, 0, () -> ingot(NMItems.refinedDiamondIngot), () -> NMItems.refinedDiamondIngot,
            () -> NMSkillNodes.BRING_REFINED_DIAMOND_INGOT_AFTER_WITHER, ToolTier.SOULFORGE, 16000, 1.21F, 6.5F, 12),
    BLOOD("BloodMetal", -1, 4004, Tool.PICKAXE.flag | Tool.AXE.flag | Tool.SHOVEL.flag | Tool.HOE.flag | Tool.SWORD.flag,
            () -> ingot(NMItems.bloodIngot), () -> NMItems.bloodIngot, () -> NMSkillNodes.BRING_BLOOD_INGOT_16,
            ToolTier.DIAMOND, 18500, 1.0F, 6.5F, 14),
    // graphite already has a reversible storage block (2488), registered separately with industrial chemistry.
    GRAPHITE("Graphite", -1, 3615, 0, () -> ingot(NMItems.graphite), null,
            () -> NMSkillNodes.BRING_BREW_POWDER_8, ToolTier.IRON, 1150, 1.65F, 4.0F, 4),
    GRAVITITE("Gravitite", 4087, 4010, 0, () -> lateIngot(ItemLateGameMaterial.GRAVITITE_INGOT), null,
            () -> NMSkillNodes.BRING_GRAVITITE_INGOT_8, ToolTier.SOULFORGE, 30000, 1.65F, 5.75F, 18),
    SOLAR_QUARTZ("SolarQuartz", 4088, 4016, 0, () -> lateIngot(ItemLateGameMaterial.SOLAR_QUARTZ_INGOT), null,
            () -> NMSkillNodes.BRING_SOLAR_QUARTZ_INGOT_8, ToolTier.SOULFORGE, 30000, 1.12F, 9.0F, 12),
    ABYSS("Abyss", 4089, 4022, 0, () -> lateIngot(ItemLateGameMaterial.ABYSS_INGOT), null,
            () -> NMSkillNodes.BRING_ABYSS_INGOT_8, ToolTier.SOULFORGE, 46000, 0.86F, 8.0F, 12),
    CRYOLITE("Cryolite", 4090, 4028, 0, () -> lateIngot(ItemLateGameMaterial.CRYOLITE_INGOT), null,
            () -> NMSkillNodes.BRING_CRYOLITE_INGOT_8, ToolTier.SOULFORGE, 22000, 1.42F, 7.0F, 22),
    TEMPERSTEEL("Tempersteel", 2636, 3657, 0, () -> ingot(NMItems.tempersteelIngot), null,
            () -> NMSkillNodes.BRING_TEMPERSTEEL_INGOT_4, ToolTier.DIAMOND, 12000, 1.04F, 5.75F, 12),
    AETHER("Aether", 4091, 4034, 0, () -> ingot(NMItems.aetherIngot), () -> NMItems.aetherIngot,
            () -> NMSkillNodes.BRING_AETHER_INGOT_8, ToolTier.SOULFORGE, 34000, 1.38F, 7.5F, 25);

    private static final Map<Item, ItemStack> REPAIR_MATERIALS = new IdentityHashMap<>();
    private static final Map<Item, JourneyAlloys> ARMOR_SETS = new IdentityHashMap<>();

    public final int storageId;
    private final String texturePrefix;
    private final int firstToolId;
    private final int existingTools;
    private final Supplier<ItemStack> ingot;
    private final Supplier<Item> plate;
    private final Supplier<SkillNode> gate;
    private final ToolTier tier;
    private final int durability;
    private final float speed;
    private final float swordDamage;
    private final int enchantability;

    private final Map<Tool, Item> tools = new EnumMap<>(Tool.class);
    private Block storage;
    private Item[] armor;
    private Perk perk;
    private int newArmorPieces;

    JourneyAlloys(String name, int storageId, int firstToolId, int existingTools,
                  Supplier<ItemStack> ingot, Supplier<Item> plate, Supplier<SkillNode> gate,
                  ToolTier tier, int durability, float speed, float swordDamage, int enchantability) {
        this.texturePrefix = "ifhy" + name;
        this.storageId = storageId;
        this.firstToolId = firstToolId;
        this.existingTools = existingTools;
        this.ingot = ingot;
        this.plate = plate;
        this.gate = gate;
        this.tier = tier;
        this.durability = durability;
        this.speed = speed;
        this.swordDamage = swordDamage;
        this.enchantability = enchantability;
    }

    public String storageName() {
        return this.texturePrefix + "Block";
    }

    public void bindStorage(Block storage) {
        this.storage = storage;
    }

    public static void registerEquipment() {
        for (JourneyAlloys alloy : values()) {
            if (alloy.firstToolId >= 0) alloy.registerTools();
        }
        COBALT.registerArmor(3640, Perk.MAGNETIC_DRAW, 3500, new int[]{3, 7, 5, 2}, new int[]{2, 5, 4, 2});
        PLATINUM.registerArmor(4040, Perk.DEEP_MINING, 1700, new int[]{3, 7, 5, 2}, new int[]{1, 4, 3, 1});
        NICKEL.registerArmor(4044, Perk.LIGHT_LANDING, 1500, new int[]{2, 5}, new int[]{2, 5},
                NMItems.nickelWorkLeggings, NMItems.nickelWorkBoots);
        REFINED_DIAMOND.registerArmor(4046, Perk.MELEE_GUARD, 18000, new int[]{3, 8, 6, 3}, new int[]{4, 9, 7, 3});
        GRAPHITE.registerArmor(3621, Perk.SCOUT, 1200, new int[]{1, 4, 3, 1}, new int[]{0, 1, 1, 0});
        GRAVITITE.registerArmor(4050, Perk.LOW_GRAVITY, 30000, new int[]{3, 7, 6, 3}, new int[]{2, 4, 3, 2});
        SOLAR_QUARTZ.registerArmor(4054, Perk.HEAT_SHIELD, 32000, new int[]{3, 9, 6, 3}, new int[]{4, 8, 6, 4});
        ABYSS.registerArmor(4058, Perk.MAGIC_GUARD, 46000, new int[]{4, 9, 7, 3}, new int[]{6, 10, 8, 5});
        CRYOLITE.registerArmor(4062, Perk.PROJECTILE_GUARD, 22000, new int[]{3, 8, 6, 3}, new int[]{3, 6, 4, 2});
        TEMPERSTEEL.registerArmor(3663, Perk.THERMAL_STABILIZATION, 14000, new int[]{2, 6, 5, 2}, new int[]{2, 5, 3, 2});
        AETHER.registerArmor(4066, Perk.BLAST_GUARD, 34000, new int[]{3, 8, 6, 3}, new int[]{2, 5, 4, 2});
    }

    public static void addToTags() {
        for (JourneyAlloys alloy : values()) {
            Item axe = alloy.tools.get(Tool.AXE);
            if (axe != null) BTWTags.highQualityAxes.addIgnoringMeta(axe);
        }
    }

    private void registerTools() {
        for (Tool tool : Tool.values()) {
            if ((this.existingTools & tool.flag) != 0) continue;
            int id = this.firstToolId + tool.ordinal();
            Item item = switch (tool) {
                case PICKAXE -> new ItemAlloyPickaxe(id, this.tier.material, this.durability,
                        Math.round(this.swordDamage) - 2, this.speed, this.enchantability);
                case AXE -> new ItemAlloyAxe(id, this.tier.material, this.durability,
                        Math.round(this.swordDamage) - 1, this.speed, this.enchantability);
                case SHOVEL -> new ItemAlloyShovel(id, this.tier.material, this.durability,
                        Math.round(this.swordDamage) - 3, this.speed, this.enchantability);
                case HOE -> new ItemAlloyHoe(id, this.tier.material, this.durability, this.enchantability);
                case SWORD -> new ItemAlloySword(id, this.tier.material, this.durability,
                        this.swordDamage, this.enchantability);
                case SCYTHE -> new ItemAlloyScythe(id, this.tier.material, this.swordDamage - 1.0F,
                        this.durability, this.enchantability);
            };
            this.tools.put(tool, this.finishEquipment(item, tool.suffix, tool.tab));
        }
    }

    private void registerArmor(int firstId, Perk perk, int armorDurability, int[] protection, int[] weight, Item... existing) {
        this.perk = perk;
        this.armor = new Item[4];
        this.newArmorPieces = protection.length;
        ArmorPiece[] pieces = ArmorPiece.values();
        for (int i = 0; i < this.newArmorPieces; i++) {
            String wornTexture = this.texturePrefix + "Armor";
            Item item = new ItemAlloyArmor(firstId + i, i, protection[i], weight[i], armorDurability,
                    this.enchantability, 0.0D, -1, wornTexture, "item." + wornTexture + ".bonus");
            this.armor[i] = this.finishEquipment(item, pieces[i].suffix, CreativeTabs.tabCombat);
        }
        System.arraycopy(existing, 0, this.armor, this.newArmorPieces, existing.length);
        ARMOR_SETS.put(this.armor[0], this);
    }

    private Item finishEquipment(Item item, String suffix, CreativeTabs tab) {
        String name = this.texturePrefix + suffix;
        REPAIR_MATERIALS.put(item, item instanceof ItemAlloyArmor ? this.armorMaterial() : this.headMaterial());
        return item.setTextureName("nightmare:" + name).setUnlocalizedName(name).setCreativeTab(tab);
    }

    private ItemStack headMaterial() {
        return this.plate == null ? this.ingot.get() : new ItemStack(this.plate.get());
    }

    public static boolean canRepair(Item equipment, ItemStack material) {
        ItemStack required = REPAIR_MATERIALS.get(equipment);
        return required != null && material != null && required.isItemEqual(material);
    }

    public boolean wornBy(EntityLivingBase wearer) {
        if (wearer == null || this.armor == null) return false;
        for (int i = 0; i < this.armor.length; i++) {
            ItemStack stack = wearer.getCurrentItemOrArmor(4 - i);
            if (!ArmorSetHelper.isIntact(stack) || stack.getItem() != this.armor[i]) return false;
        }
        return true;
    }

    public boolean ownsEquipment(ItemStack stack) {
        if (stack == null) return false;
        if (ownsTool(stack)) return true;
        if (armor != null) {
            for (Item piece : armor) if (piece == stack.getItem()) return true;
        }
        return false;
    }

    public boolean ownsArmor(Item item) {
        if (item == null || this.armor == null) return false;
        for (Item piece : this.armor) {
            if (piece == item) return true;
        }
        return false;
    }

    public boolean ownsTool(ItemStack stack) {
        return stack != null && this.tools.containsValue(stack.getItem());
    }

    private ItemStack armorMaterial() {
        return this == GRAPHITE ? new ItemStack(NMItems.graphiteFiber) : this.headMaterial();
    }

    private static Perk fullSetPerk(EntityLivingBase wearer) {
        ItemStack head = wearer.getCurrentItemOrArmor(4);
        JourneyAlloys alloy = head == null ? null : ARMOR_SETS.get(head.getItem());
        return alloy != null && ArmorSetHelper.getPieceCount(wearer, alloy.armor) == 4 ? alloy.perk : null;
    }

    public static boolean hasMagneticDraw(EntityLivingBase wearer) {
        return fullSetPerk(wearer) == Perk.MAGNETIC_DRAW;
    }

    public static float miningMultiplier(EntityLivingBase wearer) {
        return wearer.posY < 32 && fullSetPerk(wearer) == Perk.DEEP_MINING ? 1.25F : 1.0F;
    }

    public static float damageMultiplier(EntityLivingBase wearer, DamageSource source) {
        Perk perk = fullSetPerk(wearer);
        if (perk == null) return 1.0F;
        return switch (perk) {
            case MAGNETIC_DRAW -> 1.0F;
            case LIGHT_LANDING -> source == DamageSource.fall ? 0.85F : 1.0F;
            case MELEE_GUARD -> source.getEntity() instanceof EntityLivingBase
                    && source.getEntity() == source.getSourceOfDamage() && !source.isMagicDamage()
                    && !source.isExplosion() && !source.isProjectile() ? 0.80F : 1.0F;
            case LOW_GRAVITY -> source == DamageSource.fall ? 0.55F : 1.0F;
            case HEAT_SHIELD -> source.isFireDamage() ? 0.75F : 1.0F;
            case MAGIC_GUARD -> source.isMagicDamage() ? 0.75F : 1.0F;
            case PROJECTILE_GUARD -> source.isProjectile() || source.getSourceOfDamage() instanceof EntityFireball
                    ? 0.75F : 1.0F;
            case SCOUT -> 1.0F;
            case BLAST_GUARD -> source.isExplosion() ? 0.75F : 1.0F;
            case DEEP_MINING, THERMAL_STABILIZATION -> 1.0F;
        };
    }

    public static void addRecipes() {
        RecipeManager.addStokedCrucibleRecipe(new ItemStack(NMItems.tempersteelIngot, 2), new ItemStack[]{
                new ItemStack(NMItems.rawVulcanite), new ItemStack(NMItems.rawBorealite),
                new ItemStack(NMItems.tungstenIngot), new ItemStack(NMItems.denseNetherrackCore)});
        RecipeManager.addStokedCrucibleRecipe(new ItemStack(NMItems.vulcaniteIngot), new ItemStack[]{
                new ItemStack(NMItems.rawVulcanite), new ItemStack(NMItems.quartzDust)});
        RecipeManager.addStokedCrucibleRecipe(new ItemStack(NMItems.borealiteIngot), new ItemStack[]{
                new ItemStack(NMItems.rawBorealite), new ItemStack(NMItems.quartzDust)});
        RecipeManager.addStokedCrucibleRecipe(new ItemStack(NMItems.tempersteelIngot, 2), new ItemStack[]{
                new ItemStack(NMItems.vulcaniteIngot), new ItemStack(NMItems.borealiteIngot),
                new ItemStack(NMItems.tungstenIngot), new ItemStack(NMItems.denseNetherrackCore)});
        RecipeManager.addStokedCrucibleRecipe(new ItemStack(NMItems.tempersteelIngot, 3), new ItemStack[]{
                new ItemStack(NMItems.vulcaniteIngot), new ItemStack(NMItems.borealiteIngot),
                new ItemStack(NMItems.tungstenIngot), new ItemStack(NMItems.tempersteelFlux)});
        for (JourneyAlloys alloy : values()) {
            alloy.addStorageRecipes();
            alloy.addEquipmentRecipes();
        }
    }

    private void addStorageRecipes() {
        if (this.storage == null) return;
        RecipeManager.addRecipe(new ItemStack(this.storage), new Object[]{"MMM", "MMM", "MMM", 'M', this.ingot.get()});
        ItemStack nineIngots = this.ingot.get();
        nineIngots.stackSize = 9;
        SkillRecipeGates.exemptCrafting(RecipeManager.addShapelessRecipe(nineIngots.copy(), new Object[]{this.storage}));
        RecipeManager.addPistonPackingRecipe(this.storage, nineIngots);
    }

    private void addEquipmentRecipes() {
        ItemStack head = this.headMaterial();
        SkillNode required = this.gate.get();
        for (Map.Entry<Tool, Item> entry : this.tools.entrySet()) {
            Tool tool = entry.getKey();
            Object[] pattern = this.tier == ToolTier.SOULFORGE
                    ? new Object[]{tool.forgeRows(), 'M', head, 'H', this.tier.handle.get()}
                    : new Object[]{tool.row1, tool.row2, tool.row3, 'M', head, 'H', this.tier.handle.get()};
            this.addEquipmentRecipe(entry.getValue(), pattern, required);
        }
        for (int i = 0; i < this.newArmorPieces; i++) {
            ArmorPiece piece = ArmorPiece.values()[i];
            Object[] pattern = this.tier == ToolTier.SOULFORGE
                    ? new Object[]{piece.forgeRows(), 'M', this.armorMaterial()}
                    : new Object[]{piece.row1, piece.row2, piece.row3, 'M', this.armorMaterial()};
            this.addEquipmentRecipe(this.armor[i], pattern, required);
        }
    }

    private void addEquipmentRecipe(Item item, Object[] pattern, SkillNode required) {
        if (this.tier == ToolTier.SOULFORGE) {
            RecipeManager.addSoulforgeRecipe(new ItemStack(item), pattern);
            SkillRecipeGates.soulforge(item.itemID, required);
        } else {
            SkillLockedCrafting.requireSkills(RecipeManager.addRecipe(new ItemStack(item), pattern), required);
        }
    }

    private static ItemStack ingot(Item item) {
        return new ItemStack(item);
    }

    private static ItemStack lateIngot(int meta) {
        return new ItemStack(NMItems.lateGameMaterial, 1, meta);
    }

    private enum ToolTier {
        IRON(EnumToolMaterial.IRON, () -> NMItems.ironStick),
        DIAMOND(EnumToolMaterial.EMERALD, () -> NMItems.ironStick),
        SOULFORGE(EnumToolMaterial.EMERALD, () -> NMItems.diamondStick);

        final EnumToolMaterial material;
        final Supplier<Item> handle;

        ToolTier(EnumToolMaterial material, Supplier<Item> handle) {
            this.material = material;
            this.handle = handle;
        }
    }

    private enum Tool {
        PICKAXE("Pickaxe", CreativeTabs.tabTools, "MMM", " H ", " H "),
        AXE("Axe", CreativeTabs.tabTools, "MM", "MH", " H"),
        SHOVEL("Shovel", CreativeTabs.tabTools, "M", "H", "H"),
        HOE("Hoe", CreativeTabs.tabTools, "MM", " H", " H"),
        SWORD("Sword", CreativeTabs.tabCombat, "M", "M", "H"),
        SCYTHE("Scythe", CreativeTabs.tabCombat, " MM", "MH ", " H ");

        final String suffix;
        final CreativeTabs tab;
        final String row1;
        final String row2;
        final String row3;
        final int flag = 1 << this.ordinal();

        String[] forgeRows() {
            return switch (this) {
                case PICKAXE -> new String[]{"MMMM", " H  ", " H  ", " H  "};
                case AXE -> new String[]{"MMM ", " MH ", "  H ", "  H "};
                case SHOVEL -> new String[]{"  M ", "  H ", "  H ", "  H "};
                case HOE -> new String[]{"MMM ", "  H ", "  H ", "  H "};
                case SWORD -> new String[]{"   M", "  M ", " M  ", "H   "};
                case SCYTHE -> new String[]{" MMM", "M H ", "  H ", "  H "};
            };
        }

        Tool(String suffix, CreativeTabs tab, String row1, String row2, String row3) {
            this.suffix = suffix;
            this.tab = tab;
            this.row1 = row1;
            this.row2 = row2;
            this.row3 = row3;
        }
    }

    private enum ArmorPiece {
        HELMET("Helmet", "MMM", "M M", "   "),
        CHESTPLATE("Chestplate", "M M", "MMM", "MMM"),
        LEGGINGS("Leggings", "MMM", "M M", "M M"),
        BOOTS("Boots", "M M", "M M", "   ");

        String[] forgeRows() {
            return switch (this) {
                case HELMET -> new String[]{"MMMM", "M  M", "    ", "    "};
                case CHESTPLATE -> new String[]{"M  M", "MMMM", "M  M", "MMMM"};
                case LEGGINGS -> new String[]{"MMMM", "M  M", "M  M", "M  M"};
                case BOOTS -> new String[]{"M  M", "MMMM", "    ", "    "};
            };
        }

        final String suffix;
        final String row1;
        final String row2;
        final String row3;

        ArmorPiece(String suffix, String row1, String row2, String row3) {
            this.suffix = suffix;
            this.row1 = row1;
            this.row2 = row2;
            this.row3 = row3;
        }
    }

    private enum Perk {
        THERMAL_STABILIZATION,
        MAGNETIC_DRAW,
        SCOUT,
        DEEP_MINING, LIGHT_LANDING, MELEE_GUARD, LOW_GRAVITY, HEAT_SHIELD, MAGIC_GUARD, PROJECTILE_GUARD, BLAST_GUARD
    }
}
