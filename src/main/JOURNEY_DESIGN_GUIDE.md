# How to design features for Journey Mode

Use this guide before pitching changes to the `ifhy` branch. It records the designer's reasoning and gives reviewers concrete tests for proposals. The examples reflect the design interview. Check live implementation against the relevant source and check production routes against [the progression reference](JOURNEY_PROGRESSION_REFERENCE.md) and EMI. A pitch's verdict describes the designer's judgment at the time, including when a decision is deferred.

## The first pass

Start with an existing part of the game and describe what the player currently does. Identify the player problem or opportunity and exactly which behavior you want to change. If the current system serves its purpose, keeping it is a valid design verdict. If the proposal is a major rework, give it a one-sentence hook that someone could repeat after hearing it once. Then walk through two or three actions a player actually takes because of the change.

For each pitch, answer these questions in terms of a specific recipe, item, location, action, or unlock.

1. **What is the hook?** What would make a player laugh, react, investigate, or tell someone else about it? What gives that premise enough gameplay to last beyond the first encounter?
2. **What does the player do?** Describe entry, what players learn or build, what they do on the tenth repeat, and how the loop changes once they are established. Use hundreds or thousands of items when estimating common production such as ores and plates. Replace claims like “adds depth” with a decision and its consequence.
3. **Can players route around it?** Try the strongest loadout actually available at that stage, including repeat trips, stockpiles, bulk transfer, and parallel machines. Run the route up to the first unlock that changes the restriction.
4. **What friction earns its time?** Name the skill, discovery, preparation, or useful build produced by the work. For recurring production, sketch eventual input, processing, and output automation and identify the part players will still manage by hand. For an optional activity, establish that its automated outputs solve a real problem. Check every use of the output, including rules that accept the item without crediting the activity.
5. **What can the player infer?** For a system built around discovery, give the player an observable clue, a plausible experiment and an outcome they can distinguish from luck.
6. **What supports more content?** If the feature needs more items, upgrades, or skill nodes, say which existing behavior each addition changes and why the player would want the reward.
7. **What would you cut or tune first, and is it a footgun?** Identify the likely failure, the smallest lever that targets it, and an observable playtest result that would change your mind. Separate safe, late, reversible experiments (like an extravagant alternate recipe) from changes that alter core early loops or create hard dependencies.

Before shipping a new mechanic, also ask these fast sanity checks:
- **Does doing nothing win?** Don't add minigames, GUIs, or extra buttons to simple crafting stations just to "add depth." Keep stations simple until automation or real choices require more UI.
- **Baseline usability vs. upgrade:** If a base station feels broken or unintuitive without a QoL feature, fix the base station rather than selling the fix back as an upgrade.
- **Anti-sandboxing check:** If a systemic penalty only hurts local terrain or crops, can players just build their factory 50 blocks away via a highway and ignore it forever? If the penalty is meant to be respected, it must be able to bite the offending system itself.
- **Wait for playtest demand on counter-machines:** Don't build a dedicated cleanup or bypass machine for an experimental penalty before playtesting confirms that existing tiers and layout choices aren't already enough.

### High-hit-rate content patterns (when brainstorming new content)
- **Prefer upgraded station blocks over tacked-on station upgrades:** Making a full upgraded block (e.g., Diamond Solar Drying Cabinet, Platinum/Refined Diamond/Blood/Steel/Phase Steel Cisterns, Cauldrons, Saws, and Millstones) beats slapping add-on upgrade items onto an existing block. **Space tiers across progression** so two tiers don't arrive at the exact same stage (avoid clustering Tungsten right on Obsidian, or Reinforced Iron right on Iron), and remember players connect *many* workhorse machines (like Millstones) to a single mechanical network when tuning stress!
- **Combine overlapping utility primitives cleanly:** One well-scoped Safety Clutch (trips on overload AND disengages Windmills—not Water Wheels—during non-desert thunderstorms) beats splitting into two nearly identical clutches.
- **Weave new materials into existing progression:** Never leave a new material in its own isolated silo. By default, solid/metal-like materials should come with a tool set, sidegrade armor set (armor set variety is explicitly encouraged—don't fear "armor bloat"), compression block (9 in crafting grid or 16 in soulforge), skill nodes, *and* hooks into existing recipes or machine tiers (e.g., Platinum in Blood Ingots/Soulforged Steel, Graphite Bricks in upgraded machines, Cobalt in Reinforced Gearboxes/Clutches).
- **Add bulk parity on existing stations:** When a tedious manual action (like purifying dirty water vessels one-by-one) can naturally run in bulk on an existing station (Cauldron or Cistern), prefer that over inventing a one-off block.
- **Repurpose familiar BTW primitives:** Extending an existing block's role (e.g., an upgraded Redstone Clutch acting as a Safety Clutch) beats inventing a fussy new GUI block.
- **Put passive QoL on equipment or Skill Nodes, not throwaway consumables:** If a late-game buff (like slower thirst drain or thermal resilience) isn't worth a permanent hotbar/inventory slot, make it a Skill Node reward or equipment perk rather than a dedicated potion.
- **Reserve complex RNG/byproduct chains for rare materials:** Multi-step refinement with recoverable failure adds great depth in moderation, but only on rare resources—never bulk ores. Keep optional alternate routes focused (e.g., 2–3 rare fish giving generous Brew Powder, not 10 fragmented fish recipes), never bypass core scarce ingredients with infinite ones (no iron-only Signal Charges without redstone), and check whether an automated route already exists before adding a redundant sink.

## Designer profile: what lands vs. what falls flat

Use this profile as a fast compass before pitching ideas. Verify all material/item names against the live codebase before referencing them.

**Ideas that land consistently:**
1. **Outrageous, headline-worthy systemic twists that reshape a core Minecraft loop** — "the Nether deletes your inventory," "mechanical power has a stress puzzle," "you have to cross 50,000 blocks of escalating outer rings without Nether portals." The hook grabs attention; the supporting economy makes it playable.
2. **Interconnected systems with real tradeoffs** — machines that link pollution, mechanical stress, and speed; new materials woven into existing recipes and station tiers; survival meters that actually have teeth (lethal like hunger, not cosmetic).
3. **Rewarding infrastructure upgrades** — unlocking a new metal and immediately getting a faster/cleaner/higher-stress Millstone, Reinforced Gearbox, upgraded Clutch, or higher-tier Cistern. Even modest upgrades validate progression.
4. **Activity-based sidegrade gear** — armor sets players rotate between for distinct set bonuses (Glass for home speed, Prismatic for ore vision, Platinum for deep mining, plus situational damage guards) rather than strictly linear stat replacements.
5. **Reworking neglected vanilla/BTW loops with observable discovery** — active fishing where depth/offshore distance rewards experimentation; parallel cauldron cooking matching first-time player intuition.
6. **Low-blast-radius flavor routes late in progression** — clever, real-world-ish chemistry sinks (coal → diamond) that stay slower than active play and are easy to tune or cut.

**Ideas that fall flat immediately:**
1. **Tacked-on minigames or unnecessary GUIs on workhorse stations** — timing bars on anvils, twitch-parry knots, Simon-Says plate runs, extra screens where right-clicking directly works. Keep simple stations dead simple.
2. **Hotbar-adjacent slot-wrap rituals ("the slot-wrap disease")** — forcing players to place item A in the unlocked hotbar slot to the right of item B and sneak-click air/blocks. Use direct item/block interaction, standard crafting, or a clean inventory instead.
3. **Timid "museum-piece" design & chore-for-trinket payoffs** — isolated toys proud of not touching progression, loot, or combat, or multi-step rituals (2-minute midnight waits, 4-step iron-only half-repairs, tethering animals just to untether them) for rewards weaker than normal play.
4. **Loophole items, GPS/coord/navigation crutches, or premature shortcuts** — BTW deliberately disables F3 coordinates so navigation matters, and beacons, maps, landmarks, and the soulbound world-spawn compass already exist—never add coordinate-tracker gadgets or unnecessary waymarker/compass-binding crutches. Also avoid Nether bypass packs, pre-Dragon Great Journey checkpoints (Phase Steel Portals already handle post-Dragon fast travel), mob-resistant rail reskins (players already mob-proof 50k railroads structurally), or penalties that only hurt crops so players sandbox factories 50 blocks away.
5. **Premature counter-machines, "tax blocks", tiny late-station attachments, or poorly paced tiers** — Pollution Scrubbers before playtesting proves clean tiers aren't enough; environmental thirst multipliers before baseline thirst is tested; passive "tax blocks" (like a `+64` Flywheel slapped onto every single water wheel); add-on station upgrades where a full upgraded station block is cleaner; or two machine tiers unlocked at the exact same progression stage.
6. **Inventory-slot bloat and isolated content silos** — passive QoL potions nobody will carry over an upgraded canteen; new metals/ores with no tools, armor, storage block, or progression weave; RNG failure copy-pasted onto common bulk ores.
7. **Passive automation that hollows out an active side loop without solving a real problem** — fish traps that bypass Husbandry hand-ins just to supply already-farmable food.
8. **High-overhead worldgen/structure pitches without a strong hook** — custom NBT structures/POIs (manual MCEdit schematic work is painful; only extend existing structures or pitch if explicitly requested), underground geothermal POIs, casual Overworld biomes (require new chunks/worlds), or convoluted original mobs instead of clean mob variants.
9. **Generic tech-mod tropes & duplicating existing `ifhy` solutions** — **NO Steam Power** (boring tech-mod cliché; prefer upgraded Windmills or Lava Water Wheels if new mechanical power sources are needed). Never remove the Nether lava factory-relocation incentive with artificial Heat-3 grates or water-feed valves, and never add Nether water condensers (high-capacity Diamond+ water bottles solve Nether thirst). Always check existing `ifhy` tools/blocks before pitching (e.g., regular Bedroll is already infinite-use, dirt-bottling reads chunk attributes, Chute Hoppers are already fast/fireproof, Furnace Minecart trains already exist, End flax/Pale Root already exists, Planters + moisture fertilizer already solve moisture).

**Keep standard QoL simple:** If players need a familiar convenience (like swapping armor/tool kits at home), build the straightforward thing players already know (an Armor Stand with an inventory) instead of inventing a complicated rope-triggered rack.

Use the case studies to challenge a proposal before presenting it. A large systemic rework, an intuitive baseline fix, a tiered workhorse upgrade, and a small late convenience or flavor recipe can all belong in Journey Mode. Their value comes from different points in the player loop.

## Nether arrival and the first Villager Post

**The premise.** “The Nether just deletes your inventory” is intentionally outrageous. It sounds like a video headline, gets a reaction, and can be funny to think about. It also changes a major part of Minecraft in a fundamental way. The approach works because the constraint creates a second opening game with its own economy, including tungsten and Nether villagers. Players learn to live there and build their way back.

**The intended first trip.** The Skill Book is the one item the designer intends players to bring as part of the opening experience. Fireproof supplies generally come into reach through the Nether itself. Verify the actual transfer rules before making item-specific claims. The current code checks eligible stacks and the player's Tier 1 post progress. Completing Tier 1 earns normal transfer back. The pacing and difficulty of the opening still need playtesting. [Nether entry logic](java/com/itlesports/nightmaremode/mixin/ServerConfigurationManagerMixin.java) · [Item survival rules](java/com/itlesports/nightmaremode/util/NetherItemHelper.java)

**Rejected pitch.** A fireproof pack carries nine arbitrary stacks through a portal.

| When the pack becomes available | What a player can do | Result |
| --- | --- | --- |
| Before the first entry | Bring diamond tools, food, building materials and obsidian. Rebuild the return portal immediately. | Removes much of the early Nether loop. |
| After entry but before Tier 1 | Store incoming stacks in Nether chests and keep crossing. Eleven trips can move 99 stacks. | Still removes the intended bootstrap and adds ferrying. A per-trip limit controls inconvenience while total import capacity remains open. |
| After Tier 1 | Carry items that already survive normal transfer. | The pack has lost the purpose it was designed for. |

**Rule.** When the restriction is the premise, let the player earn relief by completing the loop it creates. The first Post is a substantial milestone that justifies removing the restriction outright. Check the total capability a feature grants, including repeated use, before judging it by its single-use cost. An item unlock that leaves a loophole and a chore is a poor substitute for a milestone that gives the whole privilege.

**If a concrete supply problem turns up.** First check whether the player can get more of the specific item from a Nether source. Another option is a narrow fireproof exception for a specific ingredient such as glass, so the player still makes the finished item. Glass is an example of the design approach. Evaluate the ingredient's full range of uses, including which required local steps it could let a player skip. The pack had no concrete supply problem to solve.

**Review questions.**

- Which action would a fully prepared player skip?
- Could imported items restore the route home or provide the first functional local toolchain?
- Does the milestone demonstrate that the player has lived through the new progression, and is the relief substantial enough to feel earned?

## Terrain Extractors

**The original intent and revision.** Placement was supposed to matter. Extractors consumed the chunk resource that feeds them and also generated pollution that impaired the land. Pollution also made multiple extractors in a chunk work against each other. The placement decisions proved too weak to justify that penalty. The revision removed direct extractor pollution and lowered the attribute drain, giving the machines more longevity while retaining resource consumption. [Extractor processing and attribute drain](java/com/itlesports/nightmaremode/block/tileEntities/TerrainExtractorTileEntity.java) · [Pollution mechanics](java/com/itlesports/nightmaremode/agriculture/ChunkPollutionManager.java)

**The desired operating pattern.** A player can set several extractors in a chunk and come back for a useful stock of material. Short operating life would encourage placing one or two, draining the chunk, moving them, and repeating. Moving individual machines is recurring manual labor that works against the purpose of automation. At the time of the interview, automatic item extraction was still deferred. Five full stacks of 64 give 320 units, enough for many batches at current demand. Manual pickup at that scale is an acceptable temporary cost. A proposal that needs dozens of stacks per resource has to revisit that assumption.

**Rule.** Show a credible path to automation from the first version, even when some pieces will arrive later. Evaluate friction as labor per useful batch at the intended demand. A placement constraint is worth keeping when it creates a decision the player can understand and act on. A placement penalty that mainly causes relocation is a weak way to balance an automated producer.

**Confirmed tuning direction.** Leave direct extractor pollution out. If output arrives too quickly, lower the production rate. If one location supplies too much material over its lifetime, increase attribute consumption with care for the setup and relocation burden. Diagnose which failure actually occurs before picking a lever.

**Review questions.**

- What will a sensible player build with one machine, and what will they build with five?
- How often do they collect, refuel, and relocate at expected recipe demand?
- What eventually supplies inputs and takes outputs? Which parts are still missing, and is the first version useful at current volumes?

## Fishing

**The problem.** Waiting for a bobber and right-clicking on cue gives the player little to look at or decide. A large roster in that loop means more catches hidden behind tiny biome-specific rolls. Improving a rod still leaves the player staring at the water. Journey fishing makes the player look for a fish and physically pursue it. A rare target or giant squid can appear on screen, and the player can decide to go for it. Rod upgrades and attachments can then change concrete aspects such as struggle and time to capture. [Fishing minigame](java/com/itlesports/nightmaremode/fishing/FishingGame.java) · [Habitat and depth](java/com/itlesports/nightmaremode/fishing/FishingHabitat.java) · [Husbandry nodes](java/com/itlesports/nightmaremode/skill/NMSkillNodes.java)

**The location lesson.** A shallow puddle reading around 10 m tells the player immediately that there is little depth to work with. A player can wonder whether going farther offshore reaches deeper water, build a dedicated dock, and encounter new fish at depths such as 100 m and beyond. The depth display teaches a relationship the player can test. Offshore geography has a purpose in the player's world and a richer habitat changes what can show up, including whether the giant squid is eligible.

**The obstacle and the late reward.** Seaweed and other junk give the player objects to avoid with the fishing cursor. They also make valuable catches feel less ubiquitous. The change from two to five simultaneous junk targets asked for a little more focus during play. The designer approved the idea of a late attachment that hides junk. Players already avoid it nearly all the time, and by late game the attachment can remove that nuisance while leaving the choice of location, pursuit, and rare encounters in play. This approval is design feedback. The interview did not add the attachment to the game.

**Rule.** A rework can create room for more progression by creating new actions and situations first. Fish varieties, gear, and Husbandry hand-ins have something to build on once players can choose habitat and pursue specific targets. Stat rewards give players a reason to play those nodes. The earlier version of the loop still needs to be engaging. A late upgrade can retire a repeated obstacle whose main purpose has already been served.

**Deferred pitch.** A late trap passively supplies common local fish and leaves rare fish and the giant squid to active fishing. Currently food is already farmable, and stocking fish for Husbandry hand-ins would remove a reason to go fishing. Excluding trap catches from catch counters would preserve the active counter and still allow trap fish to satisfy item hand-ins. Hold off until progression is more settled and there is a reason to build an automatic fishing station. It remains plausible that fishing and its stat nodes work best as an optional side activity. The interview established no need to make it part of the main progression.

**Review questions.**

- Can a player deliberately improve their chance at a catch through location, gear, or pursuit?
- Can they see enough to form and test a hypothesis without first reading an external guide?
- Does an upgrade change an actual part of play, and which parts still matter once it is installed?
- Would passive output fill an unmet need? What happens to counters, item hand-ins, and rewards that were designed to motivate the active loop?

## Hammer Anvils

**The purpose.** The hammer anvil is a frequently used crafting station. In manual play the player uses the ingredient directly on the anvil. It uses an available hammer and applies hunger and wear costs. The manual station needs no GUI. Automation introduces a real reason to expose an inventory, with room to choose the hammer and slots for hoppers to feed. Keep an interaction as simple as its job permits. [Anvil interaction](java/com/itlesports/nightmaremode/block/blocks/templates/BlockHammerAnvil.java) · [Manual and automatic processing](java/com/itlesports/nightmaremode/block/tileEntities/TileEntityHammerAnvil.java)

**The scale.** The initial playtest had manual hammering, with late automation planned for when testers reached it. Manual processing for thousands of pieces can be deliberate. Repeating that labor for the entire game undermines the late-game reward. Plates and ores feed many recipes. An operation that happens early in a chain or appears in several branches costs the player many more hits than the final recipe shows. The tungsten example is drill the ore, hammer the intermediate into shape, cook it, then use the resulting material. A useful production line needs a way to handle the middle steps as well as gathering. Think through the equivalent route for other bulk resources, including routes that use mob drops and the Cistern.

**The reward.** Upgrade a station the player expects to keep. The design should make a diamond anvil with a worthwhile automation upgrade more attractive than many cheap stone anvils plus the labor and food to run them. The current upgrade tiers increase speed, then eliminate anvil wear and eventually the need for a hammer. A working manual playtest is an acceptable first slice when the later automation already has a credible design. [Upgrade tiers](java/com/itlesports/nightmaremode/util/AutoAnvilUpgrade.java)

**Rejected pitch.** Optional well-timed hits would save hammer durability. This adds a minigame to a foundational production step whose job is direct conversion. Even for manual play it can make the natural way to improve throughput worse. The designer described switching between four anvils for roughly four times the throughput rather than staying locked onto one. A precision target or timing window would compete with that simple parallel setup. Timing may fit a dedicated activity such as fishing or a horse-taming minigame. For the anvil, keep the current interaction. Consider additional tiers only if there is a worthwhile bonus to give them.

**Review questions.**

- How many operations does the whole recipe tree take for one batch and for a normal stockpile?
- Does the proposed interaction make manual production clearer, or does it ask for attention that the station's purpose cannot justify?
- At which tier can players automate the whole chain? Why invest in one good station when cheap ones can run in parallel?
- What new action would require a screen or slot? Can direct interaction already handle the manual operation?

## Parallel Cauldron Cooking

**The problem and playtest trigger.** Journey Mode intentionally slowed cauldron cooking. In playtesting, players hit a painful bottleneck on bulk cooking because campfires beneath the cauldron had to stay fueled across long sequential runs. Parallel cooking lets a single cycle process multiple distinct recipes at once whenever the ingredients and output slots fit. [Batch cooking logic](java/com/itlesports/nightmaremode/crafting/CauldronBatchCooking.java) · [Cauldron hook](java/com/itlesports/nightmaremode/mixin/blocks/CauldronTileEntityMixin.java)

**Intuitive baseline vs. upgrade.** Even without the playtest complaint, parallel cooking matches what a first-time player naturally expects a cauldron to do when they load several foods into it. Because the cauldron arrives fairly late in the early game and the speed nerf made sequential bulk cooking borderline unusable, parallel cooking belonged on the base cauldron rather than behind an upgrade. Upgrades can still be layered on later once the base station is pleasant to use.

**Rejected alternative.** Gate parallel cauldron cooking behind a mid-game cauldron upgrade. Rejected because withholding an intuitive quality-of-life fix would leave the unupgraded station feeling broken rather than creating an exciting tier jump.

**Rule.** When a deliberate nerf makes a core station feel punishing in housekeeping rather than in decision-making, consider an intuitive baseline rework that rewards loading the station well. Reserve upgrades for genuine capability jumps on top of a usable baseline, not for fixing a baseline that players already hate using.

**Review questions.**

- Would a first-time player naturally expect the base station to behave this way?
- If this behavior is held back for an upgrade, is the unupgraded station still tolerable at the point players unlock it?
- Does the buff undermine the original constraint (like fuel management), or does it keep the constraint intact while rewarding smarter batching?

## Coal-to-Diamond Cistern Recipe

**The premise.** Turning 48 coal blocks and 8 Brew Powder in Slurry (heat 3, 120 stirs, 144,000 ticks, gated behind `BRING_BREW_POWDER_8` and `KILL_WITHER`) into a single diamond is deliberately extravagant: a full double chest of coal yields roughly 8 diamonds. [Coal-to-diamond recipe](java/com/itlesports/nightmaremode/util/JourneyRecipes.java)

**Why the bad deal works.** Diamonds are non-renewable and late-game stripmining gets dull even when Prismatic Armor speeds it up. Coal can be drilled and stockpiled in huge amounts, and turning carbon into diamond is a clever, grounded use of the Cistern chemistry system. Here the bad exchange rate is part of the charm: active mining stays faster in every way, while an industrial coal setup gets a memorable, optional sink.

**The non-footgun rule.** This recipe shipped without playtesting because its blast radius is tiny. Placed late in progression with a slow, expensive ratio, it cannot accidentally obsolete mining or tangle mandatory recipes. If playtesting shows it needs help, the rate is trivial to tweak—or the recipe can be cut entirely. If nobody builds it, leaving it in harms nothing.

**Rule.** Outside-the-box, flavor-driven alternate routes belong in late progression when they give stockpiled automated resources a creative sink without outclassing the main gathering loop. Judge experimental recipes by their blast radius: low-risk, reversible additions need less upfront proof than changes that sit on the critical path.

**Review questions.**

- Does the alternate route give an automated stockpile a fun sink while leaving the primary loop (mining, exploring, fighting) superior for speed?
- Does the recipe make memorable real-world or in-world sense (e.g., carbon under extreme processing -> diamond), rather than feeling like arbitrary item conversion?
- If the numbers turn out wrong in playtesting, can you tune or delete it without breaking any downstream progression?

## Mechanical Stress and Tiered Components

**The premise.** Adding stress to BTW mechanical power turns power distribution into a network-design puzzle instead of letting one water wheel run an entire base forever. Exceeding capacity or a gearbox's stress cap immediately breaks the stressed gearbox. Because the break happens as soon as you attach the component that pushed the line over the limit, it communicates the rule clearly and usually only breaks one or two gearboxes rather than wiping out a whole factory. [Stress validation](java/com/itlesports/nightmaremode/mechanical/MechanicalStressManager.java)

**Accepted pitches.**
- **Reinforced Gearbox (higher stress capacity):** Approved as a safe, natural upgrade. It rewards unlocking later resources, increases layout flexibility, and gives players the satisfaction of upgrading old infrastructure after they have already learned the base puzzle.
- **Upgraded Redstone Clutch (non-destructive overload breaker):** Approved as a late flexibility tool that repurposes an existing BTW mechanical primitive rather than adding a new GUI machine. By the time players can craft it, they have already mastered multi-source stress design.

**Rule.** Let the base system teach the constraint with clear, immediate feedback. Once players have lived with the puzzle, tiered upgrades to core workhorse blocks (gearboxes, clutches, saws, millstones, cisterns, cauldrons, drills) are one of the highest-value, lowest-risk ways to expand content. Even modest bonuses (such as higher capacity, a ~15% speed boost, or lower pollution) make a new resource feel rewarding.

**Review questions.**

- Does the base failure state clearly point to what the player just did wrong without nuking unrelated parts of their base?
- Has the player already learned the core puzzle before the upgrade removes friction or raises the cap?
- Can this extend or upgrade an existing BTW/Journey workhorse block instead of inventing a brand-new station?

## Diamond Refinement, Failure Rolls, and Waste Byproducts

**The premise.** Diamond ore drops `diamondBearingRock` and runs through a multi-step Cistern chain with an 8–12% chance of `failedDiamondRefinement` and a 20–35% chance of `refinementWaste`. Failed refinement can be salvaged back into `diamondBearingMaterial` with nickel binding and lithium stabilizer, and both byproducts have skill hand-in nodes. This gives diamond processing real industrial depth and makes the late post-Wither coal-to-diamond recipe feel like an even bigger QoL payoff because it skips the whole chain. [Diamond refinement recipes](java/com/itlesports/nightmaremode/util/NMInitializer.java)

**Where the pitch works—and where it fails.**
- **Rare late-game ores:** Adding a similar failure + salvage roll to another rare ore is safe and adds depth without breaking progression.
- **Common/bulk ores (e.g., tungsten) or broad copy-pasting:** Rejected. When an ore is abundant, players will not care enough to salvage failures, so failed items just clog inventories. Spreading RNG failure across many ores pokes the player with constant feels-bad losses throughout the whole game.

**Clutter items are allowed in moderation.** `refinementWaste` does not need a full downstream crafting tree; existing mainly as industrial clutter with a one-time skill hand-in is completely acceptable for an explicit waste byproduct.

**Rule.** Use RNG failure and waste byproducts sparingly, and only on rare, high-value resources where salvaging a failed piece actually matters. Never copy-paste failure rolls onto mass-produced ores.

**Review questions.**

- Is the ore rare enough that the player will actually care about recovering a failed batch instead of trashing it?
- How many chains in the game already use RNG failure? Would adding another make failure feel pervasive?
- If the recipe outputs a waste item, is it intentionally labeled as waste/clutter rather than masquerading as an unfinished crafting intermediate?

## Industrial Pollution and Anti-Sandboxing

**The premise.** Unlike Terrain Extractors (where pollution fought the machine's own job), pollution on Millstones, Saws, and Miner Drills creates zoning and upgrade pressure. Early cheap industry is dirty, while higher tiers clean it up (Obsidian Millstone cuts pollution to 30%, Blood Saw drops block pollution to 0, Tier 1–4 Drills drop from 90 to 55 to 25 to 0 per coal). Pollution itself is still experimental and may be simplified after playtesting. [Pollution mechanics](java/com/itlesports/nightmaremode/agriculture/ChunkPollutionManager.java)

**Why maximum pollution breaks gearboxes (anti-sandboxing).** If pollution only damaged local soil and crops, players could simply place their dirty mechanical network down a 50-block Nether highway in an empty chunk and ignore pollution forever. Having extreme pollution physically break gearboxes means an unmanaged factory destroys its own drive line—so even if the player isn't standing nearby to hear it break, production stops and they have to respect the limit.

**Deferred pitch.** A late-game, mechanically powered **Pollution Scrubber** consuming chemistry items (such as Filter Cartridges) to clean chunk pollution. On the table because it ties into chemistry nicely, *but deferred* until playtesting proves pollution is actually a deal-breaker. Cleaner machine tiers, roads/asphalt between farm and factory, and planters/fertilizers may already give players enough answers without undercutting zoning.

**Rule.** When a systemic penalty is meant to constrain industry rather than just farming, verify that players cannot trivially sandbox it into an empty chunk. Hold off on adding dedicated counter-machines to experimental penalties until playtesting shows existing tiers and base layout aren't enough.

**Review questions.**

- Can a player completely dodge this penalty by building the machines 50 blocks away from their farm? If so, is that intended or a loophole?
- Do existing higher-tier machines or base-layout tools already solve the problem at the intended stage?
- Has playtesting actually shown players getting stuck on this penalty, or is the counter-machine solving a hypothetical pain point?

## Thirst, Survival Bite, and Passive QoL

**The premise.** Thirst is a newer survival system paired with tiered drinking vessels (dirty vs. clean water, multi-drink capacity, fireproof variants, and potion-infused canteens). Although the initial code slice only blocked sprinting at 0 thirst, the intended design is **lethal like hunger** once finalized and balanced. Survival meters in Journey Mode should have real teeth. [Thirst tracking](java/com/itlesports/nightmaremode/util/JourneyThirst.java) · [Water vessels](java/com/itlesports/nightmaremode/item/items/ItemWaterVessel.java)

**Pitch verdicts.**
- **Hot-biome / Nether thirst drain multipliers:** Deferred. Good in spirit, but premature before baseline thirst hits playtesting—the absence of water in the Nether may already be challenge enough. Don't layer extra balance multipliers onto an unplaytested core loop.
- **Dedicated anti-thirst chemistry potion:** Rejected as inventory-slot bloat. Late-game canteens already hold many drinks with low effort, so carrying a separate potion to slow drain wastes an inventory slot.
- **Slower thirst drain as a Skill Node reward:** Approved in concept. Passive QoL that isn't worth an inventory slot fits naturally as a permanent Skill Node perk.
- **Bulk water purification via Cauldron or Cistern:** Approved immediately. Letting players purify batches of dirty water vessels on existing bulk stations (mirroring brick-oven purification) removes one-by-one tedium without adding a dedicated new machine.

**Rule.** Give core survival meters real stakes, wait for baseline playtesting before adding situational drain multipliers, and route passive QoL into Skill Nodes or upgraded equipment rather than single-purpose consumables that eat inventory slots.

**Review questions.**

- Has the baseline survival system been playtested enough to know whether extra multipliers are needed?
- Would a player actually give up an inventory slot to carry this consumable, or does it belong on a Skill Node or existing tool/canteen?
- Can bulk handling of this system piggyback on an existing station (Cauldron, Cistern, Oven)?

### Temperature and drinking during exploration

**Player problem.** An unarmored swimmer reached dangerous cold in eight seconds, a dry night could be lethal even indoors, and looking at a river while crouching automatically gave safe water. The thermometer also needed to communicate the first change in either direction.

**Accepted direction.** Keep the five-day grace period and lethal extremes. Ease ordinary exposure, increase danger with world progression and give easy combat a modest break. Drinking directly from still or flowing water takes a deliberate empty-hand crouch and right-click, with a little more poison risk than dirty water in a vessel. Fire nearby should help a cold player recover. Catching fire or falling into lava should cause a sharp rise.

**Implementation and tradeoff.** World stage changes how fast exposure builds. It leaves recovery and the safe limits of dry mild nights alone. The first thermometer change comes at two points from neutral, while the last two bands signal penalties and damage. Hand drinking and dirty vessels restore the same amount so the poison difference stays small per refill. Clean water remains the reliable travel supply. See [the survival reference](JOURNEY_PROGRESSION_REFERENCE.md#thirst-and-water-vessels) for tuning.

**Playtest.** Compare the same river crossing before and after the first Nether trip. Can a player see the change, reach shore and warm up before damage? Check that a dry mild night stays survivable, a prolonged freezing swim remains dangerous, and standing at the bank never rolls poison without a click.

## New Materials, Sidegrade Armor, and Multi-Axis Machine Tiers

**The default material bundle.** When adding a solid, metal-like material (anything tough enough to plausibly be gear in a game, plus strong candidates like Graphite), assume by default it should receive a **tool set, armor set, decorative compression block** (9 ingots in a crafting grid or 16 in a Soulforge), and **associated skill nodes**. [Alloy equipment registry](java/com/itlesports/nightmaremode/item/JourneyAlloys.java)

**Sidegrade armor sets.** Armor sets do not need to form a strict linear stat staircase. Sidegrade sets whose main draw is their set bonus—whether a utility quirk (Glass speed at home, Prismatic ore vision, Platinum deep mining) or a situational damage-type guard—are explicitly encouraged so players rotate sets for different jobs.

**Cross-system weaving (the hardest and most important step).** A new material should not exist in an isolated content bubble. Tie it into existing progression—for example, weaving a Platinum item into Blood Ingots / Soulforged Steel or building a **Platinum Millstone**—so unlocking it enriches existing chains.

**Multi-axis machine tiers (cold-pitch calibration results).**
- **Tiered Millstones / Saws trading speed, pollution, and mechanical stress:** Enthusiastically approved. A fast, clean high-tier Millstone (e.g., Platinum) that draws noticeably more mechanical stress directly connects metallurgy, pollution, and the mechanical stress puzzle (and raises demand for Reinforced Gearboxes).
- **Tiered Cisterns with speed / material-affinity bonuses:** Approved with caveats—never invent nonexistent materials (verify live ores/metals first), and ensure EMI clearly communicates any tier-dependent rule (such as reduced stir counts). Material-affinity bonuses (like anvils taking fewer hits on their own metal) are a strong alternative pattern.

**Rule.** Weave every new material into existing recipes and workhorse machine ladders, and design machine tiers across interacting axes (speed × stress × pollution × material affinity) rather than flat copy-pasted upgrades. Always check live registered materials and EMI communication before proposing a tier.

**Review questions.**

- Where does this new material connect into *existing* progression so it isn't an isolated silo?
- Does its armor set give the player a concrete reason to swap into it for a specific job or hazard?
- Can this material power a new tier of an existing workhorse machine that creates an interesting tradeoff (e.g., speed and low pollution vs. higher mechanical stress)?
- Are every referenced material and every EMI-visible parameter verified against the live codebase?

## Event farms and the late alloy chain

**The player problem.** A Blood Moon hunt can supply a first tool. Once a condenser can turn repeated hostile deaths into stockpiles, a handful of orbs per recipe gives players little reason to keep the farm running. The designer asked for two kinds of demand. Every new batch of late metal should draw on earlier production, and a player with a large farm should have meaningful goals beyond the next unlock.

**Accepted direction.** Keep hunting useful before a farm exists. Feed Blood Ingots into Dark Ingots, use Dark in the former steel slots of Deadzone Alloy, then use Deadzone in Phase Steel Charges alongside Eclipse Shards. Sealed Quicksilver and Endstone Ceramic should also carry earlier alloys into Phase Steel. A player building a portal now has a reason to maintain the earlier foundry and both event farms.

**Two branches, one final melt.** We chose Coresteel for Sealed Quicksilver, then added Quicksilver to Endstone Clay. Smelt the clay and combine the resulting ceramic with the Deadzone-based charge in the crucible. That keeps all six assembler inputs and avoids charging a second Deadzone Ingot for the same melt. Check what the same change would cost someone making 32 clay for the skill tree or a full suit of ceramic armor.

**Where the cost belongs.** Put recurring costs in the metal itself. Reserve the 2,048-orb and 2,048-shard offerings for optional stat rewards. Making a 32-stack offering the only way into the next tier would turn a measure of farm output into a one-time inventory test. A shared drop-rate reward can improve unattended production as well as hand hunting. The exact percentages, ingredient amounts and reward values are tuning choices. See the [progression reference](JOURNEY_PROGRESSION_REFERENCE.md) for current values.

**Checks for another tier.**
- Trace a first batch from mined or dropped inputs. Exclude unpacking and smelting gear made from the target metal. Check which hand-ins and stations must already be available.
- Price an entire build in basic drops, including duplicate ingredients hidden inside earlier alloys. If the first condenser is too slow to earn, tune its bootstrap cost before raising every farm's yield.
- Kill credit and pickup are separate. A chest that collects player-only loot cannot supply a bulk offering unattended. Verify the death roll, event window, available inventory, and hopper extraction. Overlapping collectors must not multiply the same roll.
- For long rail supply lines, reward the track investment. A short stretch of powered rails should do the acceleration work. Rider input alone should leave a reason to build that stretch, and freight should be able to couple without a seated driver.

## The Great Journey, Railroads, and Phase Steel Portals

**The premise.** The Stronghold sits ~51,024 blocks from spawn behind five concentric outer Overworld rings (`Deadzone -> Cruel Desert -> Great Void -> Lost Ocean -> Frozen Wastes`), with Nether portals blocked past 20,000 blocks in the Overworld (2,500 in the Nether). The intended first crossing is a slow, one-time logistics expedition: building a huge railroad and pushing minecart chests stocked with rails, blocks, food, water, and gear through hostile territory. Death returns the player to world spawn so they cannot get deathlooped out in the rings. [Outer ring boundaries](java/com/itlesports/nightmaremode/worldgen/OverworldTierHelper.java) · [Outer biomes](java/com/itlesports/nightmaremode/worldgen/OverworldOuterBiomes.java)

**Existing late-game payoff.** Post-Dragon **Phase Steel Portals** already solve revisiting the outer rings (16 color channels, cross-dimension and long-distance transport for players, entities, and items, requiring chunkloading). [Phase portal system](java/com/itlesports/nightmaremode/world/PhasePortalManager.java)

**Rejected pitch.** Craftable pre-Dragon forward checkpoints / fast-travel anchors placed at ring borders. Rejected because the first crossing is intentionally a one-time railroad expedition, and Phase Steel Portals already deliver earned fast travel once the Dragon falls.

**Rule.** Before proposing transport shortcuts, checkpoints, or convenience tools, check `JOURNEY_PROGRESSION_REFERENCE.md` and live code to see whether a later progression tier already delivers that payoff—and verify that the shortcut wouldn't undercut the intended first-run logistics challenge.

**Review questions.**

- Does a later tier (like Phase Steel Portals or asphalt roads) already solve this travel problem?
- Would this convenience remove the need to prepare mobile supplies or build infrastructure for the first crossing?

## Mobs, Biomes, Worldgen Cost, and Structures

**Mobs.** Journey Mode already has a large mob roster; avoid pitching new mobs casually or suggesting generic stat-inflated variants. **Prefer mob variants of existing archetypes with one clean, readable exclusive ability** (like a Shadow Zombie–style variant) over completely original custom mobs with convoluted mechanics. Do **not** pitch mobs that sabotage player-placed machines/blocks, rely on niche ledge/void-yank instant-death traps (full item loss from unclear telegraphs is way too intrusive), or force weird gimmick minigames onto combat. Propose new mob variants mainly when a specific area or dimension is genuinely underpopulated in threats (for example, **The End**, or a future distinct biome such as a volcanic biome).

**Biomes, planned Temperature, and worldgen cost.** Biomes act as blank canvases for new exclusive resources (such as Platinum in Chalk Hills) and for the planned **Temperature** system. Planned Temperature direction: lenient for the first 5 days, then night cold (wearing no armor cools you down, requiring fire/light), armor insulation attributes, hot daytime / cool nighttime deserts, roofs negating regular biome heat (except Nether / extreme-heat biomes), colder caves/rain, water cooling / lava heating—with the core progression hook being **locking extreme biomes (Volcano + Extreme Cold, shipped together) behind heat/cold-resistant armor**, rewarding explorers with abundant ores + two exclusive biome ores that alloy into a new gear set woven back into the Nether villager progression. **Operational constraint:** Overworld biomes require generating new chunks or starting a fresh world, so new Overworld biomes are rarely greenlit outside major worldgen updates—isolated regions or separate dimensions carry much lower migration cost. [Inner Journey biomes](java/com/itlesports/nightmaremode/worldgen/JourneyBiome.java)

**Structure aversion.** Custom NBT structures/POIs require slow manual MCEdit schematic authoring and are hard to make consistently compelling. Do **not** routinely pitch brand-new custom structures. Prefer mechanics, resources, machines, biomes, or variants/extensions of existing structures (such as Desert Temple variants) unless the user specifically asks for structures.

**Review questions.**

- Is the target area actually lacking threats, or already well-stocked with mobs?
- Does this mob do something mechanically distinct in its habitat instead of just hitting harder with more HP?
- Does this worldgen pitch require existing players to regenerate chunks, and is the payoff big enough to justify it?
- Does this idea rely on authoring custom NBT schematics that could be solved more cleanly with terrain, ores, plants, or stations?

## Apply the right standard to the right friction

| Proposed change | Ask what it buys and what it removes | Verdict from the interview |
| --- | --- | --- |
| Protect any nine stacks during the Nether bootstrap | What would the best nine stacks and repeat crossings unlock? | Reject. It lets players import their way out of the rework. |
| Restore direct pollution to Terrain Extractors | What placement decision is improved, and how many moves does the player now have to make? | Reject. Balance the relevant rate or lifetime instead. |
| Hide fishing junk with a late-game attachment | Which fishing decisions still matter once routine obstacles are gone? | Accept as a late convenience. Habitat, pursuit and rare catches still matter. |
| Give well-timed anvil hits a durability bonus | Will extra attention make bulk processing better, including when players work several anvils? | Reject. Keep the direct crafting interaction. |
| Passively supply common fish through a trap | Is food supply a problem, and can the outputs bypass the goals of the fishing nodes? | Defer. Farmable food gives little added value, and item hand-ins remain vulnerable even if catch counts are protected. |
| Gate parallel cauldron cooking behind an upgrade | Is the base cauldron usable under the speed nerf without it, and would a new player already expect it? | Reject upgrade gating; put it on the base cauldron as an intuitive counterweight to the speed nerf. |
| Add a very expensive post-Wither coal-to-diamond Cistern recipe | Does it obsolete mining, or is it a safe, memorable late sink for drilled coal? | Accept as a low-risk flavor fallback. Easy to tune or cut; fine even if rarely used. |
| Add a Reinforced Gearbox and upgraded Redstone Clutch overload breaker | Has the player already learned the stress puzzle, and does this reward new resources without breaking the puzzle? | Accept. Safe, rewarding upgrades to core workhorse blocks. |
| Add RNG failure + salvage to other ore chains | Is the ore rare enough to care about salvage, and is RNG failure still rare across the whole game? | Conditional: accept in moderation for rare ores; reject for common/bulk ores like tungsten. |
| Add a mechanical Pollution Scrubber consuming Filter Cartridges | Has playtesting shown clean machine tiers and zoning aren't enough, and does it undercut base zoning? | Defer. Strong chemistry tie-in, but wait until playtesting proves pollution needs a dedicated cleaner. |
| Add hot-biome thirst drain multipliers before playtesting | Is baseline thirst tested yet, and is water scarcity already enough? | Defer until baseline thirst hits playtesting. |
| Add a dedicated anti-thirst potion vs. a Skill Node perk | Is passive drain reduction worth a hotbar slot over a late canteen? | Reject potion as slot bloat; accept slower thirst drain as a Skill Node reward. |
| Allow bulk dirty-water purification in Cauldrons / Cisterns | Does it remove one-by-one tedium using an existing bulk station? | Accept immediately. |
| Add multi-axis high-tier machines (e.g., fast/clean Platinum Millstone with high mechanical stress) | Does it reward a new material while linking speed, pollution, and the mechanical stress puzzle? | Accept enthusiastically. |
| Add tiered Cisterns with speed or material-affinity bonuses | Are referenced materials real, and can EMI communicate any tier-specific parameter clearly? | Accept with EMI legibility check and verified live materials. |
| Add pre-Dragon Great Journey ring checkpoints | Does this undercut the intended railroad + minecart-chest expedition, and does post-Dragon already solve travel? | Reject. Phase Steel Portals already handle post-Dragon fast travel; keep the first crossing an expedition. |
| Pitch custom NBT structures/POIs or casual new Overworld biomes | Does it force MCEdit schematic work or chunk resets without a major resource/dimension hook? | Avoid by default; prefer existing-structure variants, isolated/new dimensions, or non-worldgen systems. |
| Add original high-gimmick End mobs (void-yank angler, drill-harassing scuttler, position-swapper) | Is it overly niche/intrusive (void instant death) or machine-sabotaging when a clean mob variant fits better? | Reject. Prefer recognizable mob variants with one clean exclusive ability (e.g., Shadow Zombie style) over convoluted custom-mob gimmicks. |

The difference is the job the friction is doing at that point in progression. A rule that forces players to create an entire new supply chain—or build a 50,000-block railroad across five hostile rings—has a different job from weeds they have learned to steer around, a machine they have to pick up repeatedly, or a slow station that refuses to cook two foods in the same pot.

## Questions for later interviews

- **End mobs & End gameplay loop:** Validate concrete new mob concepts for The End (currently underpopulated) and what makes traversing/farming the Outer End exciting.
- **Skill Tree Architecture & Trading:** Where is the line between a skill node that hard-gates a machine/recipe vs. an optional stat/QoL reward, and how should villagers/Nether Posts/Nightmare Merchant fit into the economy?
- **Temperature playtesting.** How often do prepared players need to interrupt an ordinary trip to warm up, and do extreme biomes still justify a dedicated armor set?

Record each new case with its observed behavior, the initial prediction, the designer's correction, at least one rejected alternative, and a test another agent can apply. Use a feature outside the recorded examples to test the guide. Have the agent make a first-pass pitch before showing it the designer's verdict, then add any missed principle with a concrete example.
