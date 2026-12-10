# Journey Mode botany, thirst, and chemistry skill plan

These 21 registered fields cover the first release. Husbandry gets the flower and vessel hand-ins. Ritual gets the chemistry milestone. All listed parents are required. Keep the same stable ID if a node's reward or display wording later changes. The first-day nodes, including the two parent flower discoveries, need to be near the start of Husbandry.

## Proposed nodes

| Field | Stable ID | Page and phase | Exact hand-in | Exact reward | Scope | All direct required parents |
| --- | --- | --- | --- | --- | --- | --- |
| `BRING_WATERLEAF_8` | `waterleaf_8` | Husbandry 0 | 8 Waterleaf | Unlocks Waterleaf Tea. | World | None |
| `BRING_WATERLEAF_16` | `waterleaf_16` | Husbandry 0 | 16 Waterleaf | 1% slower food spoilage. | Personal | `BRING_WATERLEAF_8` |
| `BRING_WHITEBELL_8` | `whitebell_8` | Husbandry 0 | 8 Whitebell | +1% XP gain. | Personal | None |
| `BRING_WHITEBELL_16` | `whitebell_16` | Husbandry 0 | 16 Whitebell | +1% XP gain. | Personal | `BRING_WHITEBELL_8` |
| `BRING_BOG_FLOWER_8` | `bog_flower_8` | Husbandry 0 | 8 Bog Flower | 1% slower food spoilage. | Personal | None |
| `BRING_BOG_FLOWER_16` | `bog_flower_16` | Husbandry 0 | 16 Bog Flower | 1% slower food spoilage. | Personal | `BRING_BOG_FLOWER_8` |
| `BRING_PINKBELL_4` | `pinkbell_4` | Husbandry 1 | 4 Pinkbell | Unlocks Long Speed Potion with the chemistry requirement. | World | `BRING_WHITEBELL_8`, `BRING_BOG_FLOWER_8` |
| `BRING_PINKBELL_8` | `pinkbell_8` | Husbandry 1 | 8 Pinkbell | +1% brewing speed. | Personal | `BRING_PINKBELL_4` |
| `BRING_ASHROOT_8` | `ashroot_8` | Husbandry 6 | 8 Ashroot | 1% slower food spoilage. | Personal | None |
| `BRING_ASHROOT_16` | `ashroot_16` | Husbandry 6 | 16 Ashroot | 1% slower food spoilage. | Personal | `BRING_ASHROOT_8` |
| `BRING_EMBER_FLOWER_8` | `ember_flower_8` | Husbandry 7 | 8 Ember Flower | Unlocks Strength Potion in Compound Brewing. | World | `BRING_ASHROOT_8`, `BRING_BREW_POWDER_8` |
| `BRING_EMBER_FLOWER_16` | `ember_flower_16` | Husbandry 7 | 16 Ember Flower | +1% brewing speed. | Personal | `BRING_EMBER_FLOWER_8` |
| `BRING_ASH_FERN_8` | `ash_fern_8` | Husbandry 8 | 8 Ash Fern | Unlocks Glowstone Dust in Compound Brewing. | World | `BRING_EMBER_FLOWER_8` |
| `BRING_ASH_FERN_16` | `ash_fern_16` | Husbandry 8 | 16 Ash Fern | +1% brewing speed. | Personal | `BRING_ASH_FERN_8` |
| `BRING_CLAY_CUP_2` | `clay_cup_2` | Husbandry 2 | 2 empty Clay Cups | Unlocks the Stone Rain Barrel. | World | `BRING_LOOSE_BRICK_OVEN_1` |
| `BRING_IRON_BOTTLE_1` | `iron_bottle_1` | Husbandry 3 | 1 empty Iron Bottle | Unlocks the Diamond Bottle. | World | `BRING_IRON_INGOT_8` |
| `BRING_DIAMOND_BOTTLE_1` | `diamond_bottle_1` | Husbandry 5 | 1 empty Diamond Bottle | Unlocks the Coresteel Bottle. | World | `BRING_IRON_BOTTLE_1` |
| `BRING_CORESTEEL_BOTTLE_1` | `coresteel_bottle_1` | Husbandry 7 | 1 empty Coresteel Bottle | Unlocks the Steel Bottle. | World | `BRING_DIAMOND_BOTTLE_1` |
| `BRING_STEEL_BOTTLE_1` | `steel_bottle_1` | Husbandry 8 | 1 empty Steel Bottle | Unlocks the Phase Steel Bottle. | World | `BRING_CORESTEEL_BOTTLE_1` |
| `BRING_PHASE_STEEL_BOTTLE_1` | `phase_steel_bottle_1` | Husbandry 11 | 1 empty Phase Steel Bottle | Completes the bottle hand-in line. | Personal | `BRING_STEEL_BOTTLE_1` |
| `BRING_BREW_POWDER_8` | `brew_powder_8` | Ritual 6 | 8 Brew Powder | Unlocks Potion Base and Speed Potion. | World | `BRING_IRON_INGOT_8` |

These are flower hand-ins, using the normal mature plant drop. A scythe collects the seeds, which are a separate item. The cup and bottle hand-ins consume spare empty vessels. They confer optional upgrades, and a player can keep using or replacing an ordinary cup or Iron Bottle without completing them. Keep the first clean drink and the Wooden Rain Barrel available from the start. Later bottle tiers follow their existing material tech tiers. The Diamond Bottle uses ordinary Diamond Ingot and the Iron Bottle hand-in. Each bottle hand-in gates only the next bottle. Phase Steel finishes the line.

## Acquisition and recipe dependencies

| Item or recipe | Inputs or acquisition | Required skill fields on that recipe |
| --- | --- | --- |
| Waterleaf, Whitebell, Bog Flower | Wild patches in existing Overworld biomes. Spread on tilled dirt without a scythe, Soil Sample, or fertilizer | None |
| Pinkbell | Cross Whitebell and Bog Flower on tilled dirt. Baseline chance works at ordinary soil moisture | None |
| Ashroot, Ember Flower, Ash Fern | Wild in the inner Nether, Tier 2, and Tier 3 respectively. Existing planter for Overworld propagation | None |
| Wooden Cup and drinking water | Work stump, eligible water source, campfire | None |
| Clay Cup | Shape and fire a raw cup in an oven | No new gate on the cup or firing recipe |
| Iron Bottle | Empty vessel produced with ordinary iron | `BRING_IRON_INGOT_8` |
| Diamond Bottle | Empty Iron Bottle and one ordinary Diamond Ingot, which has a pre-Nether Cistern recipe | `BRING_IRON_BOTTLE_1` |
| Coresteel Bottle | Empty Diamond Bottle and one Coresteel Ingot | `BRING_DIAMOND_BOTTLE_1` |
| Steel Bottle | Empty Coresteel Bottle and one Soulforged Steel Ingot | `BRING_CORESTEEL_BOTTLE_1` |
| Phase Steel Bottle | Empty Steel Bottle and one Phase Steel Ingot | `BRING_STEEL_BOTTLE_1` |
| Waterleaf Tea | 1 Waterleaf and 1 Wooden Cup of Clean Water. One serving restores 30 thirst points and returns the cup when drunk | `BRING_WATERLEAF_8` |
| Stone Rain Barrel | Masonry at the workbench | `BRING_CLAY_CUP_2` |
| Iron Rain Barrel | Iron at the workbench | `BRING_IRON_INGOT_8` |
| Brew Powder | Ordinary Cistern recipe using Quartz Dust and Bone Meal with water. Quartz Dust comes from Nether resources. Two runs at four powder each satisfy the hand-in | None on the powder recipe. The existing Cistern recipe requires `BRING_IRON_INGOT_8` |
| Potion Base | Cistern Chemistry, using water, Whitebells, and Brew Powder | `BRING_BREW_POWDER_8` |
| Speed Potion | Compound Brewing, using Potion Base, Waterleaf, and glass bottles | `BRING_BREW_POWDER_8` |
| Long Speed Potion | Compound Brewing, using Potion Base, Waterleaf, Pinkbell, and glass bottles | `BRING_BREW_POWDER_8`, `BRING_PINKBELL_4` |
| Strength Potion | Compound Brewing, using Potion Base, Ember Flower, and glass bottles | `BRING_BREW_POWDER_8`, `BRING_EMBER_FLOWER_8` |
| Glowstone Dust | Compound Brewing, using Potion Base, Ash Fern, and Quartz Dust | `BRING_BREW_POWDER_8`, `BRING_ASH_FERN_8` |

Quartz Dust already has a natural Nether route and an ordinary Millstone recipe. No brewing product is an input to Brew Powder. The powder hand-in gates the compounds, while the powder producer remains available for the hand-in. Potion Base is not an inventory item and has no hand-in node. Crossbreeding can produce Pinkbell before its node, so the plant is available to complete its own milestone. Any further flowers or Great Journey nodes need their own acquisition path and reward. This roster does not assign speculative gates to those items.

## Layout and validation

- Use the existing `bring` helper, proper item and empty-vessel matching, stable IDs above, and distinct texture names. An infused bottle is not an ordinary empty vessel. World recipe unlocks use the world recipes and `SkillRecipeSource` paths in `AGENTS.md`. The added stats use the existing XP gain, spoilage rate, and brewing speed actions.
- Insert the nodes into the specified phases of `tools/skill_progression_order.txt`. Preserve the clockwise spirals on Husbandry and Ritual. Use the existing spiral generator and check parent order, cross-page ancestry, unique fields and IDs, overlaps, and recipe locks. The applied positions and required parents are in [the scoped layout report](tools/journey_botany_layout_report.md).
- Keep existing potion and brewing milestones intact. A finished compound potion should count once under the existing brew-tracking rules. A custom resource output should never count as a potion. Verify the actual unlocks and recipe paths from the exported EMI snapshot after implementation.

The registered nodes were checked against the Java node graph and manifest. Field and stable ID uniqueness, parent phases, Husbandry and Ritual spirals, and all-page overlaps passed for the addition. The full existing layout validator currently reports seven phase-order mismatches in existing nodes. Preserve those nodes while implementing the proposal unless fixing their progression is separately requested.
