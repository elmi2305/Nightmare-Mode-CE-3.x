# Journey Mode expansion ideas

## Scope and progression

Focus on botany, thirst, and brewing through the Dragon. Get the first flower and first clean drink working before designing the chemical recipe list. Nether plants use the existing tiers. Great Journey plants can appear during the trip, with required uses reserved until after both the Dragon and Phase Steel. Bloodwither uses can be designed later.

| Stage | What the player can do |
| --- | --- |
| First campfire | Gather and boil a Wooden Cup of Dirty Water. Plant common flowers on tilled dirt and let two mature plants spread. |
| Clay and iron | Fire a four-drink Clay Cup, build bigger Rain Barrels, and carry eight drinks in an Iron Bottle. |
| Established Overworld | Use existing planters and fertilizers when available. The primitive fertilizers follow Terrain Extractors, after hemp and iron. Collect flowers and grow hybrids ahead of brewing. |
| Nether entry and return | Enter with a full fireproof Diamond Bottle. Once Nether materials are available, automate Brew Powder and brew special potions. |
| Wither through Dragon | Fireproof bottles extend travel range. Steel bottles can permanently carry a weak version of a potion effect. Great Journey plants remain optional for this stretch. |

## Names

Proposed display names use familiar words. This pass renames the earlier ideas only. Existing biome, item, and machine names such as Frozen Wastes, Pale Root, Cistern, and Phase Steel are established terms. The tables are a shortlist and rename record. The first pass needs only a few of these plants and biomes.

| Earlier biome name | Simpler name |
| --- | --- |
| Floodplain Meadows | River Meadow |
| Chalk Downs | Chalk Hills |
| Sphagnum Fen | Bog |
| Cloud Forest | Misty Jungle |
| Alpine Cirque | Snowy Valley |
| Salt Steppe | Dry Flats |
| Nether fumarole gardens, Nether sulfur terraces, End scree gardens, hollow Endstone reefs | Use existing terrain. Place plants by Nether tier and revisit End plants later. |

| Earlier plant name | Simpler name | Proposed wild source or status |
| --- | --- | --- |
| Crisp waterleaf | Waterleaf | River Meadow and some regular riverbanks. Edible. |
| Blue flax | Blue Flax | River Meadow. Optional. |
| Chalkbell | Whitebell | Chalk Hills. Also suitable for some existing dry hills. |
| Wild thyme | Thyme | Chalk Hills. Optional food or brewing herb. |
| Sour berries | Sour Berries | Bog and existing swamp edges. Edible. |
| Bog orchid | Bog Flower | Bog. |
| Canopy vine | Jungle Vine | Misty Jungle. Parked with its trellis idea. |
| Lantern orchid | Glow Flower | Misty Jungle. |
| Snow gentian | Snow Flower | Snowy Valley. A common Overworld flower distinct from the late Frozen Wastes plant. |
| Hardy tubers | Snowroot | Snowy Valley. Optional food. |
| Saltbush | Dry Leaf | Dry Flats. Requires neither salt ore nor salty soil. |
| Bitter melon | Bitter Melon | Dry Flats. Optional food. |
| Ash bulb | Ashroot | Inner Nether. Candidate for a simple edible source of thirst recovery. |
| Cinder moss | Ash Moss | Nether Tier 1 candidate. |
| Embercup | Ember Flower | Nether Tier 2 candidate. |
| Heat-resistant creeping fiber | Fire Vine | Nether Tier 2 candidate. Optional. |
| Sheltered fern | Ash Fern | Tier 3 or Deadzone candidate. The exact spawn rule can use the existing tier boundaries. |
| Bufferbell | Pinkbell | Example Whitebell and Bog Flower hybrid. |
| Glassroot | Ice Root | Dry Leaf and Snow Flower hybrid. Park the temperature use. |
| Hearthleaf | Warm Leaf | Ember Flower and Waterleaf hybrid. Park the temperature use. |
| Void lichen, mirror orchid, Star Orchid | End Moss, Mirror Flower, Star Flower | Post-Dragon ideas for existing End terrain. |
| Deadzone fungi, solar samphire, wind-moss, coldwater kelp, frost heather | Dark Mushroom, Sun Grass, Cliff Moss, Deep Kelp, Frost Flower | Existing Great Journey regions in order. Reserve required recipes for post-Phase Steel. |

Use **Wooden Cup**, **Clay Cup**, and **Iron / Diamond / Coresteel / Steel / Phase Steel Bottle** for drinking vessels. Earlier crock, canteen, flask, and diamond-lined vessel ideas fit these names. Use **Dirty Water**, **Clean Water**, and **Wooden / Stone / Iron Rain Barrel**. “Brackish bed” meant salty soil. Drop that requirement. Use the existing five chunk attributes. “Draw” meant filling a vessel in one right-click. Glass stays the existing brewing container. The Iron Bottle is the first dedicated multi-drink vessel.

The proposed reagent is **Brew Powder** and the first compound can be **Potion Base**. The old warming cordial, freeze buffer, survey tincture, arena ward, and sealed light charge are parked examples. If revisited, use plain names such as Warming Potion, Cold Resistance Potion, Plant Finder Potion, Wither Ward, and Glow Charge. The earlier condenser, greenhouse, nursery equipment, conservatory, and Field Station names do not create current features.

## Botany

- **Harvest.** Breaking a mature plant normally drops the flower for recipes. Breaking it with a scythe is the seed harvest. A wild plant has the mature look. A planted block has exactly three visuals: seed, growing, and mature. Generate some wild patches with a pair already in range so a player can till nearby and start growing before a scythe or fertilizer. For an early home garden, consider letting a player plant one whole flower as a starter. It would consume the flower and begin at the seed stage. The scythe remains the dedicated way to collect seeds.
- **Spread.** Two mature flowers within five blocks can occasionally start a seed on an empty tilled dirt block nearby. Two of the same kind spread their own kind. A supported pair can roll a named hybrid. Treat five blocks as horizontal distance for the first pass and keep candidate plots close to the parents' height. Sample a small number of target plots per random tick. A local density cap can follow playtesting if beds spread too aggressively.
- **Growth.** Common flowers have a baseline growth chance in ordinary, unpolluted chunks. Each species can like or dislike one or two of the existing five attributes. For example, Waterleaf likes moisture and dislikes acidity. Bog Flower can like acidity. A preference changes that plant's growth or spread rate. A special hybrid can use a threshold later if its intended progression benefits from one. Fertilizers help by improving the chunk values a plant already checks. Keep fertilizer identity and per-parent treatment out of the prototype.
- **Example cross.** Whitebell and Bog Flower occasionally produce Pinkbell on nearby tilled dirt. High moisture improves the odds. The cross works at ordinary moisture so the first hybrid does not depend on Terrain Extractors, fertilizer, or the Soil Sample. Two mature Pinkbells can then spread Pinkbell.
- **Planters and pollution.** Use the existing planter block with one plant each. The flower reads its own chunk attributes and pollution. A planter allows a Nether flower to grow in the Overworld, or an Overworld flower to grow in the Nether. Start with tilled dirt as the only automatic spread target. A Nether plant growing outside the Nether in a planter can be harvested and reseeded into another planter. This preserves the planter's dimension exception without implicitly granting that exception to adjacent farmland.
- **Discovery.** An EMI information entry registered through `BTWPluginMixin` gives the wild source, liked and disliked attributes, scythe drop, any planter exception, and known parent pairs. Soil Samples keep their existing job of displaying chunk attributes after players unlock them. Early flowers should work without any measurement. Seed storage can wait. Ordinary bed placement and the existing scythe already cover the interactions that the earlier tool list tried to add.
- **World generation.** Start by scattering a few in existing biomes so the first trial does not depend on generating new biome types. Add the simpler Overworld variants if their terrain is worth exploring. Reserve Nether Tier 2 and Tier 3 for optional, distinct plants. Use the wild find as the unlock and home propagation as the supply loop. A separate enclosure check, seasons, rare bloom forms, and growing-window mechanics can be dropped.

## Thirst

### Vessels and water

| Vessel | Drinks | Fireproof | Proposed material route |
| --- | --- | --- | --- |
| Wooden Cup | 1 | No | Starter work-stump recipe using wood |
| Clay Cup | 4 | No | Shape a raw cup from clay and fire it in the oven |
| Iron Bottle | 8 | No | Ironworking and ordinary iron |
| Diamond Bottle | 24 | Yes | Upgrade an empty Iron Bottle with one ordinary Diamond Ingot at the workbench |
| Coresteel Bottle | 32 | Yes | Coresteel route after Nether entry |
| Steel Bottle | 48 | Yes | Soulforged Steel after the Wither. Can take a potion infusion |
| Phase Steel Bottle | 64 | Yes | Phase Steel after the Dragon. Can take a potion infusion |

- A filled vessel occupies one slot and cannot stack. An empty vessel with a permanent infusion also occupies one slot. An ordinary empty vessel can stack if useful. Filling one from a stack must split one vessel safely, or leave the source and inventory untouched when there is no room.
- Right-click eligible natural source water with an **empty** vessel to fill it to capacity with Dirty Water. Use the same source-eligibility rule as BTW buckets, without removing the source block. Bucket-placed and flowing water fail the check. If there is any water in the vessel, a dirty source changes nothing. This protects a clean bottle during swimming, including when it is only partly full.
- Clean sources fill an empty vessel or top up a vessel of Clean Water to capacity, limited by the source supply. A vessel containing Dirty Water must be boiled or emptied before it can accept Clean Water. Direct campfire or oven cooking converts the water already in a filled vessel and preserves its drink count. Glass remains the container for brewing recipes.
- For the initial balance test, use a 100-point thirst bar. A Clean Water sip restores 25 points and a Dirty Water sip restores 15. Try a passive loss of one point per 15 seconds, with an extra point per five seconds of sprinting. Start water warnings at 25 points and use a small sprint penalty at zero. Dirty Water can apply Poison for 10 seconds. Start at 20% on the main difficulty and 8% on easier settings, then scale that chance using the existing first-five-days multiplier. These numbers are starting values for travel testing.
- The export confirms a pre-Nether Cistern recipe for ordinary Diamond Ingot. Use that ingot for the Diamond Bottle with the pre-Nether Iron Bottle hand-in. Its filled form and water count need to survive the Journey arrival burn. Start with 24 drinks and tune against a full run from the first portal to the first post, including detours. An edible Ashroot can help a player who runs out or loses the bottle. Balance first entry around carrying a full Diamond Bottle.

### Rain Barrels

Wood, stone, and iron barrels collect Clean Water under open sky. They share the same model and in-world look, with material and capacity in the name or tooltip. One water unit is one sip. A Wooden Cup draws one unit and a Clay Cup draws up to four. Bottle withdrawals use the same rule. A bottle with room for four sips leaves 508 units in a full Iron Rain Barrel. A barrel with only two units can add two sips to an empty or clean vessel.

| Barrel | Capacity | Suggested recipe material and gate |
| --- | --- | --- |
| Wooden Rain Barrel | 8 | Early wooden sidings or planks. Starter recipe |
| Stone Rain Barrel | 64 | Loose stone or masonry. `BRING_CLAY_CUP_2` |
| Iron Rain Barrel | 512 | Iron and existing ironworking. `BRING_IRON_INGOT_8` |

### Permanent potion infusions

Apply one finished potion to an empty Steel or Phase Steel Bottle. Consume the potion and return its glass container. The infusion stays on that bottle across refills, including when it is empty. For the first pass, make infusion a one-time choice. Display the effect on the bottle before and after applying it. Each sip still hydrates and applies the infusion.

- Timed effects are level I and last at most 60 seconds or half the source duration, whichever is shorter. A new sip refreshes the bottle's effect. Preserve stronger active effects under normal effect precedence.
- Map Instant Health to Regeneration I for five seconds and Instant Damage to Wither I for four seconds. Repeated sips refresh these timers. That lets the original instant potions keep their immediate impact and avoids turning a large bottle into a stockpile of rapid two-HP heals.
- Preserve applicable effects from mixed potions, including drawbacks. Use the same handling for valid existing custom potions. Decide precise item metadata and display labels from how the current brewing system stores and renders those effects.

## Cistern chemistry

### Reagent and automatic start

Brew Powder is a consumable bulk item and the chemistry switch. A manual insertion, item dropped into the open Cistern, Block Dispenser feeding that opening, or Chute Hopper feeding the Cistern Interface can all provide it. The Interface already exposes the Cistern's input slots. These same slots hold Brew Powder until a matching chemical recipe consumes it. Inserting a stack queues that much reagent for later recipes. Redstone controls the Drain.

| First recipe | Inputs | Prototype process | Output |
| --- | --- | --- | --- |
| Brew Powder, ordinary Cistern | 2 Quartz Dust, 1 Bone Meal, and an ordinary water bath | Heat 1, 4 stirs, 20 seconds | 4 Brew Powder. Bath remains water |
| Potion Base, Cistern Chemistry | Water bath, 2 Whitebells, and 1 Brew Powder | Heat 1, 4 stirs, 30 seconds | 1 full batch of Potion Base. The water bath is consumed |

Use the ordinary Cistern heat and stir behavior. The powder recipe runs in the ordinary system and can be automated once the player has Nether Quartz Dust. It has no Brew Powder prerequisite. One chemical batch starts automatically when the exact recipe's bath, solids, powder, world unlock, and free chemical output space are present. Missing or incorrect ingredients leave the powder waiting, whether it arrived first or last. Show the reason a configured machine is waiting.

Ordinary recipes already in progress finish normally. When idle, the Cistern picks an eligible chemical recipe only if powder is present. Otherwise it uses normal matching. Keep the first chemical solids distinct from ordinary recipe inputs. If a future pair of recipes could consume each other's solids before powder arrives, prefer a different ingredient or explicit powder-first loading for that build. Match deterministic recipe IDs and reserve exactly one batch of inputs. Recheck heat and stir during processing and consume the inputs once at finish. A power change, unload, or reload must not start the same reserved batch twice. A running batch's reserved contents are protected from ordinary drain ejection.

The existing five ordinary fluids stay water, brine, slurry, acidic wash, and lava. Finished chemistry is separate state, represented as one full waiting compound or empty. A new ordinary bath can run after the chemical reaction finishes, even while its compound waits. The Cistern cannot start another chemical batch until that output is cleared.

### Whole batches and disposal

- One Cistern batch is **4 units**. A brewing stand holds **12 units**, or three batches. Each chemical brewing run costs **1 unit maximum** across the entire run, including all bottles or items it processes. The Cistern never stores a fraction of a chemical batch.
- Build vertically with the **Cistern → Cistern Drain → Brewing Stand**. The Cistern already reads nearby heat, so an adjacent campfire can heat the stack with the Drain directly underneath. Under power, the Drain transfers all four units only when the stand has at least four units free and is empty or holds the same compound. Examples within one compound are 8/12 → 12/12, and 9/12 → no transfer. A blocked or mismatched stand leaves the original full batch waiting. No external tanks or pipes are required.
- With no brewing stand below, a powered Drain can discard a waiting chemical batch. Treat that power cycle as a chemical drain so a held signal cannot spill the ordinary bath or eject inputs next tick. If a stand is present and blocked, sneak-right-click the Drain to explicitly discard the waiting compound. A power signal with a stand attached only attempts transfer. Normal drain behavior still applies on ordinary setups with no chemical batch.

## Brewing stand

The new compound recipes extend the existing custom brewing API. Use optional compound ID and amount, primary ingredient, and optional modifier. Existing ordinary recipes continue to be discoverable and executable through their current path. Apply blaze-rod fuel to the new recipes immediately and review existing recipes before deciding if they should all use the same fuel. Start at eight chemical runs per blaze rod. Consume fuel, compound, and ingredients once per successful run. A 4-unit Cistern batch runs four stand batches, and a full stand runs twelve.

| First compound recipe | Primary and modifier | Bottle-slot input | Result | World recipe gates |
| --- | --- | --- | --- | --- |
| Speed Potion | Waterleaf | 1–3 empty glass bottles | Speed I for 3 minutes in each filled bottle | `BRING_BREW_POWDER_8` |
| Long Speed Potion | Waterleaf + Pinkbell | 1–3 empty glass bottles | Speed I for 6 minutes in each filled bottle | `BRING_BREW_POWDER_8`, `BRING_PINKBELL_4` |
| Strength Potion | Ember Flower | 1–3 empty glass bottles | Strength I for 3 minutes in each filled bottle | `BRING_BREW_POWDER_8`, `BRING_EMBER_FLOWER_8` |
| Glowstone Dust | Ash Fern | 1 Quartz Dust | 2 Glowstone Dust | `BRING_BREW_POWDER_8`, `BRING_ASH_FERN_8` |

All four spend one unit of Potion Base per successful run. One run applies one recipe to eligible bottle slots. An exact modifier recipe takes priority when the modifier is present, and an invalid modifier pauses that brew with a clear indicator. Keep modifiers limited to changes in duration or amplifier. The resource recipe uses a quartz input in the same stand API. Track finished outputs separately from input slots for extraction. A Chute Hopper below can remove finished potions or resources and cannot remove unprocessed bottles, feedstock, or fuel. Full output space blocks a new run without spending anything.

Rework the GUI around the visible compound tank, count of units, fuel, primary ingredient, modifier, three bottle or resource positions, progress, and a clear empty control. A manual Empty Tank action or redstone from a horizontal side empties the stand. Use a rising edge so a held signal cannot repeatedly discard incoming batches. A user should be able to power the Drain above without also emptying the stand. Protect an active brew's reserved unit until it finishes. Visually inspect empty, full, brewing, wrong compound, and blocked output states at common GUI scales.

### Dedicated EMI categories

- **Cistern Chemistry** gets its own category. Show the ordinary bath, solid inputs, Brew Powder, heat and stir requirements, batch duration, produced compound, full batch amount, and world skill. Link the Cistern and Drain as workstations. The Brew Powder recipe itself lives in ordinary Cistern EMI.
- **Compound Brewing** gets its own category. Show the compound and dose, blaze fuel, primary and modifier slots, container or input item, output count, exact potion effect, and world skills. Include both potion and resource recipes. Use the same stable EMI compound entry in both categories so usages on Potion Base lead to the stand and recipes lead back to the Cistern. Keep compound references in EMI only as needed for cross-links.
- Use the recipe gate APIs and `SkillRecipeSource` to keep right-click skill navigation and recipe return navigation working. Add short EMI information entries for the plant and vessel rules through the existing info hook.

## Skill nodes for the first release

The reviewable node roster, exact rewards, required parent fields, and recipe dependency map are in [JOURNEY_MODE_BOTANY_SKILL_PLAN.md](JOURNEY_MODE_BOTANY_SKILL_PLAN.md). Put the plant and water nodes in Husbandry and the chemistry milestone in Ritual. Use the existing page structure for this-sized roster. Allocate a separate tab if later plant and chemistry chains justify their own page. First-day drinking and flower growth are independent of the new hand-ins. The Iron Bottle hand-in begins the bottle upgrade chain.

## Art

Draw the 16×16 PNGs programmatically with deliberate pixel silhouettes and palette choices. The first plant set needs seed, growing, and mature sprites per species plus item icons. Rain Barrel tiers share an appearance, with texture paths matching their unlocalized names. Use a clear cup or flask silhouette and fill indicator across vessel tiers. Keep the tank, measurements, and fuel slots distinct on the brewing GUI. Prepare these assets during implementation so their names and variants match actual registered content.

## Parked for later

Temperature, redstone components, showcase graphics, the late botanical capstone, and the pre-Wither village project remain idea areas. There is no greenhouse requirement. Great Journey plants may be placed as scenery or optional finds, with required uses after Phase Steel. The parked redstone shortlist in plain terms is Clock, Level Switch (Comparator Relay), Step Switch (Sequence Switch), Router (Signal Router), Counter (Pulse Counter), Sensor (Process Sensor), and Safety Switch (Interlock). Portal, Wither, first Eye craft, skill activation, and animated inventory treatments are also parked. The brewing GUI is part of the brewing work itself.

## First playable slices

1. **Botany.** Two wild flowers and one hybrid in existing biomes, three growth stages, harvest versus scythe, passive spreading on tilled dirt, planter restrictions, and EMI information. Verify propagation before soil tools or fertilizers.
2. **Thirst.** Wooden and Clay Cups, natural-source collection, cooking, Poison scaling, and all three Rain Barrels. Verify bucket-water rejection, protection of partly full Clean Water, the first-five-days scaling, inventory behavior, and the filled Diamond Bottle on first Nether entry.
3. **Chemistry and brewing.** Automate Brew Powder, produce one Cistern compound, brew two variants and one resource conversion, and register the two new EMI categories. Verify all feed paths, the full-batch-only transfer, manual disposal, the ordinary drain path, finished-only extraction, and the new GUI.
4. **Later through Dragon.** Complete the bottle tier line and test permanent effects. Add Nether and optional Great Journey flower placements without tying pre-Dragon progression to the latter.
