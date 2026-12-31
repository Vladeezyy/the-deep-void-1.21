# The Deep Void — port log

Port of **The Deep Void v1.99.3.1** (Sombrius / TroupeMaster, MIT, made with MCreator) to NeoForge and Fabric.
Targets: Minecraft 1.21.1 first, then every 26.x release (26.1.x, 26.2, 26.3, 26.4).

## Sources

| What | Where |
| --- | --- |
| Forge 1.20.1, v1.99.3.1 (the content spec) | github.com/TroupeMaster/TheDeepVoid `f4d0bb06` (package `net.sombrius.thedeepvoid`) |
| NeoForge 1.20.6, v1.98.1 (the author's own Forge → NeoForge translation) | github.com/TroupeMaster/The-Deep-Void-NeoForge `af5f1e2` (package `net.mcreator.thedeepvoid`) |
| Forge 1.20.1, v1.98.1 (merge base) | TheDeepVoid `e21af988` |

## How the code was made

1. **Three-way merge** (`tools/merge_upstreams.py`): for every 1.99.3.1 file, base = Forge 1.98.1, ours = NeoForge 1.98.1,
   theirs = Forge 1.99.3.1 (imports normalised first, MCreator reorders them). Result: 2468 files taken from the NeoForge
   build unchanged, 184 merged cleanly, 159 conflicts and 305 files new in 1.99 taken from Forge 1.99.3.1
   (`tools/port-conflicts.txt`, `tools/port-forge-only.txt`).
2. **Mechanical conversion** (`tools/port_java.py`, idempotent): Forge → NeoForge APIs and NeoForge 1.20.6 → 1.21.1 APIs.
   Rules are taken from the 1697 file pairs that differ between Forge 1.98.1 and NeoForge 1.98.1, plus the 1.21 changes.
   `tools/port_armor.py` (armor materials), `tools/port_messages.py` (GUI packets).
3. Hand fixes for the rest (menus, recipes for JEI, registries, client extensions).

## Resources

`tools/convert_resources.py <upstream resources> src/main/resources` rebuilds `assets/` and `data/` from the 1.99.3.1
resources: 1.21 folder names (`loot_table`, `recipe`, `advancement`, `tags/item` …), `forge` tags → `c`,
`forge/biome_modifier` → `neoforge/biome_modifier`, recipe results (`item` → `id`), item predicates (`items`,
`predicates`), `enchant_with_levels` treasure → `options`, int/float providers without the `value` wrapper, trim material
overrides with namespaces. Hand-written 1.21 data lives in `tools/overlay/` and is copied on top.

## Deviations from 1.20.1 (why)

- **Enchantments are data** (1.21): the 14 enchantment classes became `data/the_deep_void/enchantment/*.json`.
  Supported items = the 1.20.1 category ∪ the `canApplyAtEnchantingTable` items (1.21 requires primary ⊆ supported);
  the enchanting table uses the latter (`primary_items`). Costs are the 1.20.1 defaults (min 1 + 10·level, max min + 5).
  Treasure / curse / tradeable / discoverable flags became vanilla enchantment tags; `checkCompatibility` lists became
  `exclusive_set` tags. Void Vision was neither discoverable nor allowed on books: it is in no tag (never offered by the
  table, loot or villagers), as in 1.20.1.
- **Mob types** (removed in 1.20.5): undead / arthropod mobs are in the `minecraft:undead` / `minecraft:arthropod` entity tags
  (`tools/mobtypes.json`, read from the 1.99 sources), which is what Smite / Bane of Arthropods / Healing use in 1.21.
- **Music discs** are 1.21 jukebox songs (`data/the_deep_void/jukebox_song`), same sound, length and comparator output.
- **Paintings** are 1.21 painting variants (data), sizes from the 1.20.1 registry.
- **Armor materials** are registered (1.20.5); durability moved to the item properties with the same numbers.
- **Arrow knockback**: 1.21 only takes knockback from the bow's enchantments; `PortUtil.setKnockback` + `AbstractArrowMixin`
  keep the per-projectile knockback of 1.20.1 with the 1.20.1 formula.
- **Item damage without a level** (`hurtAndBreak(…, RandomSource, …)`): `PortUtil.hurtAndBreak` uses the entity's level or
  the overworld; Unbreaking applies as in 1.20.1.
- **Effect start / end hooks**: 1.20.1 `addAttributeModifiers` → `onEffectStarted`; `removeAttributeModifiers` → called from
  `MobEffectEvent.Remove/Expired` (`PortEvents`), as MCreator does on NeoForge. 1.20.1 also ran the "expires" procedure when
  an effect was re-applied with a higher level; 1.21 does not.
- **Attribute modifiers** are identified by `the_deep_void:<the 1.20.1 UUID>`.
- **Item NBT** reads and writes use the `minecraft:custom_data` component (same keys).
- **Arm poses** of the guns: NeoForge 21.1 extends `HumanoidModel.ArmPose` from `META-INF/enumextensions.json` (`port/ArmPoses`).
- **Client extensions** (item renderers, effect icons, fluid textures) are registered by `RegisterClientExtensionsEvent`
  (`port/ClientExtensionsRegistration`), the 1.21 replacement of `initializeClient`.
- **Image buttons** of the 1.99 GUIs keep the 1.20 texture layout (`port/PortImageButton`), so the original textures work.
- **Food**: `meat()` is the `minecraft:meat` item tag in 1.21 (cooked flesh, disgusting meal, opened dead man's hand).
- Data that referenced an entity removed in 1.99 is skipped (the Mimicking Shadow biome modifier: the entity no longer exists).
- **Lakes of Liquid Void / Liquid Ichor** are placed 8 blocks back on x and z (centred on the spot the 1.20.1 placement
  picked). 1.20.5 lets a feature reach only the neighbouring chunks and the freeze check of water-tagged lakes reads further;
  unchanged, world generation crashed ("Requested chunk unavailable").
- Data left in the 1.99 sources for removed content is skipped: the Desolate Soil feature (code removed in 1.96.8) and the
  Mimicking Shadow spawns (entity removed in 1.99); 1.20.1 would not load a world with them either.

## Localization

- English text that 1.99.3.1 wrote straight into the code (armor and item tooltips, chat messages, JEI category names;
  40 classes) is `Component.translatable("text.the_deep_void.port.*")` now (`tools/localize_literals.py`), with the same
  English text in `en_us`.
- Translations live in `tools/lang/<language>.json` and `convert_resources.py` merges them over the upstream lang files:
  Russian and Simplified Chinese completed, Ukrainian (`uk_ua`), German (`de_de`), Spanish (`es_es`) and Brazilian
  Portuguese (`pt_br`) added. Every required language (en, ru, uk, de, es, pt_br) has all keys of `en_us`; the untranslatable
  ones carry the English text. Names that stay the
  same in every language (music disc titles, `Combo`, …) are listed in `tools/lang/untranslatable.txt`;
  `tools/lang_todo.py <language>` lists what is still untranslated.

## Performance: tick handlers (2026-10-30)

MCreator's per-tick procedures, measured with the bench scene (`tools/bench.sh`, `DevScene` + `PortBench`):
a survival player with 100 pigs without AI around, in the overworld, in the Forgotten Valley, and there with a stalker,
a watching stalker, an overseer and a void dweller behind the player. Every place gets 200-tick windows alternating
the **base line** (the same world with the mod's tick subscribers taken off the event bus) and the mod. The times are
those of all the listeners of the event (first to last listener), per tick. Mean of 4 windows per cell; the before
and after runs were alternated twice (`tools/bench_table.py`). Apple M4, JDK 21, dev client with the integrated server.

| Place | Measure | Base line | Before | After |
| --- | --- | ---: | ---: | ---: |
| Overworld | player tick, server, µs | 10 | 126 | 99 |
| Overworld | player tick, client, µs | 7 | 88 | 74 |
| Overworld | entity ticks (105 entities), server, µs | 10.9 | 36.1 | 8.7 |
| Overworld | level ticks, µs | 3.2 | 11.6 | 5.3 |
| Overworld | sync packets / s | 0 | 100 | 0 |
| Deep Void | player tick, server, µs | 14 | 232 | 199 |
| Deep Void | player tick, client, µs | 8 | 138 | 127 |
| Deep Void | entity ticks, server, µs | 11.7 | 58.4 | 12.6 |
| Deep Void | level ticks, µs | 3.8 | 28.3 | 6.5 |
| Deep Void | sync packets / s | 0 | 160 | 20 |
| Deep Void + stalkers, overseer | player tick, server, µs | 3 | 198 | 123 |
| Deep Void + stalkers, overseer | player tick, client, µs | 2 | 127 | 77 |
| Deep Void + stalkers, overseer | entity ticks, server, µs | 10.2 | 38.9 | 16.8 |
| Deep Void + stalkers, overseer | level ticks, µs | 2.5 | 19.6 | 4.8 |
| Deep Void + stalkers, overseer | sync packets / s | 0 | 140 | 20 |
| all three | MSPT, ms | 1.5–2.2 | 1.8–2.1 | 1.7–2.2 |
| all three | FPS | 302 / 611 / 480 | 329 / 595 / 464 | 294 / 592 / 461 |

- MSPT and FPS of one player in a dev world are within the noise (±0.5 ms, ±15 %); the handler times are what moved.
  The handler numbers are per player: a server with 10 players pays them 10 times, and before the fix every
  map-variable sync went to **every** player, every tick.
- The windows run 1–3 minutes after start, before the JIT has compiled handlers called 20 times a second; long play
  should be cheaper in both columns.
- **Fixes** (`c1b7802`, mechanical part `tools/port_perf.py`, idempotent):
  - `getEntitiesOfClass(Stalker/Overseer/…, box up to 250 blocks)` every tick, plus 20–40 small searches along the
    view ray → `PortEntities.find`: per-level list of the 10 entity classes those handlers look for, kept from
    `onTrackingStart` to `onTrackingEnd` (mixins on `ServerLevel/ClientLevel$EntityCallbacks`), the same set
    `getEntitiesOfClass` sees. The ray loops that only acted on one class ask for that class. The bench checks the list
    against `getEntitiesOfClass` on both sides in every place (`[bench] index … ok`).
  - Player variables (~80 fields + 4 item stacks as NBT) were synced after every change, up to 8 times a tick →
    `PortSync`: one packet at the end of the player's tick.
  - `hunterSpawnCooldown` and `undertakerSpawn` (read only on the server) were sent to all players every tick per
    level / per player → saved (`setDirty`), not sent.
  - `ResourceKey` / `TagKey` / `ResourceLocation` built from strings on every call → constants.
  - `PortUtil.enchantmentLevel` (armor checks, up to 9 a tick): no registry lookup and no `GetEnchantmentLevelEvent`
    for an empty slot, holders cached per registry.
  - `EntityAnimationFactory` ran ~110 `instanceof` on every entity of the world every tick → only the mod's classes.
- Left as in 1.20.1: what the remaining ~25 handlers cost (each a few µs of attribute, item and variable checks).

## NeoForge + Fabric (1.21.1, 2026-10-30)

`common` (the MCreator code, compiled against vanilla through NeoForm), `neoforge`, `fabric`; the build logic is in
`buildSrc` (MultiLoader layout). The split is repeatable from the NeoForge-only sources:
`tools/restore_common.sh` (the originals of `main`, minus the hand-ported files of `tools/manual-files.txt`) and then
`tools/port_multiloader.py` (idempotent).

- **Events**: NeoForge's event classes with NeoForge's names and methods in `port/bus`; the script points the imports
  there and generates `EventIndex` / `ClientEventIndex` from the `@SubscribeEvent` methods (a method or nested class with
  `Dist.CLIENT` is a client listener). NeoForge forwards its events (`TheDeepVoidNeoForge`, `...Client`); Fabric posts
  Fabric API events and mixins at the place NeoForge fires each event (`fabric/mixin`: damage after the invulnerability
  checks, death in `die`, fall, heal, effect removal / expiry, item use start / stop / finish, experience drop, mob
  target, dimension travel, block placement, XP change, entity tick, brewing).
- **NeoForge API** the code uses outside events, with NeoForge's names in `port/neo`: item handlers (`IItemHandler`,
  `ItemStackHandler`, `SlotItemHandler`, `InvWrapper`, `SidedInvWrapper`, `ComponentItemHandler`; `PortCaps` answers
  `getCapability(Capabilities.ItemHandler.*)`, NeoForge also registers them as real capabilities), `ModConfigSpec`
  (the same `config/Deep Void Config.toml` on both loaders), `IBrewingRecipe`, `DeferredSoundType`, `BaseFlowingFluid`,
  payloads (`IPayloadContext`, `PacketDistributor` → `Platform`), client item / effect extensions.
- **NeoForge-only overrides** (no `@Override` in common, NeoForge calls them): `onDestroyedByPlayer` and `onEntitySwing`
  (Fabric: mixins through `PortBlockHooks` / `PortItemHooks`), sky / clouds / weather of the dimension effects (Fabric:
  `LevelRenderer` mixin), `getFlammability` (Fabric: `FlammableBlockRegistry`), `canSustainPlant` (Fabric: the soils are
  in `minecraft:dirt`), `getEnchantPowerBonus` (Fabric: the ancient bookshelf is an enchantment power provider, worth 1
  as every bookshelf instead of 3). Without a Fabric counterpart: `canConnectRedstone`, `getBeaconColorMultiplier`,
  `getBlockPathType`, `canDrownInFluidType`, the stack-aware `getCraftingRemainingItem`.
- `@OnlyIn(Dist.CLIENT)` stays NeoForge's annotation and gets Fabric's `@Environment(EnvType.CLIENT)` next to it: both
  loaders strip those members on a dedicated server (MCreator code in them uses client classes). NeoForge types of
  NeoForge-only overrides (`TriState`, `FluidType`) are stubs in `common/src/stubs`; the Fabric jar ships them (the JVM
  resolves them when it verifies those methods).
- **Fabric data**: player variables and NeoForge's persistent data are data attachments (same ids); the NeoForge biome
  modifiers are read from the jar (`FabricBiomeModifiers`); NeoForge's `neoforge:poison` damage type and its tags ship
  with the Fabric jar.
- Fabric arm poses: no enum extension, so the guns use vanilla's ITEM pose and their transformer runs after
  `HumanoidModel.setupAnim`; GeckoLib wings go through GeckoLib's armor path (`prepForRender` with the buffer source).
- Tick handler cost after the split (bench scene, µs per player tick, server / client): NeoForge 101–107 / 56–57 in the
  overworld, 188–200 / 83–130 in the Deep Void, 119–161 / 61–77 with the stalkers; Fabric 55–60 / 76–79, 137 / 102,
  45–73 / 54–72 (the Fabric mixins post straight on the mod's bus). Sync packets 0–20 per second on both.
- Checked: dev server (both), production server (NeoForge 21.1.259 with the jar, Fabric `prodServer`), the dev scene
  (biomes, mobs) and the items scene (guns, armor models, wings) with matching screenshots on both loaders.

## Minecraft 1.21.11 (branch mc/1.21.11, 2026-10-30)

NeoForge 21.11.48, Fabric API 0.141.6, GeckoLib 5.4.5, JEI 27.54. Repeatable from the 1.21.1 sources:
`tools/port_1_21_11.sh` (restore the MCreator originals, multiloader split, the generic 1.21.11 rules of the Midnight
Lurker port, the Deep Void rules `tools/port_dv_1_21_11.py`, GeckoLib 5, render states, moved imports), then
`tools/port_resources_1_21_11.py` for assets and data. Both scripts are idempotent.

- **Items**: tool and armor materials are records (repair items as tags `the_deep_void:tool_materials/*`, armor
  layers as equipment assets from `tools/armor_assets.json`, textures in `textures/entity/equipment`); every item has an
  item model definition. MCreator's item properties (bows, states) are one range-select property
  `the_deep_void:procedure` (`port.PortItemProperties`), shields use `minecraft:using_item`; spawn eggs are two layers
  of an own template tinted with the 1.20.1 colors. Tooltips of blocks come through `port.PortBlockItem`. Crafting
  remainders are stack-based on both loaders. Enchantability 0 (three blades) means "no enchanting table" as before.
- **GeckoLib 5**: entities and renderers on render states; the seven guns share `port.GeoArmsItemRenderer` (the
  player's arms on the RightArm / LeftArm bones in first person, from an own baked player model) and come from the
  items' render providers (`geckolib:geckolib` special item model); the wings are GeckoLib armor (GeckoLib draws them
  on both loaders, no Fabric code any more).
- **Armor models** (hunter, vulture, plague doctor): built once per item instead of every frame; the render state poses
  them. Fabric: `ArmorRenderer` with `submitTransformCopyingModel`.
- **Sky and fog**: no `DimensionSpecialEffects`. The Deep Void and The Pit are data: `skybox: overworld` without sun,
  moon and stars (`mixins.SkyRendererMixin`), no clouds, a fixed midnight baked into the biome colors (1.21.1 darkened
  them by the time of day). MCreator's fog procedures set the terrain fog of the frame (`FogData`; the sky and clouds
  fade with it); fog shapes are gone (always spherical).
- **Renderers** with layers shown by procedures compute the conditions with the render state (`PortRender.LayerState`).
- **JEI**: the three display-only recipe types are synced to the client (NeoForge `OnDatapackSyncEvent.sendRecipes`,
  Fabric `RecipeSynchronization`) into `port.PortRecipeSync`; brewing recipes have ids.
- **Data**: biome visuals and sounds are environment attributes, carvers a list, the noise router has a preliminary
  surface level, recipes use id ingredients, trim patterns / materials as 1.21.5 (the materials come from the items'
  `provides_trim_material`, `port.PortTrimMaterials`), loot tables lost the air entries.
- **NeoForge 21.11** strips no `@OnlyIn` any more: all are gone (a load warning screen otherwise); client-only code that
  a dedicated server would verify (the tooltips' "client player" fallback) goes through `PortUtil.clientPlayer`. Item
  capabilities use the transfer API (vanilla container wrappers); player variables are saved under `data` in the
  attachment (1.21.1 worlds start with fresh player variables on NeoForge).
- **Fabric**: attribute modifiers of the items are added when the game applies them (tags and config are not ready at
  init); gun arm poses go through the humanoid render state (named after the item); block render layers come from a
  map the resource script builds from the models (Fabric reads no `render_type`).
- Checked: dev server (both), production server (Fabric `prodServer` with the jar), the dev scene (biomes, mobs) and the
  items scene (guns in third person, Blockbench armor, GeckoLib wings) on both loaders. Not checked yet: a NeoForge
  production server with the jar, the guns' first-person arms (the scene shows none on 1.21.1 either), MSPT / FPS.

## Minecraft 26.1.2 (branch mc/26.1.2, 2026-10-31)

NeoForge 26.1.2.125, Fabric API 0.155.3, GeckoLib 5.5.2 (Modrinth only, `com.geckolib`), JEI 29.53; the game is not
obfuscated: Java 25, Fabric Loom 1.18 (`net.fabricmc.fabric-loom`, access widener in the `official` namespace, the jar
task instead of remapJar). Repeatable from the originals: `tools/port_26_1.sh` (the 1.21.11 pipeline, then
`tools/port_26_1.py` of the Midnight Lurker port and `tools/port_dv_26_1.py`); data: `tools/port_resources_26_1.py`.

- Lakes: 26.1's lake feature moves its origin by −8 itself, the 1.21 placement did the same (twice reached chunks the
  generation cannot see: a crash); the placement offset is gone. Random patches are placement modifiers (count, random
  offset, the inner filter) as vanilla's patches.
- Block and fluid layers come from the textures (no render type maps); fluid textures are fluid models.
- Saved data files are `data/the_deep_void/<name>.dat` of the dimension; a 1.21 world's file is read once from where
  1.21 kept it (`TheDeepVoidModVariables.legacyData`). Not checked on an updated world.
- Trim materials come from the items' properties (`trimMaterial`), crafting remainders and recipe results are item
  stack templates, the JEI recipe serializers are records.
- Light: 26.1 gives a dimension its minimum light by `ambient_light_color` (the mod's: `#0a0a0a` as vanilla's
  overworld); night vision is grey in 26.1, so the Deep Void looks darker than on 1.21.11 with night vision (vanilla).
- Checked: dev server (both), production server (Fabric with the jar), the world scene and the items scene on both
  loaders. Not checked: a NeoForge production server, MSPT / FPS.

## Minecraft 26.2 (branch mc/26.2, 2026-10-31)

NeoForge 26.2.0.93, Fabric API 0.161.0, GeckoLib 5.5.6, JEI 30.48. Repeatable from the originals:
`tools/port_26_2.sh` (the 26.1.2 pipeline, then modding-kb's `tools/port_262.py` and `tools/port_dv_26_2.py`); data:
`tools/port_resources_26_2.py` after the 1.21.11 and 26.1 converters.

- The screen and the HUD live in `Minecraft.gui` (`gui.screen()`, `gui.hud`); the Fabric mixins target `Hud` and
  `ItemInHandRenderer.submitArmWithItem`; NeoForge's effect text is `extractInventoryText`.
- `net.minecraft.util.Tuple` is gone: the server work queue of `TheDeepVoidMod` has its own entry class.
- Emissive blocks: `emissiveRendering` takes the block state only.
- Lakes name what they may replace (`can_place_feature`, `can_replace_with_air_or_fluid`, `can_replace_with_barrier`,
  vanilla's rules); trees and the mod's fleshy formations put their `below_trunk_provider` instead of `dirt_provider`.
- Structure features (giant skulls and the like) are clipped one block inside the zone a feature may write to: 26.2
  logs the reads of the edge blocks' neighbours outside it.
- The bone pile deltas (see «Known, unchanged from 1.20.1») now also log "Detected unsafe terrain read" (hundreds
  while exploring): 26.2 logs the reads outside the write zone as well. Kept as in the original (smaller deltas would
  change how the biomes look).
- `neoforge.mods.toml` names the logo `iconFile` (`logoFile` is deprecated and shows a warning screen).
- Checked: dev server (both), production server (Fabric with the jar), the world scene and the items scene on both
  loaders, guns in first person (the scene shows the HUD there: a hidden HUD hides the hand as well). Not checked: a
  NeoForge production server, MSPT / FPS.

## Minecraft 26.3 (branch mc/26.3, 2026-10-31)

NeoForge 26.3.0.99, Fabric API 0.165.0, GeckoLib 5.5.7, JEI 31.17. Repeatable from the originals:
`tools/port_26_3.sh` (the 26.2 pipeline, then modding-kb's `tools/port_263_input.py` and `tools/port_dv_26_3.py`);
data: `tools/port_resources_26_3.py` (the Rats port's converter, checked against vanilla 26.2 → 26.3, plus the
mod's enchantments, the noise settings inside its dimensions, the processors inside its jigsaw pools and 1.20 loot
shorthands) after the earlier converters.

- Features are their own configuration in 26.3: the mod's features (an MCreator condition before a vanilla tree,
  blob, ore or the structure feature) are records around the vanilla feature, registered as feature types; the
  configured features are `worldgen/feature`.
- Brewing: the 30 MCreator brewing classes are 50 `minecraft:brewing` recipe files (the potion recipes once per
  bottle, as vanilla's); the brewing stand takes their inputs (needles, the fishy potion) by itself.
- Sulfur burns as before through its `cooking_fuel` component (`context_int_provider/cooking/time_sulfur.json`,
  3400 ticks, shorter in the fast furnaces as vanilla's coal) and composts through its `compostable` component.
- Tools are items with the tool properties (no axe, shovel or hoe classes); the smithing templates and the rot weapons
  check the item tags instead.
- Input is SDL: the key bindings without a default are `InputConstants.UNKNOWN` (0).
- Checked: dev server (both), production server (Fabric with the jar), the world scene, the mobs and the items scene
  (guns in first person, GeckoLib armor) on both loaders. The pipeline reproduces the code from the originals
  (`tools/restore_common.sh` now brings back the packages 26.3 removes).
- Brewing in the game (`-Pscene=brewing`): every brewing recipe of the mod in its own brewing stand with blaze powder,
  the bottles compared with the recipe outputs after the brew: 50 of 50 on both loaders.
- Production server NeoForge 26.3.0.99 (installer, the mod's jar and GeckoLib 5.5.7, `prodtest/serve.sh`): Done in
  1.9 s, a minute of ticks, no errors, no "Can't keep up".
- Tick cost (`tools/bench.sh 26.3`, the bench scene of the 1.21.1 measurement: base line = the mod's tick handlers off,
  mean of 2 windows of 200 ticks per cell; Apple M4, JDK 25, dev client):

| Place | Measure | NeoForge base | NeoForge mod | Fabric base | Fabric mod |
| --- | --- | ---: | ---: | ---: | ---: |
| Overworld | player tick, server / client, µs | 11 / 7 | 102 / 73 | 11 / 9 | 105 / 80 |
| Deep Void | player tick, server / client, µs | 8 / 5 | 135 / 109 | 8 / 7 | 121 / 94 |
| Deep Void + stalkers, overseer | player tick, server / client, µs | 3 / 2 | 79 / 69 | 2 / 2 | 119 / 98 |
| all three | entity ticks, server, µs | 3–5 | 5–9 | 3–6 | 5–11 |
| all three | level ticks, µs | 0.6–0.7 | 2.5–3.6 | 0.2–0.6 | 2.6–3.2 |
| all three | MSPT, ms | 1.6–2.1 | 1.7–2.0 | 1.5–1.9 | 1.7–2.0 |
| all three | FPS | 98 / 107 / 116 | 102 / 104 / 100 | 101 / 105 / 93 | 108 / 116 / 104 |

  The handlers cost what they cost on 1.21.1 after the fixes (player tick 99 / 199 / 123 µs there); MSPT and FPS are
  within the noise of the base line. The FPS is lower than on 1.21.1 for the base line as well (the 26.x renderer in
  the dev client). The bench sets the inactivity frame limit to "minimized": with the default (AFK) the game drops
  to 30 FPS a minute after the last input. Not checked: a world played with several players.

## Minecraft 26.4 (branch mc/26.4, 2026-12-25)

NeoForge 26.4.1.5-beta, Fabric API 0.170.1+26.4.1, GeckoLib 5.6, JEI 32.5; compiled against 26.4.1. Made from mc/26.3:
`tools/port_26_4.py`, `tools/port_dv_26_4.py` (repeatable), the rest by hand.

- **Biomes.** Vanilla's `multi_noise` refuses climate ranges that overlap ("Entries 0 and 1 overlap in all noise
  parameters"), and nearly all 16 biomes of the Deep Void do. `port/PortBiomeSource` (`the_deep_void:overlapping_multi_noise`)
  reads the same list without the check and leaves the lookup to vanilla's source. Different offsets would have been
  data only, but they put the biomes in an order: the grim canopy and the watching undergrowth differ in one bound.
- **Rock.** The noise settings have no `default_block`: deepslate is the last rule of the material rule of both dimensions.
- Same seed (264), 26.3 against 26.4, server self-test: 232654 blocks and 62258 air in 3 x 3 chunks of the Deep Void,
  231526 and 56517 in the Pit on both versions; 15 of 16 biomes in 6 x 6 km with the same shares (the ties between
  overlapping biomes depend on the sampling order, now as before: up to 10 of 147456 samples differ).
- `minecraft:intentionally_empty` is gone from the sound registry (a lookup by name gives null, a biome with it does not
  load): the silent mobs return no sound, the three silent biomes have an empty `background_music` and `music_volume` 0
  as vanilla's pale garden. Every other vanilla sound id in the code (284) is still there.
- Fluids: one fluid for the source and the flowing states, no fluid types; `flowing_liquid_void` and
  `flowing_liquid_ichor` are aliases for older worlds. On Fabric items float in them through `ItemEntityMixin`
  (`isInWater()` is only minecraft:water now).
- Block sounds are data (`block_sound_set`), so are the dispensers (`dispense_behavior`, a component of the item).
- `LivingEntity.applyItemBlocking` returns an `Optional`: the shield event mixin on Fabric.
- The scenes: `tools/scenetest.sh` fails now if a check of the scene failed.
- Checked on 26.4.1, both loaders: the server self-test on a new world and after a restart, the scenes `world`, `regress`
  (with new checks: dispensers, items and fog in the fluids), `items`, `brewing` (50 of 50), `keys` (12), `orb`. The
  world screenshots match 26.3's on the same seed, except the disc below the horizon: vanilla draws it in the fog color now.
  On 26.4 (NeoForge 26.4.0.34-beta; Fabric API 0.169.4+26.4): the server self-test. Not checked: production servers, several players.
- Tick cost, 26.3 and 26.4 measured on the same day (`tools/bench.sh`, mod's handlers off / on, mean of 2 windows; Apple M4, dev
  client, other builds running on the machine):

| Loader, place | MSPT 26.3 | MSPT 26.4 | player tick server, µs 26.3 → 26.4 | client, µs 26.3 → 26.4 |
| --- | ---: | ---: | ---: | ---: |
| NeoForge, overworld | 2.19 / 2.25 | 2.31 / 2.57 | 115 → 88 | 93 → 128 |
| NeoForge, Deep Void | 1.90 / 2.06 | 1.91 / 1.97 | 119 → 79 | 76 → 147 |
| NeoForge, Deep Void + mobs | 2.00 / 2.08 | 1.92 / 1.91 | 111 → 57 | 73 → 87 |
| Fabric, overworld | 2.28 / 2.42 | 2.52 / 2.58 | 112 → 100 | 68 → 81 |
| Fabric, Deep Void | 1.78 / 2.05 | 2.01 / 2.22 | 129 → 113 | 79 → 161 |
| Fabric, Deep Void + mobs | 1.92 / 2.23 | 2.66 / 2.70 | 136 → 106 | 73 → 130 |

  The server side did not get slower. On the client every handler costs more by about the same factor, the same code on the
  server thread does not; probably the render thread, which 26.4 holds at 120 FPS (26.3 ran at 85–155), not proven.
  FPS: 120 with and without the mod on 26.4.

## Player reports

- **2026-11-13, CurseForge: no cult temple at 0 -64 0, no Weaver of Souls sepulcher** (1.99.3.1.1–1.99.3.1.3, every
  version, both loaders; the pit in the Pit was missing too). MCreator's world load trigger
  (`CultTemplePlacementProcedure.onWorldLoad`, `LevelEvent.Load`: the temple in the overworld, the sepulcher at
  -40 1 -40 in the Deep Void, the pit at 0 0 0 in the Pit, once per world through the map variables) names the event
  type fully qualified; `tools/port_multiloader.py` took `net.sombrius.thedeepvoid.port.bus.LevelEvent.Load` for a loader
  event and left it out of `EventIndex`, so nothing called it (the 26.x pipelines also hid the "not indexed" line). The
  generator strips the `port.bus` prefix now; `tools/check_index.py` (CI) fails on any `@SubscribeEvent` method that is
  not on the mod's bus. Worlds made with the broken versions never set the flags, so they get the structures on their
  next start.
- Test: `RESTART=1 LOADER=neoforge|fabric sh tools/servertest.sh`. The dev server compares every non-air block of the
  three templates with the world (`port/PortServerTest`, `-Pservertest`), marks one block of each, starts again on the
  same world and checks the marks are still there (placed once). Before the fix: 6 of 2974, 0 of 11838, 0 of 101516
  blocks, flags false; after: 2973 of 2974, 11837 of 11838, 101507 of 101516 (the block the procedure clears, a few
  pit blocks that settle), flags true, marks kept on the restart; both loaders. The first start of a new world takes
  ~15 s longer (the pit is 88 × 107 × 133 blocks), once, as in 1.20.1.

- **2026-11-16, issue #3: entering or leaving the Deep Void showed the End Poem** (1.99.3.1.1–1.99.3.1.4, every
  version, both loaders). MCreator's 1.20 dimension teleport (13 places: falling into the void, the void pendant and
  mirror, the return portal, the abductor, the join and respawn handlers) sends `WIN_GAME 0` before
  `ServerPlayer.teleportTo`. In 1.20 that value only opened a loading screen; since 1.21 every `WIN_GAME` opens the End
  Poem (`WinScreen`). A plain client replaces it with the level loading screen in the same frame, so it flashes at
  most; with mods that skip the loading screen the whole poem plays. The packet is gone (`tools/port_multiloader.py`
  drops the line from the original's code): `teleportTo` already moves the client to the new dimension.
- **2026-11-16, issue #2: the mod's armor trims drew the missing texture** (1.99.3.1.1–1.99.3.1.4, 1.21.11 and 26.x,
  both loaders). 1.21.4 looks for the trim textures in `textures/trims/entity/humanoid[_leggings]/<pattern>`; the
  pipeline left the four patterns in `textures/trims/models/armor/<pattern>[_leggings]` and the `armor_trims` atlas
  listed the old paths, so every Deep Void pattern and every trim in a Deep Void material was purple and black.
  `tools/port_resources_1_21_11.py` moves the textures and writes the atlas: every pattern (vanilla up to bolt and the
  mod's) with the mod's materials, the mod's patterns with the vanilla materials (resin and the darker ones too).
  26.3 has no trim atlas (the palettes apply on the fly), and the palettes stayed under
  `assets/minecraft/textures/palettes/trim` while `palette_id` names `the_deep_void:trim/<material>`:
  `tools/port_resources_26_3.py` moves each palette to the namespace of its `palette_id`, and gives each pattern
  texture the `.png.mcmeta` vanilla patterns have (`"palette": {"base_palette": "minecraft:trim_base"}`): without it a
  pattern draws its raw greys in every material.
- Test: `LOADER=neoforge|fabric tools/scenetest.sh -Pscene=regress`. The player falls into the void and goes back
  with the void pendant; the scene counts the `WIN_GAME` packets reaching the client (a Netty handler ahead of the
  client's packet listener: the screen alone shows nothing in a plain client) and the End Poem screen. Then eight
  armor pieces go through the smithing recipe (the mod's patterns with the mod's materials, vanilla coast, flow and
  bolt with the mod's materials, the gore pattern with gold), and each trim the client draws is checked against the
  missing texture (the pattern texture and the palette resources on 26.3), screenshots `scene_trims_1.png` and `scene_trims_2.png`.
  After the fix: all 19 checks OK on both loaders, the colors as on 1.21.1 (a first run without the `.png.mcmeta` passed
  the resource checks with grey trims: the scene checks the palette metadata now).

- **2026-11-20, issue #4: the mod's shields did not raise** (1.99.3.1.1–1.99.3.1.5, 1.21.11 and 26.x, both loaders:
  Lavendite Shield, Eye Shield, Devourer Shield, Voidrium Bulwark). Since 1.21.5 `ShieldItem` no longer blocks by
  itself: blocking is the `blocks_attacks` component, which vanilla gives `Items.SHIELD`. `Registrar.shieldProps()` has
  the vanilla shield's component (90°, 0.25 s, damage 3 + 1 per point), off hand equippable and break sound;
  `tools/port_dv_1_21_11.py` gives it to every `ShieldItem`. The block abilities (`LivingShieldBlockEvent`) run again.
- **2026-11-20, a code audit after #4** (subagents read the port against the vanilla and loader sources; every point
  checked by hand and by the regress scene):
  - `port.bus.ModBus` ran every listener of a canceled event; Forge 1.20.1 and NeoForge skip the rest (MCreator's
    `@SubscribeEvent` has `receiveCanceled = false`): it stops at the cancel now (every version, both loaders).
  - `ItemFishedEvent` was not cancelable: fishing in the Deep Void gave the vanilla catch on top of the mod's (every
    version, both loaders). NeoForge cancels the event, Fabric empties the hook's catch.
  - Peril, Misanthropy, Heresy, Eldritch Maw, the double barrel shotgun and Apostasy had no particle texture.
  - 1.21.5: `ItemStack.inventoryTick` calls the item on the server only, but the MCreator procedures ran on both sides
    and the client's copy moved its own player: Fly Wings and Soul Wings did not fly, the Tombstone's jump, the Claw
    Scythe's dash and the Stinger's stop did nothing. `port.PortClientItemTick` ticks the local player's items on the
    client (`PortItemHooks.ClientInventoryTick`, `items5` in `tools/port_dv_1_21_11.py`), as 1.21.1 did.
  - NeoForge 21.11+: `IItemExtension#onEntitySwing` has the hand; the items override 21.1's two-argument hook, which is
    gone: the swing abilities (the three Licker Hooks, Executioner Sword, Grim and Void Sickle, Reaping Hook, Peril,
    Void Matter Greatsword, Bloodthirsty Claws) did nothing on NeoForge. They have the three-argument overload now.
  - 1.21.11: `UseAnim.SPEAR` (the trident's raised arm in 1.21.1) became the kinetic spear: Rotten Dart and Call Upon
    the Hive use `TRIDENT`.
  - 1.21.2: drinks sounded like food (the sound is the consumable component's): Bottle of Ambrosia, Fishy Potion,
    Garum and Grimberry Juice have `Consumables.defaultDrink()`.
- Test: `LOADER=neoforge|fabric tools/scenetest.sh -Pscene=regress`, now with the shields (each raised from the off
  hand with the use key held, a zombie in front hits the player: before the fix 0 of 4 raised on 26.2, after it 4 of
  4 block on every version and both loaders, the Lavendite Shield and the Voidrium Bulwark hurt the attacker), the
  fishing cancel in the Deep Void, the scythe reach modifier on the stack, Fly Wings flight (the player rises 12 blocks in 20 ticks), the swing
  overload, the drink component and the trident pose. The scene's timeline follows the integrated server's ticks: with two clients
  at once the server ran ~300 ticks behind and the void pendant check failed.

- Issue #6, 1.99.3.1.10 (all versions), **a deliberate change from the original**: a Soul Orb carried to its pillar
  broke on every attack on the player, even one blocked by a shield or ignored by the hurt cooldown. The original
  (1.20.1 `LivingAttackEvent`, NeoForge 1.21.1 `LivingIncomingDamageEvent`) checks in the attack event, which fires
  before both; in the Weaver of Souls fight the orb broke right after pickup. Now `LightAttackedProcedure.onEntityDamaged`
  breaks orbs within 4 blocks only when a hit from an entity reaches the player's health, on the port bus's new
  `LivingDamageEvent.Post` (NeoForge: its own event; Fabric: `CombatTrackerMixin`, `CombatTracker.recordDamage`, which
  `LivingEntity` and `Player.actuallyHurt` call with the health damage, never 0). Test: `-Pscene=regress`, three
  checks with an orb riding the player: a hit into a raised shield and one in the hurt cooldown keep it, a hit that
  hurts breaks it.

- Issue #8, 1.99.3.1.11 (all versions): the Mask of the Harvest of the Damned and the Soul Wings broke on the first
  hit. Two causes. (1) All versions: durability 0 meant "not damageable" in 1.20.1 (`maxDamage > 0`), the original
  writes it for the Soul Wings, the Sentient armor, the Tombstone, the Coffin; since 1.20.5 a `max_damage` component
  of 0 breaks the item on its first damage. `port/PortDurability` removes `max_damage` from every item of the mod
  whose default is 0 or less (once, in the default components event; on 26.x the patch reads the value itself:
  NeoForge binds the components after the event, `item.components()` there throws "Components not bound yet"). (2) 1.21.11+: `Item.Properties.humanoidArmor()`
  sets the durability from the material and replaces the one set before; `armor()` in `tools/port_dv_1_21_11.py`
  looked for the factor as `getDurability(N)`, the 1.21.1 split has it as a number on the pieces (`.durability(880)`),
  so ten armor sets got material durability 0 (Harvester and Weaver masks, Weaver robe, leggings, boots, All-Seeing,
  Rotten Bone, Grim Rotten Bone, Dark Steel Bismuth Netherite, Sentient). The rule now derives the factor from the
  pieces (880 / 11 = 80). Also 1.21.1: the Fly Wings had no durability at all (`tools/port_armor.py` put it on piece
  classes only; the wings take the type from the registry), now 592 as in 1.20.1. Test: the server self-test writes
  every item's max damage to `durability.txt`, `tools/servertest.sh` compares the damageable ones with
  `tools/durability-expected.txt` (from the original's source, `tools/durability_expected.py`): 198 items equal.

- Issue #6 again, 1.99.3.1.11 (1.21.11 and 26.x): a picked up Soul Orb vanished after a few blocks. Since 1.21.11
  `Entity.startRiding` on the server refuses any vehicle whose type is not saved (`EntityType.canSerialize()`, false
  for players), even with `force`; the client seated the orb, the server left it where it was, and it disappeared from
  the player's view once out of tracking range. `mixins/EntityOrbRidesPlayerMixin` lets a Soul Orb ride a player, as in
  the original. 1.21.1 has no such check. Test: `-Pscene=orb` (pick up, walk an L-shaped corridor, the orb rides the
  player on both sides) and a check in `-Pscene=regress`.
  The roof entrance of the Weaver of Souls' sepulcher is the original's: the structure file is byte-identical and the
  original opens no exit after the fight.

- **Release jars and 26.3 worlds** (1.99.3.1.11): the NeoForge jar starts on real servers with 26.4.0.34-beta and 26.4.1.5-beta,
  the Fabric jar on a production server with Fabric API 0.170.1. A 26.3 world keeps its seed and dimensions on both
  loaders, and so does a world with the dimensions saved in `world_gen_settings.dat` (as "Re-Create World" does; made by
  editing the file): both loaders skip the old entry (`LenientUnboundedMapCodec`, `FailSoftMapCodec`, one ERROR line per
  dimension) and take the dimension from the mod.

- CurseForge comment (Rubrene), 1.99.3.1.12 (all versions), a deliberate change from the original: in first person Heresy,
  Spite, Eldritch Maw, Misanthropy and Apostasy draw both of the player's arms in the gun's model, and vanilla drew the
  off hand with its item next to them, a third arm. `mixins/OffhandBehindGunMixin` skips the off hand while the gun is the
  drawn main hand item (`port/TwoHandedGuns`), so it comes back when the gun is lowered. Only the drawing changes: the item
  in the off hand works as before, third person is untouched. Peril is held in one hand (its second arm is moved behind the
  camera, and Akimbo puts the second Peril in the off hand), so the off hand stays. Test: `-Pscene=offhand`.

- Guns, 1.99.3.1.12 (1.21.11 and 26.x): the shooting and reloading animations in first person were broken by GeckoLib 5, whose
  controllers without transition ticks (only the seven gun items have them) do not stop as in GeckoLib 4. On 1.21.11, 26.2 and
  26.3 the stopped idle loop started over and won over them (Peril's cylinder opened, the gun and the arm stood still). On
  26.1.2 a gun froze after its first animation in the model's rest pose, both arms in front of the camera: 5.4.5 and 5.5.2 stop
  reporting an animation as finished once it has run to its end. On every version, 26.4 too, the bones are released one frame
  before idle starts. `GeoAnims.Controller.checkControllerState` stops at once and holds the last pose of a finished animation.
  Test: `-Pscene=offhand`, the `peril_*` shots.

## Known, unchanged from 1.20.1

- Rotten bone pile deltas (vanilla `delta_feature`, size up to 16 + rim up to 8) can reach past the chunks a feature may
  write to; the game drops those few blocks and logs "Detected setBlock in a far chunk". 1.20.1 did exactly the same.
  26.3 and 26.4 also log `Detected unsafe terrain read during worldgen` (ERROR) when the same deltas read a block there: six
  features of the mod (rotten and mossy bone piles, bone floor, pustulent flesh, befouled marsh liquid void, ash pillars),
  the same parameters as the original, the same data on both versions; no vanilla feature in these logs. In the world
  scene 1120 lines on 26.3 (NeoForge), 1155 on 26.4 NeoForge, 1158 on 26.4 Fabric. A read changes nothing: the delta may only be cut at the edge.
