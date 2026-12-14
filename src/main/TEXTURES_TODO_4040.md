# Journey Mode `beta-4040` Texture Manifest

All new `beta-4040` assets were intentionally left as missing textures for the dedicated texture agent. Paths below are relative to `src/main/resources/assets/nightmare/textures/` and were verified against live Minecraft 1.6.4 startup icon registration and entity/armor renderers.

---

## 1. Needs Redo (9 Textures from Previous Pass)

These 9 block textures already exist on disk from the earlier pass and must be **redone** to match quality/style standards:

- `blocks/ifhyArmorStand.png`
- `blocks/ifhyArmorStandTop.png`
- `blocks/ifhyBatchGovernor.png`
- `blocks/ifhyBatchGovernorDone.png`
- `blocks/ifhyBatchGovernorFace.png`
- `blocks/ifhyExpeditionAirPump.png`
- `blocks/ifhyExpeditionAirPumpTop.png`
- `blocks/ifhySolarCabinet.png`
- `blocks/ifhySolarCabinetTop.png`

---

## 2. New Block Textures to Create (151 PNGs)

### Transmission & Safety
- `blocks/ifhyReinforcedGearBox.png`
- `blocks/ifhyReinforcedGearBox_input.png`
- `blocks/ifhyReinforcedGearBox_output.png`
- `blocks/ifhySafetyClutch.png`
- `blocks/ifhySafetyClutchTripped.png`
- `blocks/ifhySafetyClutch_input.png`
- `blocks/ifhySafetyClutch_output.png`

### Alloy Millstones (3 tiers × 8 faces/states = 24)
- `blocks/ifhyPlatinumMillstone.png`, `ifhyPlatinumMillstoneBottom.png`, `ifhyPlatinumMillstoneBottomPowered.png`, `ifhyPlatinumMillstoneFull.png`, `ifhyPlatinumMillstonePowered.png`, `ifhyPlatinumMillstonePoweredFull.png`, `ifhyPlatinumMillstoneTop.png`, `ifhyPlatinumMillstoneTopPowered.png`
- `blocks/ifhyRefinedPrismaticMillstone.png`, `ifhyRefinedPrismaticMillstoneBottom.png`, `ifhyRefinedPrismaticMillstoneBottomPowered.png`, `ifhyRefinedPrismaticMillstoneFull.png`, `ifhyRefinedPrismaticMillstonePowered.png`, `ifhyRefinedPrismaticMillstonePoweredFull.png`, `ifhyRefinedPrismaticMillstoneTop.png`, `ifhyRefinedPrismaticMillstoneTopPowered.png`
- `blocks/ifhyEnderMillstone.png`, `ifhyEnderMillstoneBottom.png`, `ifhyEnderMillstoneBottomPowered.png`, `ifhyEnderMillstoneFull.png`, `ifhyEnderMillstonePowered.png`, `ifhyEnderMillstonePoweredFull.png`, `ifhyEnderMillstoneTop.png`, `ifhyEnderMillstoneTopPowered.png`

### Saw Ladder (14)
- `blocks/ifhyPlatinumSaw.png`
- `blocks/ifhyDiamondSaw.png`
- `blocks/ifhySteelSaw.png`, `ifhySteelSawFront.png`, `ifhySteelSawBlade.png`, `ifhySteelSawBladePowered.png`
- `blocks/ifhyDeadzoneSaw.png`, `ifhyDeadzoneSawFront.png`, `ifhyDeadzoneSawBlade.png`, `ifhyDeadzoneSawBladePowered.png`
- `blocks/ifhyEnderSaw.png`, `ifhyEnderSawFront.png`, `ifhyEnderSawBlade.png`, `ifhyEnderSawBladePowered.png`

### Alloy Cisterns (5 tiers × 4 faces = 20)
- `blocks/ifhyPlatinumCistern_side.png`, `_top.png`, `_bottom.png`, `_inner.png`
- `blocks/ifhyRefinedDiamondCistern_side.png`, `_top.png`, `_bottom.png`, `_inner.png`
- `blocks/ifhyBloodCistern_side.png`, `_top.png`, `_bottom.png`, `_inner.png`
- `blocks/ifhySteelCistern_side.png`, `_top.png`, `_bottom.png`, `_inner.png`
- `blocks/ifhyPhaseSteelCistern_side.png`, `_top.png`, `_bottom.png`, `_inner.png`

### Alloy Cauldrons & Crucibles (10)
- `blocks/ifhyCoresteelCauldron.png`, `ifhyCoresteelCauldronTop.png`
- `blocks/ifhySoulforgedCauldron.png`, `ifhySoulforgedCauldronTop.png`
- `blocks/ifhyPhaseSteelCauldron.png`, `ifhyPhaseSteelCauldronTop.png`
- `blocks/ifhySoulforgedCrucible.png`, `ifhySoulforgedCrucibleTop.png`
- `blocks/ifhyEnderCrucible.png`, `ifhyEnderCrucibleTop.png`

### Metal-Affinity Anvils, Forges, Solar Cabinet & Alchemical Column (14)
- `blocks/ifhyCoresteelAnvil.png`
- `blocks/ifhyPlatinumAnvil.png`
- `blocks/ifhyDiamondSolarCabinet.png`, `ifhyDiamondSolarCabinetTop.png`
- `blocks/ifhyDeadzoneForge.png`, `ifhyDeadzoneForge_front_lit.png`, `ifhyDeadzoneForge_top.png`, `ifhyDeadzoneForge_top_lava.png`
- `blocks/ifhyEnderForge.png`, `ifhyEnderForge_front_lit.png`, `ifhyEnderForge_top.png`, `ifhyEnderForge_top_lava.png`
- `blocks/ifhyAlchemicalColumn.png`, `ifhyAlchemicalColumnOn.png`

### Tier 2 Extractors & Event Condensers (17)
- `blocks/ifhyDeepCoreExtractor0.png` (Potassium)
- `blocks/ifhyDeepCoreExtractor1.png` (Nitrogen)
- `blocks/ifhyDeepCoreExtractor2.png` (Moisture)
- `blocks/ifhyDeepCoreExtractor3.png` (Porosity)
- `blocks/ifhyDeepCoreExtractor4.png` (Acidity)
- `blocks/ifhyBloodCondenser.png`, `ifhyBloodCondenserTop.png`
- `blocks/ifhySteelBloodCondenser.png`, `ifhySteelBloodCondenserTop.png`
- `blocks/ifhyDarkBloodCondenser.png`, `ifhyDarkBloodCondenserTop.png`
- `blocks/ifhyEclipseCondenser.png`, `ifhyEclipseCondenserTop.png`
- `blocks/ifhyQuicksilverEclipseCondenser.png`, `ifhyQuicksilverEclipseCondenserTop.png`
- `blocks/ifhyPhaseEclipseCondenser.png`, `ifhyPhaseEclipseCondenserTop.png`

### Storage Blocks, Masonry & Hopper Filter Overlays (6)
- `blocks/ifhyCobaltBlock.png`
- `blocks/ifhyTempersteelBlock.png`
- `blocks/ifhyRefractoryGraphiteBricks.png`
- `blocks/ifhySlagGrate.png` (hopper overlay)
- `blocks/ifhyOreMesh.png` (hopper overlay)
- `blocks/ifhyBotanicalSieve.png` (hopper overlay)

### Extreme Biomes, Ores (3 Strata Each), Trees & Crops (39)
- `blocks/ifhyCalderaBasalt.png`
- `blocks/ifhyCharredVent.png`
- `blocks/ifhyFroststone.png`
- `blocks/ifhyPackedGlacialIce.png`
- `blocks/ifhyVulcaniteOre.png`, `ifhyVulcaniteOre_strata_2.png`, `ifhyVulcaniteOre_strata_3.png`
- `blocks/ifhyBorealiteOre.png`, `ifhyBorealiteOre_strata_2.png`, `ifhyBorealiteOre_strata_3.png`
- `blocks/ifhyAshthornLog.png`, `ifhyAshthornLog_top.png`, `ifhyAshthornLeaves.png`, `ifhyAshthornSapling.png`
- `blocks/ifhyRimeFirLog.png`, `ifhyRimeFirLog_top.png`, `ifhyRimeFirLeaves.png`, `ifhyRimeFirSapling.png`
- `blocks/ifhyMagmaBlossomCrop_stage_0.png`, `_stage_1.png`, `_stage_2.png`
- `blocks/ifhyRimeBellCrop_stage_0.png`, `_stage_1.png`, `_stage_2.png`
- `blocks/ifhyCinderStalk_stage_0.png` .. `ifhyCinderStalk_stage_7.png` (8 stages)
- `blocks/ifhySoulBulb_stage_0.png` .. `ifhySoulBulb_stage_7.png` (8 stages)

---

## 3. New Item Textures to Create (70 PNGs)

### Cobalt Chain & Equipment (16)
- `items/ifhyImpureCobaltSlurry.png`
- `items/ifhyFailedCobaltPrecipitation.png`
- `items/ifhyCobaltPrecipitate.png`
- `items/ifhyCobaltIngot.png`
- `items/ifhyCobaltPlate.png`
- `items/ifhyCobaltPickaxe.png`, `ifhyCobaltAxe.png`, `ifhyCobaltShovel.png`, `ifhyCobaltHoe.png`, `ifhyCobaltSword.png`, `ifhyCobaltScythe.png`
- `items/ifhyCobaltHelmet.png`, `ifhyCobaltChestplate.png`, `ifhyCobaltLeggings.png`, `ifhyCobaltBoots.png`
- `items/ifhyCobaltHammer.png`

### Graphite Equipment (11)
- `items/ifhyGraphiteFiber.png`
- `items/ifhyGraphitePickaxe.png`, `ifhyGraphiteAxe.png`, `ifhyGraphiteShovel.png`, `ifhyGraphiteHoe.png`, `ifhyGraphiteSword.png`, `ifhyGraphiteScythe.png`
- `items/ifhyGraphiteHelmet.png`, `ifhyGraphiteChestplate.png`, `ifhyGraphiteLeggings.png`, `ifhyGraphiteBoots.png`

### Alloy Hammers (5 additional)
- `items/ifhyPlatinumHammer.png`
- `items/ifhyCoresteelHammer.png`
- `items/ifhyDeadzoneHammer.png`
- `items/ifhyPhaseSteelHammer.png`
- `items/ifhyTempersteelHammer.png`

### Extreme Biomes, Tempersteel & Lined Armor (20)
- `items/ifhyLinedHelmet.png`, `ifhyLinedChestplate.png`, `ifhyLinedLeggings.png`, `ifhyLinedBoots.png`
- `items/ifhyRawVulcanite.png`, `ifhyVulcaniteIngot.png`
- `items/ifhyRawBorealite.png`, `ifhyBorealiteIngot.png`
- `items/ifhyTempersteelIngot.png`, `ifhyTempersteelFlux.png`
- `items/ifhyTempersteelPickaxe.png`, `ifhyTempersteelAxe.png`, `ifhyTempersteelShovel.png`, `ifhyTempersteelHoe.png`, `ifhyTempersteelSword.png`, `ifhyTempersteelScythe.png`
- `items/ifhyTempersteelHelmet.png`, `ifhyTempersteelChestplate.png`, `ifhyTempersteelLeggings.png`, `ifhyTempersteelBoots.png`

### Sap Tapping, Crops, Flowers, Filters & Fishing (18)
- `items/ifhyPaleSap.png`, `ifhyAmberResin.png`, `ifhyFrostGum.png`
- `items/ifhyWaterproofingWax.png`, `ifhyThermalBalm.png`, `ifhyPitchBriquette.png`
- `items/ifhyMagmaBlossom.png`, `ifhyMagmaBlossomSeeds.png`
- `items/ifhyRimeBell.png`, `ifhyRimeBellSeeds.png`
- `items/ifhyCinderStalkSeeds.png`, `ifhyCinderGrain.png`
- `items/ifhySoulBulbSeeds.png`, `ifhySoulPetals.png`
- `items/ifhySlagGrate.png`, `ifhyOreMesh.png`, `ifhyBotanicalSieve.png`
- `items/ifhyFishingSkimmerUpgrade.png`

---

## 4. Worn Armor Layer Textures to Create (8 PNGs)

- `models/armor/ifhyCobaltArmor_layer_1.png`, `ifhyCobaltArmor_layer_2.png`
- `models/armor/ifhyGraphiteArmor_layer_1.png`, `ifhyGraphiteArmor_layer_2.png`
- `models/armor/ifhyLinedArmor_layer_1.png`, `ifhyLinedArmor_layer_2.png`
- `models/armor/ifhyTempersteelArmor_layer_1.png`, `ifhyTempersteelArmor_layer_2.png`

---

## 5. Entity Textures to Create (4 PNGs)

- `entity/enderScuttler.png` (`EntityEnderScuttler`)
- `entity/voidShade.png` (`EntityVoidShade`)
- `entity/ifhyCinderSkeleton.png` (`EntityCinderSkeleton`)
- `entity/ifhyFrostWalkerZombie.png` (`EntityFrostWalkerZombie`)
