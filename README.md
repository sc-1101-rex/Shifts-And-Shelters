# Shifts & Shelters — Development Roadmap & Handoff (Minecraft 26.4 / Fabric)

## Architecture & Coding Conventions
- **Environment:** Minecraft `26.4` (Official Mojang Mappings), Java `25`, Fabric Loader / Fabric API, Windows + IntelliJ IDEA (`2026.2.0.1`).
- **Base Package:** `data.sc1101rex.shiftsandshelters`
- **Design Principles:** Clean Architecture (pure math/domain utilities separated from thin Mixin adapters), Open/Closed Principle (enum-driven parameters, BlockTags, capability interfaces), Interface Segregation Principle (`block.behavior`), Allman braces, named constants (no magic numbers).

---

## Completed Milestones (Merged on `origin/main`)

### v0.1.0 — Core Calendar & Latitude Climate Engine (Milestones 1–5)
- **[Milestone 1] Project Setup & Architecture:** Fabric 26.4 workspace, pure math utilities (`SeasonMath`), state managers, and minimal Mixin adapters.
- **[Milestone 2] 112-Day Seasonal Calendar:** 4 seasons (`SPRING`, `SUMMER`, `FALL`, `WINTER`) × 2 phases (`EARLY`, `LATE`) × 14-day phases × 24,000 ticks/day (`2,688,000` ticks/year) synced via `ServerClockManagerMixin`.
- **[Milestone 3] Z-Axis Latitude & Axial Tilt Math:** Equator, Northern/Southern Hemispheres, and Polar bands with continuous temperature (°C) and humidity curves.
- **[Milestone 4] World Persistence:** `SeasonSavedData` (`SavedDataType` + `Codec`) ensuring world-isolated calendar state across save/reload.
- **[Milestone 5] Player Feedback & Admin Tooling:** Per-player action-bar climate HUD (`SeasonInfoDisplay`), `/season`, and `/seasondebug` commands.

### v0.2.0 — 2D Regional Storm System (Milestones 6–7)
- **[Milestone 6] 2D Regional Storm Cells & Vanilla Weather Hijack:**
    - `Type` (`MARITIME`, `OROGRAPHIC`), `Intensity` (`CLEAR`, `DRIZZLE`, `RAIN`, `DOWNPOUR`), `Storm` (`Builder` + `Codec`), and stateless `StormMath`.
    - `WorldStormManager` with unloaded biome lookups (`ServerLevel#getUncachedBiome`), two-tier latitude humidity filtering (`IDEAL_HUMIDITY_THRESHOLD` & `BOOSTER_HUMIDITY_THRESHOLD`), movement/mountain decay, `StormSavedData` persistence, and per-player `RAIN_LEVEL_CHANGE` + `THUNDER_LEVEL_CHANGE` packet sync.
- **[Milestone 7] Seasonal Storm Dynamics, `/stormdebug` & Downpour Atmosphere:**
    - **Seasonal & Phasal Storm Modifiers:** Added `stormRadiusMultiplier`, `stormSpeedMultiplier`, and `stormIdealHumidityVariance` to `Season` + `Phase`, wired into `WorldStormManager#spawnStormCell`.
    - **`/stormdebug` Command Suite:** Built reusable 26.4 `SerializableArgument` types (`StormTypeArgument`, `StormIntensityArgument` registered in `BuiltInRegistries.COMMAND_ARGUMENT_TYPE`) powering `/stormdebug list`, `/stormdebug spawn <type> <intensity>`, and `/stormdebug clear`.
    - **Client Downpour Fog:** `AtmosphericFogEnvironmentMixin` (`@Mixin(AtmosphericFogEnvironment.class)`) applying a cubic (`Math.pow(normalizedIntensity, 3)`) visibility curve during rain/downpour cores.

---

## Current Work: v0.3.0 — [Milestone 8] Season Specifics: Spring (Server-Sided)

### Completed in Milestone 8
1. **`Soil` Block (`shiftsandshelters:soil`) & DataGen:**
    - Registered in `ModBlocks` (`speedFactor(0.65F)`, `strength(0.5F)`, Soul-Sand-like slowdown without sinking or darkening) and added to `CreativeModeTabs.NATURAL_BLOCKS`.
    - Implemented `BooleanProperty WET` (`wet=false` dry / `wet=true` wet) and `IntegerProperty DISTANCE` (`1..7` tree-root connectivity from `BlockTags.LOGS`, modeled after vanilla `LeavesBlock` via `updateDistance`, `updateShape`, `tick`, and `getStateForPlacement`).
    - Wired `ModModelProvider` (`runDatagen` with `modId = "shiftsandshelters"`) generating `blockstates/soil.json`, `soil_dry.json` / `soil_wet.json` (using temporary `Blocks.COARSE_DIRT` / `Blocks.MUD` textures until custom `16x16` art is made), and `items/soil.json`.
2. **ISP Capability Interfaces (`data.sc1101rex.shiftsandshelters.block.behavior`) & Adapters:**
    - Implemented `Dryable`, `Soakable`, `Meltable` (with `meltLayer` + `GameEvent.BLOCK_CHANGE` / `BLOCK_DESTROY`), and `Percolatable<T>` (`BooleanPercolatable`, `IntegerPercolatable`, `Direction[]` neighbor filtering).
    - `SoilBlock` implements `Dryable, Soakable, BooleanPercolatable`.
3. **Vanilla Block Hooks (`ModBlockTags`, `VanillaBlockTicker`, Mixins):**
    - Created `ModBlockTags` (`POTENTIAL_ECOSYSTEM`, `MELTABLE_SNOW`, `DRYABLE`, `SOAKABLE`).
    - Built `VanillaBlockTicker` with `VANILLA_DRYABLE`, `VANILLA_SOAKABLE`, and `VANILLA_MELTABLE` adapters, hooked into `BlockBehaviourMixin` (`isRandomlyTicking` + `randomTick`) and `SnowLayerBlockMixin` (`randomTick` canceling vanilla light-based melting).
    - Balanced terrain loop: melting snow soaks blocks underneath; rooted `POTENTIAL_ECOSYSTEM` (`distance < 7`) becomes `Soil` (`WET = true`), unrooted `GRASS_BLOCK` stays turf-stabilized, unrooted bare `DIRT` has a low chance to become `Blocks.MUD`, and exposed `Blocks.MUD` dries back into `Blocks.DIRT`.

### Immediate Next Steps to Finish Milestone 8
1. **Local Cooling Around Thawing/Wet Soil (`WorldTemperatureManager`):**
    - Add `SeasonMath.computeThawingCooling(int wetSoilCount)` (pure math) and `WorldTemperatureManager.getCelsiusTemperatureAt(ServerLevel level, BlockPos pos)` counting nearby wet `Soil` blocks in a `3×2×3` box.
    - Route both `SeasonInfoDisplay` (HUD) and `RandomTickDispatcher#meltThisBlock` through `WorldTemperatureManager` so wet/thawing soil slightly cools the local air and naturally slows runaway snowmelt.
2. **Afternoon Frontal Showers:**
    - Add short, brisk afternoon `RAIN` cells in `WorldStormManager` during `SeasonEnum.SPRING` to soak exposed `SOAKABLE` blocks across the landscape.

---

## Prospective Future Milestones (Milestone 9+)

- **[Milestone 9] Spring Client Polishing & Continued Spring Mechanics:**
    - Client-side morning mist (`AtmosphericFogEnvironmentMixin` sunrise humidity fog), Spring foliage/grass color tinting, custom `soil_dry` / `soil_wet` textures, and squelchy muddy footsteps (`SoundType.MUD`) on wet soil/grass/dirt.
    - Accelerated crop germination/growth, active bee pollination, and craftable weather gear (Umbrella & Raincoat).
- **[Milestone 10] Housekeeping & Architecture Refactor Pass (Every 10th Milestone):**
    - Split `TemperatureMath` and `HumidityMath` out of `SeasonMath` (keeping `SeasonMath` strictly for calendar/orbital/latitude math).
    - Migrate remaining manual tag JSONs (`potential_ecosystem`, `meltable_snow`, `dryable`, `soakable`) into DataGen (`ModBlockTagProvider`).
    - Sweep magic numbers into named constants and prune unused helper overloads.
    - Expand `COOLING_BLOCKS` tag (water, snow, ice) and hook biome/elevation offsets + `LightLayer.BLOCK` radiative heat into `WorldTemperatureManager` (so Ice Spikes stay frozen and torches/campfires melt snow via thermal heat rather than light level).
- **[Milestone 11–12] v0.4.0 — Summer: Heatwaves, Convective Storms & Droughts:**
    - High Summer temperatures, faster soil drying, arid drought spells, heat/hydration exhaustion without shade/water, deep-green Summer foliage, and slow-moving localized convective downpours.
- **[Milestone 13–14] v0.5.0 — Autumn: Harvest, Foliage Shift & Early Frost:**
    - Progressive `EARLY` → `LATE` Autumn foliage/grass color transitions (golds, oranges, reds), pre-winter harvest window, brisk gusts, and early morning frost near `0°C`.
- **[Milestone 15–16] v0.6.0 — Winter: Snowfall, Freezing & Hibernation:**
    - Freezing precipitation (`<= 0°C` in `LevelMixin#precipitationAt`), multi-layer snow accumulation & custom snow types (auto-compatible with `meltable_snow` / `Meltable`), water freezing, blizzards, crop dormancy, shelter insulation/warmth, and animal hibernation.
- **[Milestone 17] v0.7.0 — Forecasting & Meteorological Instrumentation:**
    - `StormMath#estimateArrivalTicks` vector projection, Meteorologist villager profession, and Barometer / Weather Vane blocks showing incoming storm type, direction, and arrival ETA.
- **[Milestone 18+] v1.0.0 & Post-Release:**
    - Server-side config file, full `en_us.json` localization, advancements, multiplayer profiling, and CurseForge/Modrinth release.
    - **Post-v1.0:** Tropical Spiral Storms / Cyclones / Typhoons (hemisphere-dependent Trade Wind / Westerly drift & eye-wall falloff) and lateral wind push on entities/players.

## License

This template is available under the CC0 license. Feel free to learn from it and incorporate it in your own projects.
