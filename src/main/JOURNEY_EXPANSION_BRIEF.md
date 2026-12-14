# Journey Mode Expansion Brief — Worker Agent Specification (24 Features)

> **Purpose:** This document is the authoritative design and engineering brief for worker agents building the next Journey Mode expansion on a **separate git branch** off `ifhy` (e.g., `codex/journey-expansion-v2`). Every feature will be audited and playtested against `JOURNEY_DESIGN_GUIDE.md` before merging.
>
> **Required pre-reading (do not skip):**
> 1. `AGENTS.md` (repo conventions, Pixel Workbench texture rules, EMI verification, skill node rules)
> 2. `JOURNEY_DESIGN_GUIDE.md` (designer profile, approved/rejected patterns, case studies)
> 3. `JOURNEY_PROGRESSION_REFERENCE.md` (live systems, block IDs, recipes, gates — **keep this updated as you build!**)

---

## 0. Mandatory Worker Rules & Anti-Pattern Bans

The previous expansion attempt (`afterlight`) failed review on half its features because agents ignored UX simplicity and Journey Mode's design voice. **Any feature violating these red lines will be rejected outright:**

1. **NO "Hotbar-Adjacent Slot-Wrap" Rituals.** Never force players to place item A in the unlocked hotbar slot to the right of item B and sneak-click air/blocks. Use normal right-click, sneak-right-click on a block, standard crafting, or a real inventory GUI (`displayGUIChest` / container).
2. **NO Timid "Museum-Piece" Toys.** Do not build disconnected micro-systems that brag about affecting no combat, loot, or progression. Every feature must solve a real player problem, upgrade real infrastructure, or weave into existing progression.
3. **NO Chore-for-Trinket Payoffs or Twitch Timing Minigames.** No Simon-Says plate runs, no 2-minute midnight waiting rituals, no 4-tick sword parry minigames, no 4-step chains to repair obsolete iron tools. Keep workhorse stations dead simple.
4. **NO F3 Coordinate Assumptions or GPS Gadgets.** Better Than Wolves deliberately disables F3 coordinates. Never print `(x, y, z)` coordinates to players or build coordinate-bookmark books/atlases. Navigation tools must use landmarks, plumes, or compass direction—never raw numbers.
5. **NO Custom NBT/MCEdit Structures or Item Elevators.** Do not build custom schematic structures (MCEdit overhead) and do not build pneumatic/vertical item elevators (minecart chests + chute hoppers already own transport).
6. **NO Hallucinated Materials.** Verify every referenced item, block, alloy, and skill node in `NMItems.java`, `NMBlocks.java`, `JourneyAlloys.java`, `NMSkillNodes.java`, and `tools\recipe.cmd` before writing code. There is no copper ore in this mod.
7. **NO New Overworld Worldgen Outside Pillar G.** Pillars A–F (`#1–#22`) must work cleanly on **existing saves without chunk resets**. Keep Pillar G (`#23–#24`, Temperature + paired biomes) strictly at the end of the branch in its own final commits so Pillars A–F can be merged independently.
8. **Respect Live IDs, Tabs, Loose Tags, Textures, and EMI.**
   - Check every new block ID against `NMBlocks.java`, `JourneyFlower.java`, `JourneyBiome.java`, `JourneyAlloys.java`, and `(blockID - 256)` against `NMItems.java`. Free block IDs start at `2546+` (verify before claiming).
   - Register every new block's `ItemBlock` and creative tab.
   - Use BTW loose-block tags (e.g., `BTWTags.looseCobblestones`) in recipes instead of mortared/solid blocks where BTW provides a tag.
   - Generate all textures at native 16×16 resolution via **Pixel Workbench** (`tools/texturegen/pixel_workbench.py`), matching existing Journey Mode / BTW palettes and visually inspecting every sheet. Name every texture after its unlocalized name.
   - Keep **one feature (or tightly paired sub-feature) per git commit** on the new branch so any individual feature can be cleanly kept, tweaked, or dropped during review.
   - Validate with `gradlew.bat compileJava`, `tools\export_recipes.cmd`, and `tools\recipe.cmd "<item>" --json --compact`. Update `JOURNEY_PROGRESSION_REFERENCE.md` for every added system/recipe/gate.
   - Produce a concise final manifest (`docs/journey-expansion-manifest.md`) listing each commit hash, exact block/item IDs, recipes, gates, and what needs hands-on playtesting.

---

## Pillar A — Mechanical Power Puzzle & Infrastructure Upgrades

*Goal: Reward players for mastering BTW's mechanical stress puzzle (`MechanicalStressManager`) and pollution ladder by letting new metals unlock multi-axis workhorse tiers and upgraded BTW primitives.*

### 1. Reinforced Gearbox
- **Problem:** Single standard gearboxes cap at `128` stress and break at `GEARBOX_FAILURE` pollution, forcing sprawling parallel lines in late factories.
- **Design:** A metal-reinforced tier of `GearBoxBlock` with **`256` max single-gearbox stress** (2× standard) and **immune to `GEARBOX_FAILURE` pollution breaking** (or double tolerance). Keeps exact same world placement, wrench rotation, and redstone/axle behavior—zero GUI.
- **Recipe & Gate:** Crafted from `BTWBlocks.gearBox`, `NMItems.nickelPlate` (×4), `NMItems.cobaltIngot` (or `NMItems.coresteelPlate` if built before Pillar C; weave Cobalt in once #11 lands), and `NMItems.crystalPrecisionGear`. Gated by `BRING_GEARBOX_8` and `BRING_CORESTEEL_PLATE_8` (or Cobalt milestone).
- **Mechanical Stress:** Base cost `10` (slightly heavier than standard `8` for double carrying capacity).

### 2. Overload Breaker Clutch
- **Problem:** Once players understand mechanical stress, accidentally connecting one extra machine to a dense late factory still snaps gearboxes and requires manual rebuilding.
- **Design:** Repurposes BTW's `RedstoneClutch` into a **non-destructive safety breaker**. When downstream stress on a line fed through this clutch exceeds capacity or gearbox limits, `MechanicalStressManager` **trips the Overload Breaker Clutch** (cuts output power, plays a sharp mechanical clunk, switches texture to tripped state) instead of shattering downstream gearboxes. Rearm by right-clicking empty-handed or toggling redstone.
- **Recipe & Gate:** Upgraded from `BTWBlocks.redstoneClutch` + `NMItems.signalAlloyPlate` + `NMItems.nickelMachinePart` + `NMItems.cobaltIngot` (or `NMItems.insulatedSeal`). Gated by `BRING_REDSTONE_CLUTCH_1` and `BRING_SIGNAL_ALLOY_PLATE_8`.

### 3. Storm-Guard Clutch
- **Problem:** Storms overpower Wind Mills and snap gearboxes; a standalone Weather Relay had no other use.
- **Design:** An upgraded `RedstoneClutch` that **automatically disengages mechanical throughput during Overworld storms/thunder** (while still respecting normal redstone control) and re-engages cleanly when the storm clears. Visually shows a small crystal/lens indicator on its casing.
- **Recipe & Gate:** `BTWBlocks.redstoneClutch` + `NMItems.crystalLens` + `NMItems.signalAlloyPlate` + `BTWItems.redstoneLatch`. Gated by `BRING_REDSTONE_CLUTCH_1` and `BRING_SIGNAL_ALLOY_PLATE_8`.

### 4. Multi-Axis Millstone Tiers (Tungsten Millstone & Platinum Millstone)
- **Problem:** Only standard Stone Millstone (`32` stress, `8×` base slowness, `2.0/s` pollution) and Obsidian Millstone (`32` stress, `4×` base, `30%` pollution) exist.
- **Design:** Two new full millstone blocks trading **speed × mechanical stress × pollution**:
  - **Tungsten Millstone:** `~1.5×` faster than Obsidian (`~3×` faster than Stone), `60%` pollution of Stone (`1.2/s`, `7.2/s` on netherrack), **`48` mechanical stress**. Crafted with Tungsten Plates + Obsidian Millstone/Stone Masonry + Nickel Machine Part. Post-Nether Tungsten gate (`BRING_TUNGSTEN_PLATE_8`).
  - **Platinum Millstone:** `~2.25×` faster than Obsidian, ultra-clean (`15%` pollution of Stone), **heavy `72` mechanical stress** (directly pushing players to build Reinforced Gearboxes and stronger power networks!). Crafted with Platinum Ingots/Blocks + Tungsten/Obsidian core + Precision Crystal Gears. Post-Platinum gate (`BRING_PLATINUM_INGOT_8`).
- **Compatibility:** Must work with `BatchGovernor`, `MachineSpeedBonuses`, `SkillLockedBulkCrafting`, and `ChunkPollutionManager.getSourceDescription` (for the Mechanical Wrench).

### 5. Platinum Precision Saw
- **Problem:** Only standard Saw (`44` stress, dirty `6`/block) and Blood Saw (`64` stress, `0`/block, post-Blood) exist.
- **Design:** A high-speed industrial saw tier built from Platinum: **`~1.6×` faster cut cycle** than standard Saw, low pollution (`2` per block, `15` per creature killed), **`64` mechanical stress**, and full compatibility with `BatchGovernor` and `MachineSpeedBonuses`.
- **Recipe & Gate:** `BTWBlocks.saw` + `NMItems.platinumIngot` (×3) + `NMItems.nickelMachinePart` + `NMItems.crystalPrecisionGear`. Gated by `BRING_PLATINUM_INGOT_4`.

---

## Pillar B — Workhorse Station Tiers (Cisterns, Cauldrons, Anvils, Drying, Flywheel)

*Goal: Give players satisfying block-level tier upgrades on the stations they use thousands of times, keeping interactions dead simple and EMI-legible.*

### 6. Alloy-Tiered Cisterns (Reinforced Iron Cistern & Platinum Cistern)
- **Problem:** Only one basic Cistern exists across the entire game. Tiny additive attachments (like the cut Cistern Jacket) aren't worth crafting when you can just place a second Cistern; full tiered Cistern blocks feel much better.
- **Design:** Two full `CisternBlock` subclasses sharing the exact same no-GUI world interaction and compatible with `CisternInterface`, `CisternStirrer`, and `CisternDrain`:
  - **Reinforced Iron Cistern:** **25% faster processing** across all Cistern recipes (basic and chemistry) and sturdier heat tolerance. Crafted from `NMBlocks.cistern` + `NMItems.reinforcedIronPlate` + `NMItems.porousCeramic`. Gated by `BRING_REINFORCED_IRON_PLATE_32`.
  - **Platinum Cistern:** **45% faster processing**, **cuts `CisternDrain` pollution in half**, and reduces rare-ore random failure rolls (such as `failedDiamondRefinement` / Cobalt failure) by a flat `-3%` (e.g., 12% → 9%, 8% → 5%). Crafted from `Reinforced Iron Cistern` + `NMItems.platinumIngot` + `NMItems.platinumMesh` + `NMItems.insulatedSeal`. Gated by `BRING_PLATINUM_INGOT_8` and `BRING_BREW_POWDER_8`.
- **EMI Rule:** Do **not** alter required stir counts across tiers unless EMI cleanly displays per-tier counts; scaling processing speed and pollution/failure keeps every EMI recipe 100% accurate!

### 7. Alloy-Tiered Cauldrons (Coresteel Cauldron & Soulforged Cauldron)
- **Problem:** Cauldron cooking was intentionally slowed down in Journey Mode; parallel cooking fixed baseline usability, leaving clean room for mid/late speed tiers.
- **Design:** Two upgraded Cauldron blocks that inherit full **Parallel Cauldron Cooking** (`CauldronBatchCooking`), dung tainting, stoked fire, and bulk water purification:
  - **Coresteel Cauldron:** **1.4× faster** cook cycle than standard Cauldron. Crafted from `BTWBlocks.cauldron` + `NMItems.coresteelPlate`. Gated by `BRING_CORESTEEL_PLATE_8`.
  - **Soulforged Cauldron:** **2.0× faster** cook cycle, slightly larger output headroom or cleaner stoked efficiency. Crafted from `Coresteel Cauldron` + `BTWItems.soulforgedSteelIngot` + `NMItems.nickelHeatComponent`. Gated by `BRING_SOULFORGED_STEEL_INGOT_8`.

### 8. Coresteel Anvil & Platinum Anvil
- **Problem:** Anvils currently end at Diamond / Netherrack / Lithium tiers, leaving post-Nether Coresteel and late Platinum metallurgy without matching material-affinity anvils.
- **Design:** Extend `BlockHammerAnvil` / `TileEntityHammerAnvil` (supporting all existing `AutoAnvilUpgrade` tiers!) with two high-durability tiers:
  - **Coresteel Anvil:** High durability, **material-affinity bonus** (fewer hits required when hammering Coresteel, Tungsten, and Reinforced Iron items). Fireproof (`NMNetherItemBlock`).
  - **Platinum Anvil:** Ultra-high durability, **material-affinity bonus** (fewer hits required on Platinum, Diamond-bearing, and Soulforged/late alloy items).

### 9. Solar Drying Cabinet — Quartz Lamp Upgrade (Night Operation)
- **Problem:** The axle-driven `Solar Drying Cabinet` (`NMBlocks.solarCabinet`) currently pauses at night and in rain.
- **Design:** Craft a **Quartz Drying Lamp** item (Glowstone Dust + `NMItems.quartzglassPlate` + `NMItems.signalAlloyPlate` + `NMItems.insulatedSeal`, gated by `BRING_BREW_POWDER_8`). Right-clicking a `Solar Drying Cabinet` with the lamp **permanently upgrades that cabinet in-place** (persisted in NBT + metadata visual glow, refunded if broken in survival). Once upgraded, the cabinet dries **24/7 regardless of night, rain, or skylight** (still requiring mechanical axle power, with stress cost rising from `16` to `24` when upgraded!).

### 10. High-Torque Flywheel
- **Problem:** Power networks have fixed source caps (`128` Wind Mill, `256` Water Wheel / Vertical Wind Mill), which get tight when players install high-stress Platinum Millstones (`72`) and Air Pumps (`48`).
- **Design:** A heavy mechanical block (`MechanicalBlock`, axle passthrough/input, no GUI) that adds **`+64` stress capacity** to its connected `PowerGroup` in `MechanicalStressManager`—strictly capped at **one Flywheel bonus per connected power group** (so players cannot spam 10 flywheels on one water wheel to cheat infinite power!). Takes a brief spin-up moment when powered.
- **Recipe & Gate:** `NMItems.tungstenPlate` (×4) + `BTWBlocks.gearBox` + `NMItems.nickelMachinePart` (×2) + `NMItems.crystalPrecisionGear`. Gated by `BRING_TUNGSTEN_PLATE_8` and `BRING_GEARBOX_8`.

---

## Pillar C — Chemistry-Only Cobalt, Graphite Expansion & Late Flavor Sinks

*Goal: Prototype a chemistry-exclusive metal done the Journey Mode way (deep chain, full material bundle, woven into real progression), give Graphite real uses outside chemistry, and add safe late chemistry sinks.*

### 11. Chemistry-Only Cobalt Synthesis Chain (Zero Mining / Zero Mob Drops)
- **Hook:** **"An entire metal you can never mine—you have to refine it out of industrial chemistry."**
- **Design:** Multi-step Cistern + Compound Brewing chain (no Cobalt ore, no Overworld worldgen, no mob drops!):
  1. `Washed Nickel Concentrate` (×4) + `Hydrochloric Acid` (×2) + `Ash` (×4) + `Brew Powder` in **Brine** (heat 2, 24 stirs, 3600 ticks) → `2× Impure Cobalt Slurry` + **10% `Failed Cobalt Precipitation`** (rare-chain RNG failure in moderation!) + 20% `refinementWaste`.
  2. Salvage route: `Failed Cobalt Precipitation` + `Lithium Stabilizer` + `Quartz Dust` + `Brew Powder` in **Water** (heat 2, 16 stirs, 2400 ticks) → `1× Impure Cobalt Slurry`.
  3. `CompoundBrewingRecipe` in **`ETCHING_BATH`**: `Impure Cobalt Slurry` + `Sealing Resin` → `Cobalt Precipitate`.
  4. Stoked Crucible (or Tungsten Forge / Hellforge): `Cobalt Precipitate` + `Coal Dust` + `Flux` → **`Cobalt Ingot`**. Hammer Anvil → **`Cobalt Plate`**.
- **Cross-System Weave:** Use Cobalt Ingots/Plates in **Reinforced Gearboxes (#1)**, **Overload Breaker Clutches (#2)**, and at least one late industrial machine or alloy recipe so Cobalt is genuinely woven into progression.

### 12. Full Cobalt Material Bundle (Default Material Rule)
- **Design:** Register `COBALT` in `JourneyAlloys` following `AGENTS.md`:
  - `Cobalt Ingot`, `Cobalt Plate`, reversible 9:1 **`Block of Cobalt`**.
  - Full toolset: Pickaxe, Axe, Shovel, Hoe, Sword, Scythe (Diamond-class tier, strong durability, fast steady speed).
  - Full **Cobalt Sidegrade Armor Set** with a distinct utility set bonus: **Magnetic Draw + Steadfast** (gently pulls nearby dropped item entities within ~4 blocks toward the wearer and grants strong knockback resistance—awesome workshop/mining/mob-farm utility set!).
  - Associated skill nodes (`BRING_COBALT_INGOT_8`, `BRING_COBALT_PLATE_8`) added properly via `tools/skill_layout.py` rules (verify spiral, parents, and `test_skill_layout.py`!).

### 13. Graphite Equipment & Structural Expansion
- **Problem:** Graphite currently only exists inside `Carbon Suspension` chemistry.
- **Design:** Give Graphite real presence outside chemistry:
  - **Graphite Tools** (Pickaxe, Axe, Shovel, Hoe, Sword, Scythe via `JourneyAlloys` or dedicated items): **ultra-lightweight, fast mining/swing speed, moderate durability, low enchantability**—great fast-clearing work tools.
  - **Graphite Fiber Armor Set** (sidegrade mobility/stealth set): crafted from `Carbon Plate` + `Sealing Resin` + `Graphite`, granting **reduced sprint hunger/thirst drain + reduced mob aggro/detection range** when worn as a full set—fantastic for exploration and Great Journey scouting!
  - **Refractory Graphite Bricks** (decorative + heat-resistant building block crafted from Graphite + Porous Ceramic) usable as a clean industrial ingredient (e.g., in Reinforced/Platinum Cisterns or high-tier forges).

### 14. Late-Game Flavor Chemistry Sinks (Coal-to-Diamond Style)
- **Design:** Two safe, slow, extravagant post-Wither Cistern chemistry routes (`BRING_BREW_POWDER_8` + `KILL_WITHER`) that give massive automated stockpiles memorable, realistic-ish sinks without ever outclassing primary gameplay:
  - **Hydrothermal Emerald Synthesis:** `32` Quartz Blocks (or `64` Quartz Dust) + `16` Ash + `8` Green Dye/Verdant dust + `8` Brew Powder in `ETCHING_BATH` / `Slurry` (heat 3, 96 stirs, 96,000 ticks) → `1` Emerald. (Trading/mining stays vastly faster; cool crystal-growth flavor sink.)
  - **Bone-Ash Phosphorus to Glowstone:** `32` Bone Blocks + `16` Quartz Dust + `4` Brimstone + `4` Brew Powder in `Acidic Wash` (heat 2, 48 stirs, 36,000 ticks) → `8` Glowstone Dust. (Gives late mob-farm bone stockpiles a chemistry use.)

---

## Pillar D — Survival Bite: Lethal Thirst & Active Fishing Payoff

*Goal: Give Thirst real Journey Mode teeth, route passive QoL to Skill Nodes instead of consumables, and tie active fishing into chemistry.*

### 15. Lethal Thirst Completion & Hydration Skill Nodes
- **Problem:** `JourneyThirst` currently only disables sprinting at `0` thirst.
- **Design:**
  - Make `0` thirst **lethal like starvation**: at `0` thirst, block sprinting, apply brief Fatigue/Slowness warnings (`<= 10` thirst), and deal periodic dehydration damage (`DamageSource` with a clear custom death message, e.g., `"%s died of dehydration"`, ticking cleanly at a fair BTW pace so players have time to react and drink).
  - Keep environmental multipliers out for now until baseline lethal thirst is playtested!
  - Add **2 passive Skill Nodes** (`Hydration Discipline I` and `II`, placed cleanly in the Survival/Husbandry spiral) granting **`-15%` and `-30%` thirst drain rate** (persisted in `SkillTreeData`, covered by `resetRewards()` and `SkillRewardReload`).

### 16. Fishing Skimmer Attachment (Junk-Filter Rod Upgrade)
- **Design:** Late-game upgrade item for `ItemUpgradeableFishingRod` (matching the existing `fishingBellUpgrade`, `fishingLureUpgrade`, `rareFishLureUpgrade`, `twinHookUpgrade` pattern!). Crafted from `NMItems.platinumMesh` + `NMItems.insulatedSeal` + `NMItems.nickelBinding` (gated by `BRING_BREW_POWDER_8` + `BRING_PLATINUM_INGOT_4`).
- **Effect:** When installed on a rod, **hides/suppresses non-fish junk targets** (seaweed/debris) in `FishingGame`, retiring routine clutter late-game while leaving habitat, offshore depth, active pursuit, and Giant Squid / rare fish fully intact.

### 17. Deep-Sea Catch Alchemy & Reagent Extraction
- **Problem:** Exotic/toxic catches (`electricEel`, `pufferfish`, `jellyfish`, `stonefish`, `lionfish`, `anglerfish`, `oarfish`, `giantSquidMantle`) currently serve mainly as food/debuffs or one-time Husbandry hand-ins.
- **Design:** Add optional Cistern / Compound Brewing extraction recipes turning exotic catches into useful chemistry reagents (never mandatory—just rewarding active fishers!):
  - `Anglerfish` → bonus `NIGHT_BASE` shortcut (or Glowstone/luminous reagent).
  - `Pufferfish` / `Stonefish` / `Lionfish` / `Jellyfish` → alternate `BITTER_BASE` / Venom Sac reagent for brewing.
  - `Electric Eel` → refined redstone / Signal Conductive Charge alternate catalyst.
  - `Giant Squid Mantle` → high-yield Ink + rich feast food or late potion reagent.

---

## Pillar E — Great Journey Railroad & No-Coords Navigation

*Goal: Supercharge the intended 50,000-block Great Journey railroad + minecart-chest expedition and authentic BTW no-coords navigation—without adding pre-Dragon teleport shortcuts.*

### 18. Minecart Coupler (Linked Supply Trains)
- **Hook:** **"Actually drive a real 4-cart supply train across the 50,000-block Great Journey."**
- **Design:** A reusable **Iron/Nickel Coupling Chain** item (`NMItems`, crafted from Iron Ingots + Nickel Binding + Rope). Right-click Minecart A, then right-click Minecart B within 4 blocks to **couple them** (up to 4 carts per train—e.g., player/furnace cart pulling 3 chest carts!). Coupled carts maintain spring-damped spacing along rails, turn corners smoothly, and uncouple cleanly on sneak-right-click or if derailed/broken. Zero GUI, zero teleporting.

### 19. Armored Supply Minecart & Reinforced Track
- **Design:**
  - **Armored Supply Minecart** (crafted from `NMItems.highSpeedMinecart` + `BTWBlocks.chest` + `NMItems.reinforcedIronPlate`): high-speed chest minecart with extra resistance to stray arrows/creeper blasts/outer-ring mobs so your Great Journey supply train doesn't vaporize from one skeleton shot.
  - **Reinforced Track (Tungsten-Spiked Rail):** Fireproof, blast-resistant high-speed rail crafted with Tungsten/Coresteel + Redstone/Signal Alloy that carries momentum farther between powered sections—making 50,000-block rail building feel rewarding without trivializing it.

### 20. Expedition Waymarker Brazier (No-Coords Navigation)
- **Design:** A tall iron/cobble **Waymarker Brazier** block crafted early-to-mid game (loose cobble + iron ingots + coal/netherrack). When lit, it sends up a **tall visible column of dark smoke/embers** you can spot across plains/hills/oceans.
- **Compass Pairing (Zero Coordinates!):** Right-clicking a lit Waymarker Brazier with a standard **Compass** attunes that compass (via NBT) to point toward that Waymarker instead of world spawn (sneak-right-clicking air resets the compass back to world spawn). **Never displays X/Y/Z numbers anywhere**—100% faithful to BTW's no-coords navigation!

---

## Pillar F — The End Mob Variants

*Goal: Populate The End with recognizable, readable mob variants (one clean exclusive ability each)—no convoluted original gimmicks, no machine sabotage, no unfair void-yanks.*

### 21. Ender Scuttler (6-Legged Wither-Spider End Variant)
- **Design:** A sleek, dark, 6-legged wither-boned spider variant (`EntityEnderScuttler` extending `EntitySpider`) spawning naturally on Outer End islands (`>= 1,000` blocks from End origin).
- **Exclusive Ability:** Fast wall- and ceiling-climbing movement on End Stone/obsidian, applying a short **3-second Wither I** bite on melee hit. Recognizable spider silhouette with custom 6-legged texture/model via Pixel Workbench `render` verification.
- **Drops:** `enderDust`, string/spider-eye-adjacent drop, rare `enderShell` shard—feeds cleanly into End processing.

### 22. Void Shade (Shadow-Zombie End Variant)
- **Design:** A crisp, readable End variant of `EntityShadowZombie` (`EntityVoidShade`) spawning across the End's islands.
- **Exclusive Ability:** When struck by a projectile from range (beyond 5 blocks), it briefly **blinks 4–5 blocks closer along solid ground** (never into void, never teleporting the player, clear Enderman portal sound + particles, 5-second cooldown) so players can't trivially bow-snipe every island from safety. Clean melee fight once close.
- **Drops:** `enderDust`, occasional `eclipseShard` / `enderPearl`—woven into post-Dragon End supply lines.

---

## Pillar G — Flagship Worldgen Stage: Temperature Survival & Paired Extreme Biomes

> **ISOLATION REQUIREMENT:** Put Pillar G (`#23–#24`) strictly in the **final commits** of the branch. Pillars A–F must compile, boot, and play cleanly even if Pillar G is held back for a fresh-world playtest!

### 23. Temperature Survival System (`JourneyTemperature`)
- **Design (exact designer blueprint):**
  - Per-player temperature tracker (`-100` freezing to `+100` scorching, `0` comfortable) with a clean, compact HUD thermometer icon (no debug numbers!).
  - **5-day grace period** (world time `< 120,000` ticks): temperature drift is lenient/non-lethal so players can establish shelter and fire.
  - **Core mechanics:**
    - **Armor Insulation:** Every armor piece carries a warmth/insulation value (leather/wool/fur-lined/heavy armor keeps you warm; wearing no armor at night chills you down, requiring a nearby fire/campfire/torch/light source).
    - **Biomes & Time:** Deserts are hot in broad daylight and moderately cool at night; Snowy Valley / Frozen Wastes are fiercely cold; **a simple solid roof overhead negates regular Overworld biome heat** (encouraging real shelters!), EXCEPT in the Nether and extreme-heat biomes (Volcanic Caldera / Cruel Desert).
    - **Environment:** Caves run colder (easily offset by torches); rain chills you significantly; standing in water cools you rapidly; proximity to lava/fire warms you rapidly.
    - **Lethal extremes:** Sustained extreme cold (hypothermia: slowness + shivering + lethal cold damage) and extreme heat (heatstroke: faster thirst drain + nausea/fatigue + lethal heat damage).
    - **Counterplay:** Existing `Heat Resistant Armor`, `Solar Quartz Armor`, and `Cryolite Armor` grant strong heat/cold immunity respectively, alongside new early-mid Cold-Weather Armor (e.g., Wool/Pelt-lined Iron or Leather insulation).

### 24. Paired Extreme Biomes (Volcanic Caldera & Glacial Frostpeak) + Exclusive Ores & Alloy
- **Design:** Shipped together as Temperature's exploration payoff—both biomes are **prohibitively hot/cold without resistant armor**, rewarding geared explorers with **higher baseline ore abundance** plus **two exclusive biome ores**:
  - **Volcanic Caldera Biome:** Basalt/scoria terrain, charred vents, lava pools, extreme ambient heat (bypasses roofs!), spawns a clean **Cinder Skeleton** (fire-variant skeleton) + exclusive **Cinderite Ore** (three 16×16 strata textures via Pixel Workbench `ore`!).
  - **Glacial Frostpeak Biome:** Packed ice/froststone peaks, extreme ambient cold, spawns a clean **Frost Walker Zombie** (cold-variant zombie) + exclusive **Frostite Ore** (three 16×16 strata textures via Pixel Workbench `ore`!).
  - **Combined Alloy — Thermalloy (`JourneyAlloys`):** Refining Cinderite + Frostite together with **Nether villager progression materials** (e.g., Tungsten / Dense Netherrack Core / Nether Post trade catalyst) produces **Thermalloy Ingots** → full toolset, reversible 9:1 compression block, skill nodes, and **Thermalloy Sidegrade Armor** (complete **Temperature Stabilization** set bonus: comfortable in BOTH scorching and freezing extremes—the ultimate expedition suit for extreme biomes and Great Journey crossings!).

---

## Final Delivery Checklist for Worker Agents

Before handing the branch back for review:
1. **Commit hygiene:** Clean per-feature commits on the separate branch, with Pillar G (`#23–#24`) strictly at the tip.
2. **Texture audit:** Every new block, item, 3-strata ore, and mob variant texture generated with Pixel Workbench (`tools/texturegen/pixel_workbench.py`) and visually inspected via `gallery` / `render`.
3. **Compilation & runtime bake:** `gradlew.bat compileJava` succeeds, `tools\export_recipes.cmd` completes with exit code `0`, zero unintended block/item ID conflicts, and every new recipe verified with `tools\recipe.cmd --json --compact`.
4. **Skill layout checks:** If any skill nodes were added (Cobalt, Thirst Discipline, Thermalloy), validate with `tools/skill_layout.py` (scoped to affected pages if baseline issues exist), `tools/test_skill_reward_reload.py`, and `tools/test_skill_recipe_browser.py`.
5. **Living documentation:** Update `JOURNEY_PROGRESSION_REFERENCE.md` with all added blocks, IDs, recipes, stress/pollution values, and gates, and write `docs/journey-expansion-manifest.md` summarizing every commit and what to playtest.

---

## Continuation: Part 2 (Features #25–#50)

Once Features #1–#22 (Pillars A–F) are complete, continue directly into **[JOURNEY_EXPANSION_BRIEF_PART2.md](JOURNEY_EXPANSION_BRIEF_PART2.md)** (Pillars H–L, Features #25–#47) **before** committing the worldgen tip (Pillar G #23–#24 + Pillar M #48–#50) so all non-worldgen systems remain cleanly separable from chunk-reset worldgen commits.
