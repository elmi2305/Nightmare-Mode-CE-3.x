# Journey Mode resource progression reference

This note supplements `IFHY_RESOURCE_PROGRESSION_AUDIT.txt` with the current chemistry/extractor chains and alloy timing. Recipe evidence was read from the existing exported EMI index with `tools/recipe.cmd`; sources checked include `NMInitializer.java`, `NMSkillNodes.java`, and `tools/skill_progression_order.txt`. It does not claim live-world verification.

## Chemistry crystals and terrain extractors

The four 16-item hand-in nodes currently have only `CRAFT_BOOK_64` as a parent. They are not dependency parents of one another. The corresponding cistern routes are:

| Hand-in | Current recipe | Native uses found in `NMInitializer` | Progression implication |
| --- | --- | --- | --- |
| `BRING_NITROGEN_CRYSTAL_16` | Water + bottled ammonia + 16 hemp + Brew Powder → 1 crystal + bottle; 4,800 ticks, heat 2, 32 stirs; Brew Powder 8 world gate | Four white dyes | No pre-Nether mandatory use found. |
| `BRING_POTASSIUM_CRYSTAL_16` | Brine + 16 cactus + 4 ash + Brew Powder → 1 crystal; 4,800 ticks, heat 2, 32 stirs; Brew Powder 8 world gate | Lithium Heat Compound (nickel plates + refined lithium + potassium) and fertilizer | Has an advanced refining use, but that compound is not a demonstrated pre-Nether prerequisite. Keep the hand-in pre-Nether as selected. |
| `BRING_ACID_CRYSTAL_16` | Water + hydrochloric acid + 8 spider eyes + Brew Powder → 1 crystal + bottle; 4,800 ticks, heat 2, 32 stirs; Brew Powder 8 world gate | Acidity fertilizer; Glass Batch together with porosity aggregate | No unavoidable pre-Nether use found. |
| `BRING_POROSITY_AGGREGATE_16` | Water + 16 gravel + 8 sand piles + Brew Powder → 1 aggregate; 3,600 ticks, heat 2, 24 stirs; Brew Powder 8 world gate | Porosity fertilizer; Glass Batch with acid crystal | No unavoidable pre-Nether use found. |

The intended current policy is to keep potassium, acidity, porosity, and moisture available on the pre-Nether farming/chemistry track. Nitrogen is the exception: `BRING_NITROGEN_CRYSTAL_16` is a world-scope node requiring both `CRAFT_BOOK_64` and `BRING_BREW_POWDER_8`. Its 16 crystals can first be made through the gated cistern chemistry recipe, so this does not create a self-lock.

Terrain Extractor variants are registered as Farmer trades and have a separate processing gate in `TerrainExtractorTileEntity.requiredSkill(type)`. Currently only type 1 (nitrogen) requires `BRING_NITROGEN_CRYSTAL_16`; the other four types, including moisture, have no world-node gate. Preserve this asymmetry: the user-selected progression is nitrogen-only gating, while potassium, acidity, porosity, and moisture remain pre-Nether. Moisture's ordinary crafting recipe still has its existing `CRAFT_BOOK_64` gate. The nitrogen cistern recipe remains the bootstrap source; the extractor gate applies to machine output only.

## Platinum and mandatory late progression

Platinum is registered as a late mineral resource. The chain is Overworld Chalk Hills → mine Raw Platinum with diamond-tier tools → stoked crucible (1 Raw Platinum → 1 Platinum Ingot) → `BRING_PLATINUM_INGOT_4` → `BRING_PLATINUM_INGOT_8` → `BRING_SOULFORGED_STEEL_INGOT_8`. Platinum ore spawns only in Chalk Hills chunks, in two small veins around Y 12–46. The ore enforces Emerald-level pickaxe harvest and ignores explosive mining drops. Platinum Tools requires `MINE_DIAMOND_ORE_100` and `BRING_DIAMOND_INGOT_8`; Platinum Stockpile has Platinum Tools as parent. Soulforged Armory additionally requires Refined Diamond Ingot After Wither and Dense Netherrack Core, so platinum does not make it an earlier Nether gate.

The Soulforged Steel stoked-crucible batch now consumes Platinum Ingot instead of Iron Ingot while retaining coal dust, soul urn, soul flux, dense netherrack core, nickel heat component, 12 steel nuggets, and lithium heat compound. This makes platinum a mandatory post-Wither industrial input without a cycle: its mining/ingot chain precedes the steel hand-in that depends on it. Platinum armor/tools require the 4-ingot milestone.

## Industrial chemistry follow-on

The current `JourneyRecipes.registerIndustrialChemistry()` provides a Brew Powder 8 world-gated route into the two new media and their products:

- Etching Bath uses brine plus hydrochloric acid and quartz dust. It supports etched platinum (platinum ingot + nickel ingot), platinum mesh (etched platinum + ash), carbon electrode (carbon plate + quartz dust), platinum flux (platinum ingot + quartz dust), and platinum catalyst (platinum mesh + platinum flux, filter cartridge, carbon electrode).
- Carbon Suspension uses slurry plus graphite and bottled ammonia. It supports carbon plate (graphite + sealing resin), filter cartridge (porous ceramic + sealing resin), and insulated seal (carbon plate + sealing resin).
- The supporting materials are graphite (coal blocks + quartz dust), porous ceramic (clay + sand piles + ash), and sealing resin (slimeballs + hemp). These chemistry recipes also include Brew Powder and are world-gated by `BRING_BREW_POWDER_8`.

This dependency chain is intentionally downstream of the book/Brew Powder milestone and feeds platinum processing and machinery. When documenting the full industrial set, preserve the dependency direction: source materials → media/intermediates → catalyst and finished components. Avoid gating a component behind a hand-in that itself consumes that component.

## Alloy timing, recipes, and set objectives

- **Signal alloy** is a knowledge/machinery tier: Signal Conductive Charge → oven → Signal Alloy Ingot; plates require ingots. Existing hand-ins `BRING_SIGNAL_ALLOY_INGOT_8` then `BRING_SIGNAL_ALLOY_PLATE_8` are ordered correctly. Alloy armor is a salvage route back to ingots and iron, not a first-production route. Keep Signal ahead of the Nether-only metallurgy ladder if its charge inputs remain Overworld reachable.
- **Coresteel** is an early post-Nether alloy tier in the manifest (8 ingots, then 8 plates, then armor set). Preserve that order and use the set as an equipment milestone after ingot/plate capability, not as a prerequisite to make the alloy itself.
- **Deadzone alloy** belongs late: the Soulforge ingot recipe requires an Unstable Deadzone Charge, Soulforged Steel, Deadzone Shards, Blood Ingots, Blackglass, and Reinforced Iron, and carries Deadzone Armory, Wither Victor, Blood Wardrobe, Diamond Wardrobe, and Soulforged Toolmaking gates. The current progression order places the charge before plate, then the armor set. Keep Deadzone plates/armor and the 16-ingot upgrade after their real production inputs; avoid making the armor set an ancestor of the ingot recipe if the set is built from that ingot.
- The existing set hand-ins cover Tungsten, Coresteel, Deadzone, Reinforced Iron, Sun, Heat Resistant, and Steel armor. Treat full sets as optional equipment checks unless a specific downstream activity genuinely requires the protection. A representative recipe audit should inspect all four pieces and any scavenged/loot alternative before turning a set node into a production gate.

Practical recipe evidence: `tools/recipe.cmd` queries for the four crystal items, Deadzone Alloy Ingot, Signal Alloy Ingot, Platinum Ingot, and Soulforged Steel Ingot. This documentation update used registered source definitions for the new industrial chemistry and ore generation; the fresh EMI export should still be used to confirm their runtime recipe records and gates.
