# Journey Mode Progression and Systems Reference

**Testing tools.** With `NightmareMode.showBetaOverlay` enabled, G opens the chunk map in a private integrated world. It shows loaded, queued and saved chunks in the current dimension. Confirming regeneration replaces selected chunks, including their builds, inventories and non-player entities, using the dimension generator. See `nmgui/GuiChunkMap.java`, `world/TestChunkMap.java` and `world/ChunkRegeneration.java`.

> **Living library contract (for all agents):** This file is the canonical, evolving reference for how Journey Mode (`ifhy`) progression and gameplay systems actually work in code.
> - **Before** designing, balancing, or placing a material, biome, machine, mob, or recipe, check this file alongside `JOURNEY_DESIGN_GUIDE.md` and EMI (`tools/recipe.cmd`).
> - **Whenever** you add, change, or discover undocumented behavior in code (systems, recipes, skill gates, tiers, worldgen, entities), add or update the relevant section here with the exact source file(s).
> - Record **verified code/EMI facts only** — never guess. Leave `[TODO: verify in code]` where a system still needs auditing so follow-up passes or agent swarms can fill gaps cleanly.
> - Legacy snapshots that still contain useful older context (verify before trusting): `IFHY_MODE.md`, `GAMEPLAY_SYSTEMS_SUMMARY.md`, `POST_DRAGON_PROGRESSION.md`, `IFHY_RESOURCE_PROGRESSION_AUDIT.txt`, `PROGRESSION_DEPENDENCIES.md`.

---

## 1. High-Level Progression Spine

1. **Early Overworld & Survival:** Starter inventory limits, sleep/survival, thirst (`JourneyThirst`), manual hammer anvils, parallel cauldron cooking, farming/soil attributes, active fishing, mechanical power with stress limits, and inner Journey biomes.
2. **Nether Restart & Villager Posts:** Entering the Nether before Tier 1 burns non-fireproof main inventory (Skill Book survives). Establish a local Nether economy (tungsten, Nether villagers/posts); completing Tier 1 Post restores normal portal item transfer.
3. **Mid-Game Chemistry, Drills & Metallurgy:** Cistern basic fluids → Brew Powder (`BRING_BREW_POWDER_8`) → explicit Cistern chemistry (`CisternCompoundRecipe`), Compound Brewing (`CompoundBrewingRecipe`), Terrain Extractors, Ore Nodes & Miner Drills (Tiers 1–4), Diamond refinement chain, and multi-tier alloys.
4. **Wither & Post-Wither Heavy Industry:** Chalk Hills Platinum → Soulforged Steel (requires Platinum Ingot), industrial chemistry (`Etching Bath`, `Carbon Suspension`, `Platinum Catalyst`), coal-to-diamond Cistern sink, Blood Metal / Deadzone Alloy.
5. **The Great Journey (Outer Overworld Rings, 20k–51k blocks):** Concentric hostile rings (`Deadzone -> Cruel Desert -> Great Void -> Lost Ocean -> Frozen Wastes`) leading to the Stronghold (~51,024 blocks). Nether portals are blocked past 20,000 blocks Overworld (2,500 Nether). Intended first crossing uses railroads + minecart chests; death returns players to world spawn.
6. **Post-Dragon End, Phase Portals & Nightmare Merchant:** Outer End farming/mining (>1,000 blocks from origin for Pale Root, Mercury Ore Nodes, Ender Crystals/Shells), Ender Assembler, Phase Steel & Phase Portals (16 color channels, cross-dimension/long-distance, requires chunkloading), outer-ring resource harvesting, and Nightmare Merchant ranks 1–5 → Blood Bone Altar (`POSSESS_BLOOD_BONE_4`).

---

## 2. Core Survival, Crafting & Gathering Systems

### Thirst and Water Vessels
- **Sources:** `util/JourneyThirst.java`, `item/items/ItemDrinkingCup.java`, `item/items/ItemWaterVessel.java`, `item/items/ItemJourneyFlower.java`, `mixin/entity/EntityPlayerMixin.java`, `mixin/gui/GuiIngameMixin.java`.
- **Thirst:** Starts at 100. Lose 1 every 375 ticks plus 1 when sprinting at each 125-tick check. Full Graphite halves the sprint cost. Easy combat reduces all drain by 10%, stacking multiplicatively with Hydration Discipline. At 10 or below, Slowness and Mining Fatigue pulse every 100 ticks. At zero, sprinting stops and dehydration deals 1 damage every 120 ticks.
- **Hand drinking:** Crouch and right-click source or flowing water within 2.5 blocks with an empty hand. Each click restores 15 without consuming water, with a 20-tick server cooldown. Poison lasts 200 ticks at a 24% chance (10% on easy combat), scaled over the first five days like dirty vessels. The server checks the player's aim, reach, hand and thirst (`mixin/MinecraftMixin.java`, `mixin/NetServerHandlerMixin.java`, `util/JourneyThirst.java`, `util/HydrationClock.java`).
- **Vessels:** Wood Cup, Clay Cup, Iron, Diamond, Coresteel, Steel and Phase Steel Bottles hold 1/4/8/24/32/48/64 drinks respectively (`item/NMItems.java`). Clean water restores 25. Dirty water restores 15 and risks 200 ticks of Poison (20% or 8% on easy combat, scaled by the first five days). Diamond and above are fireproof. Steel and Phase Steel accept infusions. Selected Journey flowers also restore hydration.
- **Respawn:** After BTW copies player data, `mixin/entity/EntityPlayerMPMixin.java` restores 100 thirst and neutral temperature on death, clearing fractional drain, dehydration ticks and Frozen Wastes exposure. Leaving the End preserves those values.
- **Grace period:** `mixin/WorldServerMixin.java` doubles the daylight portion of the first two Overworld days. Death before world time 120,000 resets the Overworld clock to zero while total deaths are below 50 (`util/NMRespawn.java`, `mixin/ServerConfigurationManagerMixin.java`). This extends temperature grace while thirst continues on player ticks.
- **Purification routes:** Dirty wood cups and all 6 dirty water vessels can be purified on a campfire, in a Brick Oven/Furnace, or **in bulk inside a Cauldron** (`JourneyRecipes.java`, leveraging parallel cauldron cooking).
- **Navigation rule (BTW baseline):** F3 coordinates are deliberately disabled in BTW/Journey Mode; navigation relies on landmarks, compasses, roads, and railroads rather than coordinate readouts.

### Oxygen, Altitude & Expedition Air Pump
- **Sources:** `util/NMOxygenRules.java`, `item/items/ItemHandBellows.java`, `block/blocks/BlockExpeditionAirPump.java`, `block/tileEntities/ExpeditionAirPumpTileEntity.java`, `mixin/entity/EntityPlayerMixin.java`.
- **Oxygen hazards:** Players lose air below `Y < 54` (Overworld deep caves), above `Y > 120` (Overworld high altitude), and in The End (`dimension == 1`). Hand Bellows refill empty air flasks / diving tanks under open Overworld sky (`Y 54–120`).
- **Expedition Air Pump (`2543`, Brew Powder 8 gate):** Strictly **axle-driven** mechanical compressor (stress cost `48`, bottom or horizontal axle, never hand crank). While axle-powered, generates a **16-block-radius oxygen field** (enabling deep-cave, sky, or End bases without suffocation) and banks compressed air (`+20/s`, max `2400`) to refill empty air flasks (600) or held/worn diving tanks (up to 600 per click).

### Armor & Kit Stand
- **Sources:** `entity/EntityKitStand.java`, `item/items/ItemKitStand.java`, `util/JourneyRecipes.java`.
- **Behavior:** Sticks, chest and loose cobble craft the stand item (2545). Place on a solid surface. Right-click the entity to open 18 slots. Sneak-right-click with either an empty or occupied hand to exchange row one with unlocked hotbar slots and matching row two armor with worn gear. The stand displays row two armor. Two hits within ten ticks dismantle it in survival and drop its kit.

### Solar Drying Cabinet
- **Sources:** `block/blocks/BlockSolarCabinet.java`, `block/tileEntities/SolarCabinetTileEntity.java`.
- **Behavior:** Axle-driven sunlit bulk dryer (`2544`, Brew Powder 8 gate, stress cost `16`, top open to Overworld sky, side hoppers in, bottom hopper out). Processes up to 4 matching wet items (`washedHemp` → `driedHemp`, `plantFiber` → `driedPlantFiber`, `wetFusedPlantSheet` → `plantSheet`) in 60s of dry sunlit axle power with zero fuel (existing Brick Oven drying routes remain open for pre-mechanical progression).

- The Diamond Solar Drying Cabinet dries the same batch faster and skips sky, weather, daylight and dimension checks. Both cabinets accept axle power from below or any horizontal side. Right-click with an empty hand to take output or sneak and right-click to recover input.

### Parallel Cauldron Cooking
- **Sources:** `crafting/CauldronBatchCooking.java`, `mixin/blocks/CauldronTileEntityMixin.java`.
- **Behavior:** A single cauldron cycle (normal or stoked) processes multiple distinct eligible recipes in parallel when ingredients and output space allow, while preserving dung food-tainting and stoked explosive checks. Food cooking credits `NMCookedFoodTracking`.

### Hammer Anvils & Automation Tiers
- **Glass Anvil** (`NMInitializer`, `BlockGlassAnvil`, `NMSkillNodes`): Glass Optics unlocks 7 Glass → 1 Glass Anvil at a Nether Crafting Table or Soulforge. Right-clicking with a hammer recipe input shatters the anvil without consuming the input. Each player tracks cumulative shatters. At 10, Stress Test reduces personal enchanting cost by 1%. At 100, Shattered Expectations adds one shared Wither Summoning point (6 required, 7 sources).
- **Sources:** `block/blocks/templates/BlockHammerAnvil.java`, `block/tileEntities/TileEntityHammerAnvil.java`, `util/AutoAnvilUpgrade.java`, `crafting/recipe/HammerRecipeList.java`, `util/HammerAnvilHelper.java`.
- **Behavior:** Manual anvils have no GUI—right-clicking with an eligible item consumes an available hammer's durability, hunger, and anvil wear across required hits. Automation upgrades add inventory/hopper slots and scale across tiers (speed → eliminating anvil wear → eliminating hammer requirement). Material anvils grant hit bonuses on matching materials.
- `[TODO: verify in code]` Full table of anvil material tiers, exact upgrade tiers/recipes, and material-affinity bonuses.

### Active Fishing & Habitats
- **Sources:** `fishing/FishingGame.java`, `fishing/FishingHabitat.java`, `entity/EntityGiantSquid.java`, `item/NMItems.java`.
- **Behavior:** Active pursuit minigame influenced by biome, water depth, and offshore distance (shallow puddles read low depth and lock out deep catches; deep offshore oceans unlock rare species and the Giant Squid encounter). Simultaneous non-fish junk targets cap at 5. Raw fish such as frostfish, jellyfish, electric eel, pufferfish, stonefish, and lionfish apply potion debuffs when eaten raw.
- `[TODO: verify in code]` Exact rod upgrade tiers, attachments, biome/depth catch tables, and Husbandry skill node requirements.

---

## 3. Mechanical Power, Pollution & Agriculture

### Machine inspection and hopper transfers

- The Mechanical Wrench reads network load, gearbox stress, pollution, machine stress costs, cabinet progress, pump pressure and cistern status. Ordinary machine use stays quiet. Empty-hand rain barrel checks and sap tap feedback share the wrench's replaceable chat entry. Sneak with the wrench to inspect a Batch Governor without turning it. See `item/items/ItemMechanicalWrench.java`, `block/blocks/BlockBatchGovernor.java`, `network/InspectionChat.java` and `mixin/gui/GuiNewChatMixin.java`.
- Powered regular and Chute Hoppers below either Solar Drying Cabinet take only slot 1. The top and sides accept valid inputs in slot 0. Keep the basic cabinet's sky access clear while drying. Brewing Stands and Industrial Alchemical Columns expose only finished products, including via Brewing Interfaces. A filled input socket alone does not count as a product. See `expansion/IndustrialPorts.java`, `mixin/blocks/HopperTileEntityMixin.java`, `block/tileEntities/ChuteHopperTileEntity.java` and `mixin/TileEntityBrewingStandMixin.java`.
- Place a Cistern Interface against one horizontal face of a base, Platinum, Refined Diamond, Blood, Steel or Phase Steel Cistern. The interface forwards hopper inserts to the nine inputs and exposes the four output slots for extraction. See `block/blocks/CisternBlock.java`, `BlockCisternInterface.java` and `block/tileEntities/CisternInterfaceTileEntity.java`.

### Mechanical Stress
- **Sources:** `mechanical/MechanicalStressManager.java`.
- **Capacity & limits:** Wind Mill `128`, Vertical Wind Mill `256`, Water Wheel `256`; single `GearBoxBlock` max stress `128`; source support range `4`, `+20` stress per gearbox from source. Verified stress costs: Axle `2`, GearBox `8`, Loom / Hopper / Solar Drying Cabinet `16`, Millstone / Bellows / Turntable / Vessel `32`, Saw `44`, Cistern Stirrer / Screw Pump / Pulley / Expedition Air Pump `48`, Blood Saw `64`.
- **Failure behavior:** Exceeding power-group capacity breaks first gearboxes from sources; exceeding a gearbox's max stress breaks that gearbox (`breakGearBox`).

### Event condensers
- `block/tileEntities/EventCondenserTileEntity.java`, `item/NMTags.java`, `mixin/entity/EntityLivingBaseMixin.java`. Pickup works outside events. Blood collects Blood Orbs. Eclipse collects the 19 entries in `eclipseDrops` plus Stars of the Blood God. Stars are pickup-only. Use a hopper below to keep space free.
- A server-side hostile death gives the nearest in-range collector of each family one roll. Blood works at any time. During a Solar Eclipse or in the End, successful Eclipse extraction inserts a shard, then attempts one uniform roll from `eclipseDrops` including a possible second shard. Stacking collectors does not multiply rolls. A full collector can lose output. Elemental Rods also have a gated crafting route from Shadow, Blaze, Hellfire and Water Rods.
- `expansion/IndustryRecipes.java`. First Blood Condenser requires Blood Armory (16 ingots) and Blood Portal Offering (64 orbs), then 4 ingots and 2 orbs in the recipe. At 16 orbs per newly smelted ingot that is 386 orbs before automation, excluding optional rewards and loot. The first Eclipse Condenser needs Dragonfall, Signal Alloy Plates, Quartzglass Plates, a Crystal Lens and a chest. No Phase Steel is needed.
- `mixin/entity/EntityMixin.java` and `item/items/bloodItems/ItemBloodOrb.java`. Each single-orb mob drop passes an 80% roll before Easy loot multiplication. Blood Condenser extraction scales by the same factor. Blood Harvest (`BRING_BLOOD_ORB_256`) increases both rates by 25% relative worldwide, restoring the original rates. Collected orbs, chest loot and salvage are unaffected.
- Combat offers optional 256/512/2,048 orb and 128/512/2,048 shard hand-ins. The shard chain follows `BRING_DARKSUN_FRAGMENT_16` after Dragonfall. Each 2,048 hand-in uses 32 stacks of 64. The other 18 eclipse offerings branch from the 128 and 512 shard nodes. Blood Milk takes 16 slots because each bucket stacks to one (`EntityCowMixin`, `ItemBucketMilk`). See `skill/NMSkillNodes.java` and `tools/mob_farm_layout_report.md`.

### Industrial Alchemical Column
- `block/blocks/AlchemicalColumnBlock.java`, `block/tileEntities/AlchemicalColumnTileEntity.java`, `nmgui/ContainerColumn.java`. Right-click to open six vessel sockets, three supplies (ingredient, modifier, reagent), and a Blaze Rod slot. Each arm shows whether either of its two sockets is occupied. The menu reports compound doses, fuel charges and progress. Empty discards the loaded bath when idle.
- The Brewing Interface and Cistern Drain still supply whole batches. Slots 0–5 take single inputs and expose completed outputs below. The other faces use the existing recipe and fuel filters.

### Deferred machines
- Batch Governor (2540) has no recipe or dedicated skill node and is hidden from creative and EMI. The former oven upgrade ID (2541) is reserved for old saves, with no gameplay effect.

### Chunk Pollution & Soil Attributes
- **Sources:** `agriculture/ChunkPollutionManager.java`, `agriculture/ChunkAttributeManager.java`, `agriculture/ChunkAttributes.java`, `agriculture/ChunkAttribute.java`, `agriculture/SoilGrowthRates.java`.
- **Pollution sources (verified via `getSourceDescription`):**
  - Millstone: `2.0/s` grinding (`12.0/s` for netherrack); Obsidian Millstone reduces to `30%`.
  - Saw: `6` per block, `45` per creature killed; Blood Saw: `0` per block, `10` per creature killed.
  - Miner Drills (`MinerDrillTileEntity`): Tier 1 `90`, Tier 2 `55`, Tier 3 `25`, Tier 4 `0` per coal consumed.
  - Cistern Drain: `2–50` per fluid drain; Fire `0.4` (`0.6` on hibachi), Stoked Fire `1` per flammable block burned.
  - **Terrain Extractors:** Do **not** generate direct pollution; they consume chunk soil attributes directly.
- **Consequences:** Excess pollution spreads passively to active cardinal neighbor chunks, erodes all chunk soil attributes, spawns smoke particles on gearboxes at `BIOLOGICAL_DAMAGE`, and breaks gearboxes (`1/80` roll) at `GEARBOX_FAILURE` (anti-sandboxing penalty).
- `[TODO: verify in code]` Exact pollution numeric thresholds (`PASSIVE_SPREAD_THRESHOLD`, `BIOLOGICAL_DAMAGE`, `GEARBOX_FAILURE`), planters/fertilizer interaction with chunk attributes, and crop growth rules.

### Ore Nodes & Miner Drills
- **Sources:** `block/tileEntities/MinerDrillTileEntity.java`, `block/NMBlocks.java`, `block/blocks/BlockOreNode.java`, `worldgen/WorldGenOreNode.java`.
- **Behavior:** Drills mine adjacent `BlockOreNode` blocks (enforcing `requiredDrillTier`) or rock blocks. Tiers 1–3 burn coal (`1600` base fuel ticks, `200` base processing ticks per item); Tier 4 runs without coal at `40` base processing ticks and triples non-mercury node output (`mercuryOreNode` stays `1`).
- **Registered nodes (in `NMBlocks`):** Tungsten, Coal, Nickel, Lithium, Dense Netherrack Core (tier 2), Deadzone Shard (tier 3), Mercury (tier 4, Steel pickaxe), Gravitite (tier 4), Solar Quartz (tier 4).
- `[TODO: verify in code]` Exact worldgen dimensions/biomes for each ore node and exact drill recipes/skill gates.

---

## 4. Nether Progression

- Nether portal ignition starts a 50-tick visual fill. Travel and the existing first-ignition effects still take effect immediately. The red surface and flame particles within 12 blocks are specific to Nether portals (`mixin/blocks/BlockPortalMixin.java`, `mixin/blocks/NetherPortalVisualMixin.java`, `client/PortalOpening.java`).
- **Sources:** `mixin/ServerConfigurationManagerMixin.java`, `util/NetherItemHelper.java`, `entity/EntityNetherPostVillager.java`, `entity/EntityTier1NetherVillager.java`, `entity/EntityTier2NetherVillager.java`, `entity/EntityTier3NetherVillager.java`.
- **Entry reset:** Before completing the Tier 1 Nether Villager Post, crossing into the Nether burns ineligible items from main inventory; the Skill Book and fireproof-eligible items survive. Completing Tier 1 restores normal portal item transfer.
- `[TODO: verify in code]` Complete list of Nether Post tiers (1–3), villager trade tables, fireproof item rules, Nether ores/materials (tungsten, dense netherrack core, purple gems, etc.), and Blaze/Creeper ash drops.

---

## 5. Chemistry, Cistern, Compound Brewing & Diamond Refinement

### Cistern Diamond Refinement & Coal-to-Diamond
- **Sources:** `util/NMInitializer.java` (lines ~2020–2082), `util/JourneyRecipes.java` (lines ~97–100).
- **Diamond chain:** Diamond Ore drops `diamondBearingRock` → Hammer Anvil (`crackedDiamondBearingRock`) → multi-step Cistern chain (`washedDiamondGrit` → `stabilizedDiamondSlurry` → `seededDiamondMatrix` → `nickelBoundDiamondMatrix` → `diamondBearingMaterial`) → furnace smelts to Diamond.
  - `CisternRecipe.getOutputs` appends random extras to the guaranteed output. A failed refinement roll grants an additional recoverable item, including on cobalt. Higher-tier cisterns reduce that extra yield. Refinement Waste is clutter with a 32-item offering. Failed Diamond Refinement has a 16-item offering and a Brine recovery recipe with Nickel Binding and Lithium Stabilizer.
  - Both Seeded Diamond Matrix routes use one Polished Crystal Shard and one Stabilized Diamond Slurry. The cistern consumes Slurry and can return extra Failed Diamond Refinement (12%). The table requires Crystal Diamond Theory, Cauldron Stabilization and Cave Breathing. The Nickel-Bound step is table-only (3 Nickel Binding, Seeded Diamond Matrix and Lithium Stabilizer).
  - Diamond Ingots are alloyed in a Slurry Cistern (`diamond` + `ingotIron` + `nickelBinding` + `lithiumStabilizer`, 20% `refinementWaste`).
- **Coal-to-Diamond (late sink):** `48` Coal Blocks + `8` Brew Powder in Slurry (heat 3, 120 stirs, 144,000 ticks) → `1` Diamond. World-gated by `BRING_BREW_POWDER_8` and `KILL_WITHER`.

### Chemistry Crystals and Terrain Extractors
- **Sources:** `util/JourneyRecipes.java`, `block/tileEntities/TerrainExtractorTileEntity.java`, `skill/NMSkillNodes.java`.
- The four 16-item hand-in nodes currently have only `CRAFT_BOOK_64` as a parent (except nitrogen, noted below) and are not dependency parents of one another:

| Hand-in | Current recipe | Native uses found in `NMInitializer` / `JourneyRecipes` | Progression implication |
| --- | --- | --- | --- |
| `BRING_NITROGEN_CRYSTAL_16` | Water + bottled ammonia + 16 hemp + Brew Powder → 1 crystal + bottle; 4,800 ticks, heat 2, 32 stirs; Brew Powder 8 world gate | Four white dyes | No pre-Nether mandatory use found. |
| `BRING_POTASSIUM_CRYSTAL_16` | Brine + 16 cactus + 4 ash + Brew Powder → 1 crystal; 4,800 ticks, heat 2, 32 stirs; Brew Powder 8 world gate | Lithium Heat Compound (nickel plates + refined lithium + potassium) and fertilizer | Has an advanced refining use, but not a demonstrated pre-Nether prerequisite; hand-in stays pre-Nether. |
| `BRING_ACID_CRYSTAL_16` | Water + hydrochloric acid + 8 spider eyes + Brew Powder → 1 crystal + bottle; 4,800 ticks, heat 2, 32 stirs; Brew Powder 8 world gate | Acidity fertilizer; Glass Batch together with porosity aggregate | No unavoidable pre-Nether use found. |
| `BRING_POROSITY_AGGREGATE_16` | Water + 16 gravel + 8 sand piles + Brew Powder → 1 aggregate; 3,600 ticks, heat 2, 24 stirs; Brew Powder 8 world gate | Porosity fertilizer; Glass Batch with acid crystal | No unavoidable pre-Nether use found. |

- **Extractor gating asymmetry (preserve):** Potassium, acidity, porosity, and moisture remain on the pre-Nether farming/chemistry track. Nitrogen is the exception: `BRING_NITROGEN_CRYSTAL_16` is a world-scope node requiring `CRAFT_BOOK_64` and `BRING_BREW_POWDER_8`. Terrain Extractors are Farmer trades; in `TerrainExtractorTileEntity.requiredSkill(type)`, only type 1 (nitrogen) requires `BRING_NITROGEN_CRYSTAL_16` (machine output gate only—cistern chemistry remains the bootstrap). Moisture's ordinary crafting recipe keeps its `CRAFT_BOOK_64` gate.

### Industrial Chemistry & Compound Brewing
- Fire Base consumes the cistern's lava. A Tungsten Lava Bucket fills it and returns the empty bucket. An empty cistern also absorbs lava directly above it in the Nether or in the Overworld after prehardmode (`block/blocks/CisternBlock.java`, `block/tileEntities/CisternTileEntity.java`, `util/JourneyRecipes.java`). EMI shows basic fluids in the requirements row and tracks them separately from item ingredients in the tree.
- `util/NMInitializer.java` and `util/JourneyRecipes.java`. Water or lava with Raw Lithium makes Brine. Washing Crushed Nickel Rock in water or lava leaves Slurry. Brine + Glass Bottle + 4 Brimstone + Quartz Dust + Brew Powder makes Bottled Hydrochloric Acid. Dilute one in water (heat 2, 32 stirs, 1,200 ticks, Brew Powder world unlock) to return one Glass Bottle and convert the bath to Acidic Wash. No powder is spent on dilution. For Acid Crystal, load 8 Spider Eyes and Brew Powder before the acid so the complete chemistry recipe takes priority.
- Acidic Wash is consumed by Blasting Oil, Mercury Amalgam, Advanced Acidity Fertilizer and Cinder Grain glowstone. Endstone Clay leaves the bath in place. `crafting/recipe/types/CisternRecipe.java` counts and consumes matching stacks across the nine input slots, including the 32 Bones or Rotten Flesh needed for several advanced fertilizers.
- `CisternRecipeManager` checks compound recipes in registration order. For Soul Petal glowstone, load Brimstone and all four petals before starting. Two petals with powder in lava can already start Fire Base. Both routes are registered.
- `TileEntityBrewingStandMixin.finishCompoundRecipe` and `AlchemicalColumnTileEntity.finish` charge one dose, one fuel charge and one set of supplies per started group of up to three matching vessels. Splashes use no compound. The column processes up to two groups in half the stand time. Four doses can process 12 inputs at either station. EMI shows one vessel.
- Wayfarer's Draught uses Potion Base, Waterleaf, Pinkbell and a Feather with a Glass Bottle. The Feather goes only in the reagent slot. Sugar remains a Swiftness ingredient. See `expansion/ExpeditionInfusions.java` and `util/JourneyRecipes.java`.
- A Brewing Stand can receive a batch directly below the Drain, avoiding a circular dependency on the Filter Cartridge and Insulated Seal needed for a Brewing Interface. Stand trades are Priest and Tier 1 Nether Post (`NMInitializer`). Manual stand access requires `BRING_WITCH_WART_64` after `KILL_WITCH_4` (`EntityPlayerMPMixin`, `NMSkillNodes`).
- EMI recipe trees (`integration/emi/EmiCisternRecipe.java`, `EmiCompoundRecipe.java`, `mixin/EmiBoMMixin.java`) count unchanged baths once, show converted fluids as outputs, and link brewing costs to four-unit compound batches. Absent an existing default, EMI selects the first registered fluid preparation and unambiguous guaranteed item routes.
- **Sources:** `util/JourneyRecipes.java`.
- All explicit chemistry compounds and compound brewing require world skill `BRING_BREW_POWDER_8` (plus flower-specific world skills for flower potion routes).
- **Potion bases:** `POTION_BASE`, `NIGHT_BASE`, `FIRE_BASE`, `BITTER_BASE` power standard, extended, stronger and Journey-flower alternate potion routes (plus `ASH_FERN` + `quartzDust` in `FIRE_BASE` → 2 Glowstone Dust). Level II uses Soul Flux. Splash conversion uses gunpowder, a matching potion and normal fuel at either brewing station. It runs with an empty tank or leaves any loaded bath untouched (`CompoundBrewingRecipe`, `TileEntityBrewingStandMixin`, `AlchemicalColumnTileEntity`).
- **Fluid handling:** `EmiCompoundStack` shows water as a cistern fluid. `CisternDrainTileEntity` accepts weak or strong redstone power.
- **Industrial media & components (`registerIndustrialChemistry()`):**
  - Supporting materials: `graphite` (Slurry, coal blocks + quartz dust), `porous_ceramic` (Water, clay + sand piles + ash), `sealing_resin` (Water, slimeballs + hemp).
  - `ETCHING_BATH` (Brine + hydrochloric acid + quartz dust): produces `etched_platinum`, `platinum_mesh`, `carbon_electrode`, `platinum_flux`, and `platinum_catalyst`.
  - `CARBON_SUSPENSION` (Slurry + graphite + bottled ammonia): produces `carbon_plate`, `filter_cartridge`, and `insulated_seal`.
  - `brewingInterface` crafting recipe uses iron ingots, `filterCartridge`, `insulatedSeal`, and `cisternInterface` (gated by `BRING_BREW_POWDER_8`).
- **Dependency direction:** source materials → media/intermediates → catalyst and finished components. Never gate a component behind a hand-in that consumes that component.

---

## 6. Platinum, Alloys & Equipment Tiers

### Nether and End processing
- `util/NMInitializer.java` and `util/OldNMInitializer.java` retain one Looting scroll trade (level 3 Blacksmith, paper and Blood Orbs).
- `NMInitializer` registers 1 Flint + 1 Soul Sand block → 1 Soul Flint in a stoked crucible, alongside the Soul Knapping four-chip recipe. A Soul Sand hopper filter strips the soul from Soul Flint, including worn tools, returning 1 Flint.
- `mixin/blocks/CookingVesselTileEntityMixin.java` excludes Hellfire Dust from the stoked vessel explosion check. The stoked crucible Soul Urn recipe takes 1 Urn, 16 Hellfire Dust, 4 Soul Sand piles, 4 Bone Meal, 2 Nickel Plates and 1 Ghast Tear.
- `item/JourneyAlloys.java` uses four-wide or four-tall patterns for Soulforge-tier equipment. Deadzone and Phase Steel Hammers also span four rows (`NMInitializer`).
- `NMInitializer` registers the Beyond the Dragon crafting-table recipe for Ender Ceramic Blank (3 Clay, 2 Ender Shell Powder, 2 Mercury Powder, 1 Ender Slag). Turn the blank into an Unfired Crucible Liner on the turntable and fire it in the kiln for Phase Steel production.

### Platinum and Mandatory Late Progression
- **Sources:** `worldgen/JourneyBiome.java`, `item/JourneyAlloys.java`, `util/NMInitializer.java`, `skill/NMSkillNodes.java`.
- **Chain:** Overworld **Chalk Hills** (two small veins around Y 12–46; enforces Emerald-level pickaxe harvest and ignores explosive mining drops) → Raw Platinum → stoked crucible (`1` Raw Platinum → `1` Platinum Ingot) → `BRING_PLATINUM_INGOT_4` → `BRING_PLATINUM_INGOT_8` → `BRING_SOULFORGED_STEEL_INGOT_8`.
- **Gates:** Platinum Tools require `MINE_DIAMOND_ORE_100` and `BRING_DIAMOND_INGOT_8`; Platinum Stockpile has Platinum Tools as parent. Soulforged Armory also requires Refined Diamond Ingot After Wither and Dense Netherrack Core.
- **Soulforged Steel integration:** The Soulforged Steel stoked-crucible batch consumes **Platinum Ingot** (replacing Iron Ingot) alongside coal dust, soul urn, soul flux, dense netherrack core, nickel heat component, 12 steel nuggets, and lithium heat compound. Platinum armor (`DEEP_MINING`) and tools require the 4-ingot milestone.

### Alloy Timing, Recipes, and Set Objectives
- **Sources:** `item/JourneyAlloys.java`, `skill/NMSkillNodes.java`.
- **Registered families (27 in `JourneyAlloys`):** `COBALT`, `GRAPHITE`, `TEMPERSTEEL`, `PLATINUM` (`DEEP_MINING`), `NICKEL` (`LIGHT_LANDING`), `CARBON_IRON`, `REINFORCED_IRON`, `TUNGSTEN`, `QUARTZGLASS`, `VERDANT`, `BLACKGLASS`, `CORESTEEL`, `DEADZONE`, `SIGNAL`, `AZURE`, `PRISMATIC`, `PHASE_STEEL`, `QUICKSILVER`, `ENDSTONE`, `DARK`, `REFINED_DIAMOND` (`MELEE_GUARD`), `BLOOD`, `GRAVITITE` (`LOW_GRAVITY`), `SOLAR_QUARTZ` (`HEAT_SHIELD`), `ABYSS` (`MAGIC_GUARD`), `CRYOLITE` (`PROJECTILE_GUARD`), `AETHER` (`BLAST_GUARD`).
- **Signal alloy:** Knowledge/machinery tier (`Signal Conductive Charge` → oven → `Signal Alloy Ingot` → plates; `BRING_SIGNAL_ALLOY_INGOT_8` → `BRING_SIGNAL_ALLOY_PLATE_8`). Armor is salvage, not first production; stays ahead of Nether-only metallurgy while Overworld-reachable.
- **Coresteel:** Early post-Nether alloy tier (8 ingots → 8 plates → armor set). Keep armor set as an equipment milestone after ingot/plate capability.
- **Inputs to the late tiers.** Tungsten enters both Saturated Coresteel Charge and Tempersteel. Diamond Ingot enters Refined Diamond Ingot. Platinum Ingot enters Soulforged Steel directly and Blood through Etching Bath components and Platinum Catalyst. The first steel nuggets can come from Steel Ore (`block/blocks/SteelOre.java`), even though EMI also shows recycling and a Steel Bunch recipe gated by Soulforged Armory.
- **Blood and Dark.** In the Stoked Crucible, one Blood Ingot costs 16 Blood Orbs, one Refined Diamond Ingot, one Platinum Catalyst, 4 Deadzone Shards, 4 Nickel Binding, 2 Lithium Heat Compound and one Precision Crystal Gear. One Dark Ingot costs one Blood Ingot, one Soulforged Steel Ingot, 3 Coresteel Ingots, 2 Soul Flux, 16 Coal Dust and 4 Iron Ingots.
- **Deadzone Alloy.** The Soulforge combines 2 Dark Ingots, 2 Blood Ingots, 4 Unstable Deadzone Charges, 4 Deadzone Shards, 2 Blackglass Ingots and 2 Reinforced Iron Ingots. Gates remain Deadzone Armory, Wither Victor, Blood Wardrobe, Diamond Wardrobe and Soulforged Toolmaking. One fresh ingot represents four Blood Ingots (64 orbs). `structure/SkyZiggurath.java` chests can supply finished Blood and Deadzone ingots or Deadzone plates, reducing those costs.
- **Sealed Quicksilver and Endstone Ceramic.** The Ender Assembler combines one Coresteel Ingot, one Mercury Amalgam, 4 Tungsten Nuggets, one Waxed Gasket and 2 Ender Dust. Combine that Sealed Quicksilver Ingot with Endstone Powder and Pale Root Resin in reusable Acidic Wash for one Endstone Clay, then smelt it into one Endstone Ceramic Ingot. The liner starts from an Ender Ceramic Blank made with ordinary clay. The Phase Steel prerequisite for the ceramic plate hand-in does not gate the ingot.
- **Phase Steel.** The Ender Assembler combines one Deadzone Alloy Ingot, 8 Mercury Amalgam, 4 Ender Dust, one Ender Shell Powder, 4 Pale Root Resin and 16 Eclipse Shards. The Stoked Crucible consumes one charge, one Endstone Ceramic Ingot and 2 Soul Flux for 2 ingots and returns the Fired Crucible Liner. Per pair from scratch, budget 64 Blood Orbs, 16 Eclipse Shards and 9 Mercury Amalgam including the Quicksilver. Source for these recipes is `util/NMInitializer.java`.
- **Armor set nodes:** Existing set hand-ins cover Tungsten, Coresteel, Deadzone, Reinforced Iron, Sun, Heat Resistant, and Steel armor. Treat full sets as optional equipment checks unless a downstream activity genuinely requires their protection.
- `[TODO: verify in code]` Remaining alloy acquisition recipes and pre-existing custom armor perks outside `JourneyAlloys` (Glass, Prismatic, Sun, Heat Resistant, Tungsten, Coresteel, Deadzone, Phase Steel, Blood).

---

## 7. Worldgen, Inner Biomes & The Great Journey

### Inner Overworld Journey Biomes
- **Sources:** `worldgen/JourneyBiome.java`, `agriculture/JourneyFlower.java`.

| Biome | Terrain | Tree | Wild Flower | Notable Exclusives |
| --- | --- | --- | --- | --- |
| River Meadow (34) | MeadowSoil | Willow | Waterleaf | Pale Sap (sap tap) |
| Chalk Hills (35) | Chalk | WhiteOak | Whitebell | Platinum ore (Y 12–46), Amber Resin (sap tap) |
| Bog (36) | Peat | Alder | Bog Flower | Pale Sap (sap tap) |
| Misty Jungle (37) | JungleSoil | TallCedar | Glow Flower | Amber Resin (sap tap) |
| Snowy Valley (38) | FrostSoil | SnowPine | Snow Flower | Frost Gum (sap tap) |
| Dry Flats (39) | PackedSand | DryPalm | Dry Leaf | Frost Gum (sap tap) |
| Volcanic Caldera (40) | CalderaBasalt + CharredVent | Ashthorn | Magma Blossom | Vulcanite ore (Y 12–60, diamond pickaxe), Cinder Skeleton; extreme heat (needs Heat-Resistant/Solar Quartz/Tempersteel armor; roofs do not shield) |
| Glacial Frostpeak (41) | Froststone + PackedGlacialIce | RimeFir | Rime Bell | Borealite ore (Y 12–60, diamond pickaxe), Frost Walker Zombie; extreme cold (needs Cryolite/Tempersteel armor) |

### Railroad controls
- `mixin/entity/EntityMinecartMixin.java` and `EntityMinecartFurnaceMixin.java`. High-speed carts cap rider thrust at 0.4 motion and straight travel at 1.2 blocks/tick. A ridden cart travels 75% of its motion before the travel cap. Powered rails add 0.19 motion per tick (0.21 for high-speed engines, 0.10 for standard engines). Curves and uphill approaches retain the lower limit.
- Coal supplies engine driver thrust. Powered rails and coasting work with no fuel or rider. Engines automatically couple adjacent rideable and chest carts in loaded chunks. Reverse input brakes. Existing derail and fluid timers detach trains.

### The Great Journey (Outer Overworld Rings)
- **Sources:** `worldgen/OverworldTierHelper.java`, `worldgen/OverworldOuterBiomes.java`.
- **Global rules:** Distances measured from world spawn. Mob scaling begins at `5,000` blocks. **Nether portals are blocked** at `>= 20,000` Overworld (`>= 2,500` Nether). No vanilla caves between `30,000` and `50,000`. Stronghold sits at `51,024` blocks. Death in outer rings returns players to world spawn. Intended first crossing is a railroad + minecart-chest expedition; post-Dragon **Phase Steel Portals** unlock revisiting.
- **Rings:**
  - `20,000–30,000`: **Deadzone** (Gravitite nodes; Shadow Zombie, Ender Skeleton, Outer Wither Skeleton, Black Widow Spider, Void Creeper, Enderman, Deadzone Ghast).
  - `30,000–35,000`: **Cruel Desert** (Solar Quartz nodes; no lakes/trees/plants; Faux Villager, Fire Spider, Inferno Skeleton, Fire Creeper, Mummy Zombie).
  - `35,000–40,000`: **Great Void** (Aether Chunks; angel mobs).
  - `40,000–45,000`: **Lost Ocean** (Abyss nodes; Acid Ghasts, Acid Squids).
  - `45,000–50,000`: **Frozen Wastes** (Cryolite nodes; Ice Golems, Ice Skeletons, Ice Zombies).

---

## 8. Post-Dragon End, Phase Portals & Endgame

- **Sources:** `world/PhasePortalManager.java`, `world/PhasePortalData.java`, `world/ChunkLoaderManager.java`, `POST_DRAGON_PROGRESSION.md` (`[TODO: verify in code]` latest beta-4031 changes against `POST_DRAGON_PROGRESSION.md`).
- **End supply lines:** Unlocked via `BRING_EYE_OF_ENDER_ECLIPSE` → `ENTER_POST_DRAGON_ERA` (checks live world post-dragon state). Gather End Stone, Raw Mercury Crystals (`mercuryOreNode`), Ender Crystals, Ender Shells, Eclipse Shards, and Pale Root (Pale Root only grows on End Farmland `>= 1,000` blocks from End origin).
- **Phase Steel & Phase Portals:** Built via the **Ender Assembler** (4 Purple Gems, 2 Fired Crucible Liners, 4 Steel Armor Plates, 2 Soulforged Steel Ingots, 2 Nickel Machine Parts, 2 Precision Crystal Gears). Phase Portals use 4x5 frames (corners required), **16 color channels**, require chunkloading, and transport players, entities, and items across dimensions and long distances; exiting `EntityItem` and `EntityMinecart` entities are nudged forward out of the destination portal (`PhasePortalManager.java`).
- **End mob variants (`beta-4040`):** `EntityEnderScuttler` (`2369`) and `EntityVoidShade` (`2370`) spawn naturally in the End (`NMInitializer.initMobSpawning`).
- **Nightmare Merchant progression:** Ranks 1 → 5 via Essences (Essence of The End → Essence of Teleportation → outer-ring/Disorder → Nightmare) culminating in trading Essence of Nightmare + 24 emeralds for 4 Blood Bone Blocks (`POSSESS_BLOOD_BONE_4`).

---

## 9. Skill Tree & Persistence Overview

- The player who successfully unlocks a skill through the book hears the level-up sound and sees a burst at the node. Syncs, failed clicks and other players' unlocks do not trigger it (`skill/SkillNet.java`, `skill/gui/GuiSkillTree.java`).
- **Sources:** `skill/NMSkillNodes.java`, `skill/SkillRewardActions.java`, `skill/SkillLockedCrafting.java`, `skill/SkillRecipeGates.java`, `skill/SkillTreeData.java`, `skill/WorldSkillData.java`, `tools/skill_progression_order.txt`.
- **Scope split:** Personal rewards vs. shared world rewards (`requireWorldSkills` required for autonomous machine recipes).

---

## 10. `beta-4040` Industrial, Survival & Biome Expansion

- **Sources:** `expansion/IndustryRecipes.java`, `util/JourneyRecipes.java`, `item/JourneyAlloys.java`, `util/JourneyThirst.java`, `util/JourneyTemperature.java`, `mechanical/MechanicalStressManager.java`, `block/blocks/BlockEventCondenser.java`, `block/tileEntities/EventCondenserTileEntity.java`, `block/tileEntities/AlchemicalColumnTileEntity.java`.
- **Lethal Thirst & Temperature Survival:**
  - Thirst (`JourneyThirst.java`) is lethal at 0 hydration and prevents sprinting; `Hydration Discipline I/II` (`BRING_CLAY_CUP_4`, `BRING_IRON_BOTTLE_2`) reduce drain by 15%/30%.
  - `util/ThermalBalance.java` updates once per second. Before world time 120,000, ambient drift is 1/s and all temperatures are capped at ±60. Afterward, base drift is 2/s normally, 3/s in scorching or glacial climates and 4/s in water. A dark mild night targets −80. A roof below Y55 can lower the target to −85. Block light above 5 and intact armor offset cold. Roofs block rain and regular desert sun.
  - Outward drift scales to 80% before hardmode, 100% in hardmode, 110% post-Wither and 120% post-Dragon (`mixin/MinecraftServerMixin.java`). Easy combat multiplies by 90% and Thermal Resilience I/II by 80%/60%, rounded to a whole percent. Recovery keeps its normal speed.
  - Nearby lava, fire, stoked fire and lit campfires warm dry players toward +28 at up to 12/s. Burning targets +100 at 18/s and lava contact takes priority at 36/s, subject to exposure scaling, heat protection and the grace cap. The synced thermometer changes at ±2, ±12, ±32, ±70 and ±90 (`NightmareMode.preInitialize`, `ThermalBalance.frame`).
  - `util/JourneyTemperature.java` applies Slowness at −70 or Mining Fatigue at +70. At +90, heat also costs 1 thirst per 300 ticks and causes periodic nausea. At ±90 or beyond, check for 1 damage every 100 ticks outside hurt immunity. The Nether, Cruel Desert and Frozen Wastes use their own damage rules instead (`mixin/entity/EntityPlayerMixin.java`, `EntityPlayerMPMixin.java`).
  - Full Wool-Lined Leather, Cryolite or Tempersteel prevents Frozen Wastes exposure. Cryolite and Tempersteel also cancel cold drift. Full intact Tempersteel cancels heat drift and protects against ambient ignition in the Cruel Desert and Nether (`util/ArmorSetHelper.java`). Direct fire and lava damage still apply.
  - Extreme Overworld biomes (`VOLCANIC_CALDERA` 40, `GLACIAL_FROSTPEAK` 41) yield `Vulcanite` (`vulcaniteOre` `2634`) and `Borealite` (`borealiteOre` `2635`), smelted with Quartz Dust in a Stoked Crucible and alloyed with Tungsten + Dense Netherrack Core (2 ingots) or Tier 3 Nether Post `Tempersteel Flux` (3 ingots) into **`Tempersteel`** (`JourneyAlloys.TEMPERSTEEL`, block `2636`).
- **Mechanical Transmission & Multi-Tier Machinery:**
  - **Transmission:** `Reinforced Gearbox` (`2546`, 256 stress cap, 10 SU, immune to pollution breakage); `Safety Clutch` (`2547`/`2652`, trips non-destructively on overload AND disengages Wind Mill-fed lines during non-desert thunderstorms); `Mechanical Wrench` inspects Cistern heat/stir/fluid/progress directly.
  - **Millstone Ladder:** Regular (32 SU, 1600t) → Obsidian (32 SU, 800t, 30% poll) → `Platinum Millstone` (`2549`, 36 SU, 480t, 20% poll) → `Refined Prismatic Millstone` (`2550`, 40 SU, 320t, 10% poll) → `Ender Millstone` (`2653`, 44 SU, 200t, 0% poll). Times precede speed bonuses. Pollution is per second relative to a regular Millstone (`mixin/blocks/MillstoneTileEntityMixin.java`, `mechanical/MechanicalStressManager.java`).
  - **Vessel speed** (`mixin/blocks/CookingVesselTileEntityMixin.java`, `block/blocks/AlloyCauldronBlock.java`, `AlloyCrucibleBlock.java`). Coresteel, Soulforged and Phase Steel Cauldrons cook at 1.4x, 2x and 2.75x regular speed on both heat settings. Soulforged and Ender Crucibles run at 1.65x and 2.4x regular speed only when stoked.
  - **Forge recipes** (`block/tileEntities/HellforgeTileEntity.java`, `TungstenForgeTileEntity.java`, `AlloyForgeTileEntity.java`, `block/blocks/AlloyForgeBlock.java`, `mixin/BTWPluginMixin.java`). Tungsten, Deadzone and Ender Forges support both Oven Smelting and Tungsten Chunk processing. Tungsten runs at 3x Hellforge speed. Deadzone doubles Tungsten speed and extends fuel burn time by 1.5x. Ender stays fully heated at 3x Tungsten speed without fuel or adjacent lava and rejects fuel insertion.
  - **Saw Ladder:** BTW Saw (44 SU) → `Platinum Saw` (`2640`, 38 SU, 90t, low poll) / `Diamond Saw` sidegrade (`2654`, 56 SU, 60t, normal poll) → `Blood Saw` (rebalanced: requires mech power, 28 SU, 50t) → `Steel Saw` (`2655`, 16 SU, 36t, 0 poll, 12 dmg) → `Deadzone Saw` (`2780`, 0 SU self-powered, 28t, 20 dmg) → `Ender Saw` (`2781`, 0 SU self-powered, 20t, 28 dmg + 50% bonus kill loot).
  - **Cistern items** (`block/NMBlocks.java`, `item/items/ItemStation.java`). Item 380 places the base cistern. Each upgrade has one placeable item at the existing block ID for recipes, creative, pick block and drops. All tiers share the base fluid rules and display a waiting compound when no basic fluid is present.
  - **Tempersteel** (`util/NMFireproofItems.java`, `util/NetherItemHelper.java`). Ingot, flux, storage block, hammer, all six tools and all four armor pieces survive Nether entry and count as fireproof items. This does not confer fire immunity on the wearer.
  - **Cistern Ladder:** Base Cistern → `Platinum` (`2641`), `Refined Diamond` (`2642`), `Blood` (`2658`), `Steel` (`2659`), `Phase Steel` (`2782`) — scaling processing speed, heat reserve, drain pollution reduction, and rare-ore failure reduction.
  - **Cauldrons, Crucibles, Forges, Anvils & Drying:** `Coresteel` (`2643`) / `Soulforged` (`2644`) / `Phase Steel` (`2783`) Cauldrons; `Soulforged` (`2787`) / `Ender` (`2788`) Crucibles; `Deadzone` (`2785`) / `Ender` (`2786`) Forges; `Coresteel` (`2645`) / `Platinum` (`2646`) Metal-Affinity Anvils; `Solar Drying Cabinet` (`2544`, axle 16 SU, daylight) → `Diamond Solar Drying Cabinet` (`2784`, axle 24 SU, 24/7); `Industrial Alchemical Column` (`2676`, 2x speed, 6 sockets, compatible with `BrewingInterface`); `Expedition Air Pump` (`2543`, axle 48 SU, 16-block oxygen field + flask/tank refill); `Armor & Kit Stand` (`2545`).
  - **Automation & Logistics:** `Deep-Core Extractors` (`2660:0..4`, Cobalt T2, hopper-extractable via `IndustrialPorts`); Tiered **Blood Condensers** (`2789` Base 9s/8r/0.8%, `2790` Steel 18s/14r/3.2%, `2791` Dark 27s/20r/8% before Blood Harvest) and **Eclipse Condensers** (`2792` Base 9s/8r/2%, `2793` Quicksilver 18s/14r/6%, `2794` Phase 27s/20r/12%) auto-vacuuming & passively extracting event drops from nearby hostile kills; Hopper/Chute filter inserts (`Slag Grate`, `Ore & Ingot Mesh`, `Botanical Sieve`).
- **Chemistry, Alloys, Crops, Sap & Fishing:**
  - **Chemistry-Only Cobalt** (`JourneyAlloys.COBALT`, block `2648`): Nickel Washed Concentrate + HCl + Ash (Brine Cistern, 10% recoverable failure) → `Impure Cobalt Slurry` → Etching Bath Brewing (`Cobalt Precipitate`) → Stoked Crucible (`Cobalt Ingot`) → Hammer (`Cobalt Plate`); full Cobalt Armor grants 6.5-block Magnetic Draw (sneak to pause) + 65% knockback resistance.
  - **Graphite** (`JourneyAlloys.GRAPHITE`): `Graphite Fiber Laminate` → stealth/sprint scouting armor; `Refractory Graphite Bricks` (`2649`) woven into upgraded machinery.
  - **Alloy Hammers:** `Cobalt`, `Coresteel`, `Tempersteel` (2 hits/swing); `Platinum`, `Deadzone`, `Phase Steel` (3 hits/swing) via `HammerWork`.
  - **Focused Rare-Fish Chemistry:** `Pufferfish`, `Anglerfish`, and `Oarfish` + flowers yield 12–16 `Brew Powder` in a Cistern or serve as alternative `Night Base`/`Bitter Base` inputs; `Fishing Skimmer` suppresses ordinary water debris.
  - **Post-Wither Hydrothermal Emerald:** 32 Quartz Blocks + 16 Ash + 8 Green Dye + 8 Brew Powder (Slurry, Heat 3) → 1 Emerald (`KILL_WITHER` + `BRING_BREW_POWDER_8`).
  - **Six-Biome Sap Tapping:** `Pale Sap` (Glue, Insulated Seal complement), `Amber Resin` (`Waterproofing Wax` → `Pitch Briquette` / Iron Rain Barrel alt), `Frost Gum` (`Thermal Balm` → Thermal Resilience II / Lined Coat / Carbon Suspension alt) — complements `Sealing Resin` without obsoleting it.
  - **Nether Native Crops & Canteen Infusions:** `Cinder Stalk` (`2682`, Nether Farmland) and `Soul Bulb` (`2683`, Fertile Netherrack) seeds found in Nether Fortress/Temple chests and Tier 1–2 Nether Posts; renewable Brimstone, Glowstone Dust, Obsidian Shards (Cistern), and Fire/Night Base. `Miner's Tonic`, `Firewalker's Draft`, `Heat-Relief Tonic`, and `Wayfarer's Draught` infuse permanently into Steel / Phase Steel bottles (`ExpeditionInfusions.java`).
