# Journey Mode Expansion Brief — Part 2: Overnight Systems Pack (Features #25–#50)

> **Purpose:** Continuation of `JOURNEY_EXPANSION_BRIEF.md` (#1–#24) for overnight autonomous worker execution on the same expansion branch. These 26 systems push Journey Mode's **bold, interconnected, systems-first** philosophy across steam power, agriculture, chemistry, Nether sustainability, sidegrade equipment, Great Journey logistics, End depth, and Temperature/worldgen payoffs.
>
> **Mandatory rules still apply verbatim from `JOURNEY_EXPANSION_BRIEF.md` Section 0, `AGENTS.md`, `JOURNEY_DESIGN_GUIDE.md`, and `JOURNEY_PROGRESSION_REFERENCE.md`:**
> - **NO** hotbar-adjacent slot-wrap rituals (`slot + 1` wrapping, sneak-click air gimmicks).
> - **NO** timid museum-piece toys or chore-for-trinket minigames.
> - **NO** F3 coordinate assumptions or GPS/coord readouts anywhere.
> - **NO** custom NBT/MCEdit structures and **NO** item elevators.
> - **NO** hallucinated ores/items—verify every symbol against `NMItems.java`, `NMBlocks.java`, `JourneyAlloys.java`, `NMSkillNodes.java`, and `tools\recipe.cmd`.
> - **Branch commit ordering:** Keep **all non-worldgen pillars (H–L, #25–#47)** BEFORE the worldgen commits (**Pillar G #23–#24 + Pillar M #48–#50**) so non-worldgen systems can be reviewed and merged onto existing saves independently of chunk-reset features.
> - **One feature per commit**, Pixel Workbench native 16×16 textures for every new asset (visually inspected via `gallery` / `render`), `gradlew.bat compileJava` + `tools\export_recipes.cmd` + `tools\recipe.cmd --json --compact`, update `JOURNEY_PROGRESSION_REFERENCE.md`, and append all commits/IDs/playtest notes to `docs/journey-expansion-manifest.md`.

---

## Pillar H — Bold Systemic Reworks & Headline Mechanics (#25–#29)

### 25. Steam Boiler & Mechanical Steam Turbine (Fuel-Driven Mechanical Power)
- **Hook:** *"Run a heavy mechanical factory deep underground or inside the Nether by firing up a real coal/lava Steam Boiler and Turbine—at the cost of water, fuel, and heavy industrial pollution."*
- **Design:** Two clean, simple industrial blocks (`NMBlocks`, zero cluttered GUI):
  - **Industrial Steam Boiler:** Placed over fire, stoked fire, or lava (or fueled directly with coal/charcoal via side hopper/right-click). Consumes **clean water** (bucketed in, piped from adjacent `BlockRainBarrel`, or filled via `CisternDrain`) to build internal steam pressure. Emits noticeable steam particles and heavy chunk pollution (`40` per coal / `6/s` while firing).
  - **Mechanical Steam Turbine:** Placed directly above or horizontally adjacent to an active Steam Boiler. Acts as a **true BTW mechanical power source** in `MechanicalStressManager` with **`384` stress capacity** (beating Water Wheel / Vertical Wind Mill `256`!)—purpose-built to drive high-stress `Platinum Millstones` (`72`), `Expedition Air Pumps` (`48`), and deep-cave or Nether automated lines where wind and water wheels fail. Stops cleanly if boiler runs dry or loses heat.
- **Recipe & Gate:** Boiler (`NMItems.reinforcedIronPlate` + `NMItems.porousCeramic` + `NMItems.insulatedSeal` + `NMItems.nickelHeatComponent`); Turbine (`NMItems.tungstenPlate` + `NMItems.cobaltIngot` + `BTWBlocks.gearBox` + `NMItems.crystalPrecisionGear`). Gated by `BRING_BREW_POWDER_8` + `BRING_TUNGSTEN_PLATE_8`.

### 26. High-Tier Industrial Forges (Coresteel Blast Forge & Soulforged Crucible)
- **Design:** Extend the smelting/crucible ladder with two late workhorse blocks:
  - **Coresteel Blast Forge:** Upgraded `Hellforge` (`BlockHellforge` / `HellforgeTileEntity` subclass) running on horizontal lava + coal/fuel, smelting blooms/ores **`2×` faster than Hellforge**, supporting clean hopper automation (top in, side fuel, bottom out), and generating chunk pollution (`8/s` while active). Gated by `BRING_CORESTEEL_PLATE_8`.
  - **Soulforged Crucible:** Upgraded stoked crucible block processing crucible recipes **`1.65×` faster** than the standard BTW Crucible, reducing fuel wait times on heavy late-game alloy batches (Platinum, Soulforged Steel, Deadzone Alloy). Gated by `BRING_SOULFORGED_STEEL_INGOT_8`.

### 27. Mechanical Irrigation Sprinkler & Compost Vat (Sustainable `ChunkAttribute` Agriculture)
- **Hook:** *"Counter soil exhaustion sustainably with mechanical irrigation and bulk organic composting—without trivializing Terrain Extractors."*
- **Design:**
  - **Mechanical Irrigation Sprinkler:** Axle-powered (`24` stress) block fed with water (adjacent water source or Rain Barrel). Periodically sprays visible water particles across a 9×9 area, hydrating nearby farmland cleanly and slowly restoring `ChunkAttribute.MOISTURE` in its chunk while running.
  - **Compost Vat:** Hopper-friendly no-GUI basin (`ISidedInventory`: top/sides in, bottom out) that converts bulk organic surplus (seeds, hemp chaff, rotten flesh, spoiled/excess crops, dung, plant fiber) over time into **Rich Compost**—a balanced farm fertilizer that gently replenishes `NITROGEN`, `POTASSIUM`, and `POROSITY` in a chunk (weaker per application than dedicated chemistry crystal fertilizers, but 100% farm-renewable!).

### 28. Automated Terrain Extractors & Tier 2 Cobalt Extractor
- **Problem:** Terrain Extractors currently require manual pickup; adding hopper output closes the automation path planned since Round 1.
- **Design:**
  - Upgrade `TerrainExtractorTileEntity` to implement `ISidedInventory` so hoppers and `ChuteHopper`s can automatically extract produced resources from the bottom/sides.
  - Add a **Tier 2 Deep-Core Extractor** (crafted from standard Extractor + `Cobalt Plates` + `Nickel Machine Part` + `Gear Box`, gated by `BRING_COBALT_PLATE_8`): requires **mechanical axle power (`32` stress)**, harvests **`1.75×` faster**, and drains **`30%` less chunk soil attribute per output**, rewarding players for upgrading extractors instead of relocating cheap arrays. Still zero direct pollution!

### 29. Blood Moon Condenser & Eclipse Collector (Outdoor Risk-Reward Shrines)
- **Hook:** *"Instead of hiding in a dirt hole during Blood Moons and Eclipses, set up an exposed outdoor collector and defend it for rare condensed resources."*
- **Design:** Two open-sky basin blocks (no GUI—right-click to collect, hopper-extractable from bottom):
  - **Blood Condenser:** Only charges under **open sky during an active Blood Moon** (and charges faster when hostile mobs die nearby!), condensing **Condensed Blood Drops / Blood Orb shards** (weaving into Blood Metal / Blood Saw progression).
  - **Eclipse Collector:** Only charges under **open sky during an active Eclipse**, condensing **Eclipse Shards / Luminous Dust** (weaving into post-Dragon / End preparation).
- **Anti-Cheese:** Must see open sky (`canBlockSeeTheSky`), never progresses offline/unloaded, and only advances while the player is actually within active chunk range (encouraging real outdoor base defense).

---

## Pillar I — Deepening Chemistry, Brewing & Alchemy (#30–#34)

### 30. Industrial Alchemical Column (Tier 2 Compound Brewing Stand)
- **Design:** An upgraded Compound Brewing station (`NMBlocks`, crafted with `NMItems.platinumMesh`, `NMItems.quartzglassPlate`, `NMBlocks.brewingInterface`, `NMItems.insulatedSeal`, `NMItems.cobaltPlate`; gated by `BRING_PLATINUM_INGOT_8` + `BRING_BREW_POWDER_8`).
- **Effect:** Runs all `CompoundBrewingRecipe`s at **`2×` speed** and processes **up to 6 bottom slots per batch** (drawing proportionally from the loaded Cistern compound, still strictly `<= 1/4` cistern per run) with clean hopper automation for industrial chemistry (`Etching Bath`, `Carbon Suspension`, `Platinum Catalyst`, `Cobalt Precipitate`).

### 31. Automated Cistern Feed Valve & Signal Stoked Grate
- **Design:** Two clean BTW-style redstone/mechanical Cistern helpers:
  - **Cistern Feed Valve:** Placed horizontally beside a `Cistern` and an adjacent `BlockRainBarrel` (or water source). When powered by a redstone pulse or continuously enabled, automatically refills an empty Cistern with Water (or Brine if fed salt/brine barrels), removing the manual bucket chore from automated Cistern chains.
  - **Signal Stoked Grate:** Placed directly beneath a Cistern, Cauldron, or Crucible (crafted with `NMItems.signalAlloyPlate` + `BTWBlocks.hibachi` + `NMItems.nickelHeatComponent`). While redstone-powered, sustains reliable **Heat Level 2** (or **Heat Level 3** when fed bellows/axle power), letting late factories toggle Cistern chemistry heat cleanly with redstone logic!

### 32. Advanced Canteen Infusions (Zero Inventory-Slot Bloat)
- **Design:** Expand `WaterVesselInfusionRecipe` + `CompoundBrewingRecipe` so `Steel Bottle` and `Phase Steel Bottle` can hold **3 new Journey Mode utility brews** (giving chemistry huge exploration value without wasting extra hotbar slots):
  - **Miner's Tonic:** Brewed in `NIGHT_BASE` (`Anglerfish` or `Glow Flower` + `Quartz Dust`) — each canteen sip grants 90s of **Haste I + Night Vision**.
  - **Firewalker's Draft:** Brewed in `FIRE_BASE` (`Dry Leaf` or `Magma Blossom` + `Brine/Ice`) — each canteen sip grants 90s of **Fire Resistance** and cools body temperature (synergizes directly with Pillar G Temperature!).
  - **Wayfarer's Draught:** Brewed in `POTION_BASE` (`Waterleaf` + `Pinkbell` + `Sugar`) — each canteen sip grants 90s of **Speed I** and reduces fall impact slightly.

### 33. Six-Biome Sap Tapping & Resin Chemistry (`BlockSapTap.java`)
- **Problem:** `BlockSapTap` already exists, and 6 custom Journey biomes each have their own renewable tree (`Willow`, `WhiteOak`, `Alder`, `TallCedar`, `SnowPine`, `DryPalm`).
- **Design:** Allow `BlockSapTap` on the 6 Journey tree logs to yield **3 distinct specialty saps/resins** (grouped cleanly so inventory doesn't bloat with 6 redundant items):
  - **Pale Willow / Alder Sap** (`Willow`, `Alder`) → alternate **Sealing Resin** Cistern shortcut (`2×` output).
  - **Amber Cedar / White Oak Resin** (`TallCedar`, `WhiteOak`) → **Waterproofing Wax** (craftable into reinforced Rain Barrel upgrades or boat/gear sealing recipes) and high-grade fuel binder.
  - **Frost Pine / Dry Palm Gum** (`SnowPine`, `DryPalm`) → **Thermal Balm / Stabilizer** feeding into Temperature gear & `Carbon Suspension` recipes.

### 34. Acidic Ore Leaching (Rare-Ore Yield Multiplier for Platinum & Mercury)
- **Design:** Strictly following the rare-ore-only rule (never mass-produced bulk ores!), add an optional late Cistern chemistry route in **`ETCHING_BATH`**:
  - `2× Raw Platinum` + `1× Quartz Dust` + `Brew Powder` in `ETCHING_BATH` (heat 3, 24 stirs, 3600 ticks) → `3× Platinum Dust` (smelts 1:1 to `Platinum Ingot`, i.e., **`1.5×` yield!**) + **10% `Failed Platinum Leach`** (recoverable in Brine + `Lithium Stabilizer` → `1× Platinum Dust`) + 20% `refinementWaste`.
  - `2× Raw Mercury Crystal` + `1× Acid Crystal` + `Brew Powder` in `ETCHING_BATH` (heat 2, 18 stirs, 2400 ticks) → `3× Washed Mercury Concentrate` (`1.5×` mercury yield!).

---

## Pillar J — Nether Progression, Sustainability & Logistics (#35–#38)

### 35. Nether Geothermal Condenser (Earned Nether Water Source)
- **Hook:** *"Water boils away in the Nether—so extract trace moisture from Netherrack and Soul Sand inside a pressurized condenser."*
- **Design:** A post-Tier-1 Nether Post machine (`NMBlocks`, fireproof `NMNetherItemBlock`, crafted with `NMItems.tungstenPlate` + `NMItems.quartzglassPlate` + `NMItems.porousCeramic` + `NMItems.insulatedSeal`). Takes `Netherrack` or `Soul Sand` (hopper or right-click) + ambient Nether heat (or fire beneath) and slowly condenses **Dirty Water** into an internal reservoir (`up to 8 drinks`), filling empty `woodCup` / `ItemWaterVessel`s as dirty water on right-click (which players then purify in a Cauldron/Oven). Gives Nether bases a grounded survival answer to lethal Thirst!

### 36. Nether Post Tier 4 & Late Trade Economy
- **Design:** Add late industrial trades across Tier 2 / Tier 3 Nether Post villagers (and optional Tier 4 promotion milestone if clean) so Nether villagers remain valuable in late progression:
  - Buy bulk chemistry goods (`Graphite`, `Carbon Plate`, `Platinum Flux`) for Nether-native industrial goods (`Dense Netherrack Core`, `Soul Urn`, `Brimstone`, `Blaze Rod` shards, and **Thermalloy Flux** connecting Pillar G's extreme-biome alloy directly into Nether villagers!).

### 37. Fireproof Tungsten Hoppers & Armored Nether Carts
- **Design:**
  - **Tungsten Hopper / Fireproof Chute Hopper:** Fireproof (`INetherItem`), explosion-resistant hopper transferring items at **`1.5×` speed**, crafted with `NMItems.tungstenPlate` + `BTWBlocks.hopper` / `NMBlocks.chuteHopper`. Built for Nether automation and lava-adjacent forges without melting or blowing up to Ghasts.

### 38. Nether Native Agriculture (2 Cultivable Nether Crops)
- **Design:** Expand `BlockNetherFarmland` / `BlockFertileNetherrack` with **2 cultivable Nether crops** (standard growth stages, EMI habitat hints, renewable seeds):
  - **Cinder Stalk:** Found sparingly in the Nether / traded at Tier 1–2 Nether Post; harvested for **Cinder Grain** (mills into renewable `Brimstone` / Nether fuel grit).
  - **Soul Bulb:** Grown on `BlockFertileNetherrack`; harvested for **Soul Petals** (feeds `FIRE_BASE` / `NIGHT_BASE` Cistern compounds and late potion brewing).

---

## Pillar K — Sidegrade Armors, Heavy Tools, Wrench & Hopper Sorting (#39–#43)

### 39. Three Distinct Sidegrade Armor Sets (Activity-Swapping Payoff)
- **Design:** Complete or upgrade 3 sidegrade sets so players have rich, meaningful kits to hang on their `Armor & Kit Stand`:
  - **Tungsten Heavy Armor (Juggernaut / Workshop Suit):** Full set grants **80% knockback resistance**, **50% reduced hammer/anvil hunger exhaustion**, and resistance to Ghast/blast durability shredding.
  - **Signal Alloy Armor (Engineer / Rail-Runner Suit):** Expand the existing powered-rail boost in `EntityPlayerMixin`—full set also grants **+20% movement speed on Roads/Asphalt**, and automatically warns the wearer (chat + chime) when they inspect or stand near an overstressed or pollution-critical Gearbox before it snaps!
  - **Prism-Diving Armor Upgrade / Set Bonus (Deep-Sea Hunter):** Wearing sealed `Diving Mask` + `Diving Tank` + `Nickel/Platinum Work Legs & Boots` (or a dedicated **Abyssal / Prism Diver** upgrade) grants **full underwater mining speed** (removes water break penalty), **underwater Night Vision**, and **+30% damage vs. Giant Squid / aquatic mobs**.

### 40. Heavy Hammers & Phase-Steel Auto-Anvil Overdrive
- **Design:**
  - **Tungsten Hammer, Cobalt Hammer, and Platinum Hammer:** Count as **2 hits per manual swing** (3 hits for Platinum Hammer!) on Hammer Anvils, with huge durability and full compatibility inside Automated Anvils (`TileEntityHammerAnvil`).
  - **Tier 4 Auto-Anvil Upgrade (Phase-Steel Overdrive):** Extends `AutoAnvilUpgrade` (post-Dragon Phase Steel + `Platinum Catalyst`) to process anvil recipes at **`3×` speed**, zero anvil wear, and zero hammer required—ultimate endgame metallurgy automation.

### 41. Precision Mechanical Wrench (All-in-One Industrial Diagnostic Tool)
- **Design:** Upgraded `ItemMechanicalWrench` crafted with `NMItems.signalAlloyPlate` + `NMItems.platinumIngot` + `NMItems.crystalLens`.
- **Effect:**
  - Right-click / sneak-right-click on any mechanical block, Cistern, Solar Cabinet, Air Pump, Boiler, or Batch Governor to read **complete, readable live diagnostics**: exact network stress (`used / cap`), gearbox local stress, chunk pollution + machine emission rate, **Cistern heat band + missing stirs/blockers**, and Boiler steam pressure.
  - Rotates mechanical blocks cleanly without breaking them. Zero F3 coordinates printed!

### 42. Industrial Hopper Filter Inserts (Pure BTW Automation Sorting)
- **Design:** Add **3 craftable filter inserts** usable in standard BTW Hoppers / `ChuteHopper`s (extending BTW's wicker / iron-bars filter pattern—zero bloated pipe mods!):
  - **Slag Grate:** Passes *only* waste/failure byproducts (`refinementWaste`, `failedDiamondRefinement`, `failedCobaltPrecipitation`, `failedPlatinumLeach`, `ash`, `dung`)—automatically cleans clutter out of Cistern factory lines!
  - **Ore & Ingot Mesh (`Platinum Mesh` / `Nickel`):** Passes only raw ores, chunks, dusts, ingots, nuggets, and plates.
  - **Botanical Sieve:** Passes only seeds, flowers, saplings, hemp, and plant fibers—clean farm sorting!

### 43. Insulated Expedition Bedroll (Tier 2 `BlockCrudeBedroll`)
- **Design:** Crafted from `NMBlocks.crudeBedroll` + `Wool` + `Leather` + `Sealing Resin` + `Graphite`.
- **Effect:** Portable expedition shelter mat for long journeys: protects against night cold/rain chill (synergizes with Pillar G Temperature!), reduces fatigue/hunger tick during rest, and never breaks BTW's Great Journey spawn rules (still returns to world spawn on death in outer rings).

---

## Pillar L — Great Journey Outer Rings, End & No-Coords Scouting (#44–#47)

### 44. Distinct Outer-Ring Environmental Hazards (Making All 5 Rings Feel Alive)
- **Design:** Give each of the 5 Great Journey rings (`OverworldTierHelper.Region`) a clear, counterplayable environmental signature so swapping sidegrade armors on your supply train actually matters:
  - **Deadzone (`20k–30k`):** Periodic shadow-chill / blindness fog pulses if not near strong light (`Crystal Torch` or `Deadzone`/`Night Vision` gear negates it).
  - **Cruel Desert (`30k–35k`):** Intense un-roofable daytime heat (negated by `Heat Resistant`, `Solar Quartz`, `Thermalloy`, or `Firewalker` canteen).
  - **Great Void (`35k–40k`):** Thin-air altitude drain + strong horizontal void gusts (countered by `Expedition Air Pump` / `Diving Tank` + `Gravitite` / `Tungsten` knockback resistance).
  - **Lost Ocean (`40k–45k`):** Corrosive acid rain / acid-water ticks (countered by `Abyss` armor or sealed diving gear).
  - **Frozen Wastes (`45k–50k`):** Piercing blizzard cold (countered by `Cryolite` / `Thermalloy` armor + fire).

### 45. Phase Portal Logistics — Hopper-Fed Chunk Loaders & Portal Catch Chest
- **Design:**
  - Allow hoppers to automatically feed charge/fuel items into `BlockChunkLoader` so remote Great Journey and End `Phase Steel Portal` hubs stay reliably chunk-loaded from an automated supply chest.
  - Add a **Phase Catch Chest** (`NMBlocks`, crafted with `BTWBlocks.chest` + `NMItems.phaseSteelPlate` + `NMItems.enderMechanism`): placed adjacent to a `BlockPhasePortal`, it automatically captures incoming item entities arriving through that portal's color channel into its inventory (hopper-extractable!) instead of spilling items all over the floor.

### 46. End Farming Expansion (`Void Lotus`) & 2 Clean End Mob Variants
- **Design:**
  - **Void Lotus Crop:** Grown on `BlockEndFarmland` (`>= 1,000` blocks from End origin, standard stages + EMI habitat hint). Harvested petals brew in `NIGHT_BASE` / `ETCHING_BATH` into **Phase Stabilizer**, giving established End farms an efficient recipe route for `Phase Cell`s and `Ender Mechanism`s.
  - **Mercury Husk (End Zombie Variant):** Armored metallic zombie variant spawning near Outer End Mercury nodes—immune to arrows, slow heavy melee, drops `mercuryPowder` / raw mercury chips.
  - **Eclipse Wraith (End Blaze/Ghast Variant):** Floating dark-purple variant hovering over Outer End islands—fires slow, clearly telegraphed void bolts that inflict brief Blindness I (3s), drops `eclipseShard` / `enderDust`.

### 47. Soil Auger (No-Coords Chunk Scouting Tool)
- **Design:** Simple handheld metal auger (`NMItems`, crafted from `Iron/Nickel Ingot` + `Gear` + `Shaft`, zero paper plates, zero hotbar-wrap rituals!). Right-click any dirt, grass, sand, or soil block to read that chunk's **5 Soil Attributes (`Moisture`, `Nitrogen`, `Potassium`, `Acidity`, `Porosity`) and Pollution band** cleanly in chat. Makes scouting farm plots and Terrain Extractor sites intuitive and rewarding—with **zero X/Y/Z coordinates**.

---

## Pillar M — Worldgen Extensions (Isolated at Branch Tip Alongside Pillar G!) (#48–#50)

> **ISOLATION REQUIREMENT:** Commit Pillar M (`#48–#50`) strictly right after Pillar G (`#23–#24`) at the tip of the branch.

### 48. Deep-Earth Geothermal Vents
- **Design:** Rare underground **Geothermal Vent** rock blocks (`Y 8–28`, newly generated Overworld chunks) emitting rising steam/heat particles and acting as a permanent **Heat Level 2** (or **Heat Level 3** when surrounded by lava/netherrack) heat source beneath Cisterns, Cauldrons, and **Steam Boilers**—rewarding players who engineer subterranean bases supported by `Expedition Air Pump`s!

### 49. Volcanic & Glacial Exclusive Flora (`Magma Blossom` & `Rime Bell`)
- **Design:** Add 2 new `JourneyFlower` entries exclusive to Pillar G's **Volcanic Caldera** (`Magma Blossom`) and **Glacial Frostpeak** (`Rime Bell`) with regular growth stages, planters, and EMI habitat hints.
  - `Magma Blossom` brews into **Firewalker's Draft** (`#32`) and heat-resistant chemistry.
  - `Rime Bell` brews into **Frost-Shield / Heat-Relief Tonic** (cools scorching temperature cleanly in Cruel Desert / Volcanic Caldera!).

### 50. Full Skill Tree Expansion Pack
- **Design:** Add clean, properly parented, spiral-validated Skill Nodes (`NMSkillNodes.java` + `tools/skill_progression_order.txt`, verified with `tools/skill_layout.py`, `tools/test_skill_reward_reload.py`, and `tools/test_skill_recipe_browser.py`!):
  - **Machinery / Industry:** `BRING_REINFORCED_GEARBOX_4`, `BRING_STEAM_TURBINE_1`, `BRING_PLATINUM_MILLSTONE_1`, `BRING_TIER2_EXTRACTOR_2`.
  - **Materials:** `BRING_COBALT_INGOT_8`, `BRING_COBALT_PLATE_8`, `BRING_GRAPHITE_BLOCK_4`, `BRING_CINDERITE_INGOT_8`, `BRING_FROSTITE_INGOT_8`, `BRING_THERMALLOY_INGOT_8`.
  - **Survival Personal Rewards (Skill Nodes, NOT slot-wasting potions!):** `Hydration Discipline I & II` (`-15%` / `-30%` thirst drain), `Thermal Resilience I & II` (`-20%` / `-40%` temperature extreme drift).
  - **Strict rules:** Every autonomous machine recipe gate must use `requireWorldSkills`, no cyclic dependencies, no accidental Wither prerequisites on pre-Wither chains, and `SkillRewardReload` must rebuild all new personal stats cleanly from defaults.
