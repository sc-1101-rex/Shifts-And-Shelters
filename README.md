# Shifts & Shelters — Development Roadmap & Handoff (Minecraft 26.4 / Fabric)

## Architecture & Coding Conventions
- **Environment:** Minecraft `26.4` (Official Mojang Mappings), Java `25`, Fabric Loader / Fabric API, Windows + IntelliJ IDEA (`2026.2.0.1`).
- **Base Package:** `data.sc1101rex.shiftsandshelters`
- **Design Principles:** Clean Architecture (pure math/domain utilities separated from thin Facade Managers and 1-line Mixin adapters), Open/Closed Principle (enum-driven parameters, `BlockTags`, capability interfaces), Interface Segregation Principle (`block.behavior`), Allman braces, named constants (no magic numbers).
- **Portfolio Key Art Note:** Banner concept — Mountain-cliff house captured from the exact same camera spot across all four seasons + Minecraft-style 3D logo.

---

## Completed Milestones (Merged / Ready for `origin/main`)

### v0.1.0 — Core Calendar & Latitude Climate Engine (Milestones 1–5)
- **[Milestone 1] Project Setup & Architecture:** Fabric 26.4 workspace, pure math utilities (`SeasonMath`), state managers, and minimal Mixin adapters.
- **[Milestone 2] 112-Day Seasonal Calendar:** 4 seasons (`SPRING`, `SUMMER`, `FALL`, `WINTER`) × 2 phases (`EARLY`, `LATE`) × 14-day phases × 24,000 ticks/day (`2,688,000` ticks/year) synced via `ServerClockManagerMixin`.
- **[Milestone 3] Z-Axis Latitude & Axial Tilt Math:** Equator, Northern/Southern Hemispheres, and Polar bands with continuous temperature (°C) and humidity curves.
- **[Milestone 4] World Persistence:** `SeasonSavedData` (`SavedDataType` + `Codec`) ensuring world-isolated calendar state across save/reload.
- **[Milestone 5] Player Feedback & Admin Tooling:** Per-player action-bar climate HUD (`SeasonInfoDisplay`), `/season`, and `/seasondebug` commands.

### v0.2.0 — 2D Regional Storm System (Milestones 6–7)
- **[Milestone 6] 2D Regional Storm Cells & Vanilla Weather Hijack:**
    - `StormType` (`MARITIME`, `OROGRAPHIC`), `StormIntensity` (`CLEAR`, `DRIZZLE`, `RAIN`, `DOWNPOUR`), `StormCell` (`Builder` + `Codec`), and stateless `StormMath`.
    - `StormManager` with unloaded biome lookups (`ServerLevel#getUncachedBiome`), two-tier latitude humidity filtering, movement/mountain decay, `StormSavedData` persistence, and per-player `RAIN_LEVEL_CHANGE` + `THUNDER_LEVEL_CHANGE` packet sync.
- **[Milestone 7] Seasonal Storm Dynamics, `/stormdebug` & Downpour Atmosphere:**
    - Seasonal & phasal storm modifiers on `Season` + `SeasonPhase`, wired into `StormManager`.
    - `/stormdebug` command suite (`StormTypeArgument`, `StormIntensityArgument` registered in `BuiltInRegistries.COMMAND_ARGUMENT_TYPE`).
    - Client Downpour Fog: `AtmosphericFogEnvironmentMixin` applying a cubic visibility curve during rain/downpour cores.

### v0.3.0 — [Milestone 8] Season Specifics: Spring (Server-Sided)
- **Housekeeping & Refactor Pass:** Shortened core math/ticker names (`zToLat`, `tempAtLat`, `VanillaBlockTicker.tick`, `GeneralMath.dist` / `distSqr`), and began splitting `TemperatureMath` & `HumidityMath` out of `SeasonMath`.
- **`Soil` Block (`shiftsandshelters:soil`) & DataGen:** Registered in `ModBlocks` (`speedFactor(0.65F)`, `strength(0.5F)`), `BooleanProperty WET` + `IntegerProperty DISTANCE` (`1..7` tree-root connectivity from `BlockTags.LOGS`), and `ModModelProvider` DataGen (`soil_dry` / `soil_wet`).
- **ISP Capability Interfaces & `VanillaBlockTicker`:** `Dryable`, `Soakable`, `Meltable`, `Percolatable<T>`, `ModBlockTags` (`POTENTIAL_ECOSYSTEM`, `MELTABLE_SNOW`, `DRYABLE`, `SOAKABLE`), and balanced terrain loop hooked via `BlockBehaviourMixin` and `SnowLayerBlockMixin`.
- **Local Thaw Cooling (`TemperatureMath` & `WorldTemperatureManager`):**
    - Implemented logistic `TemperatureMath.thawCoolingInC(int wetSoilCount)` and radius-2 (`dx² + dz² <= 4`, `y` & `y - 1`) `Predicate<BlockState>` circle scanner in `GeneralMath`.
    - Built `WorldTemperatureManager.tempInCAt(ServerLevel, BlockPos)` (with `springThaw` fading out via `(1 - springProgress)` and short-circuiting outside `Season.SPRING`) + `tempInFAtPlayer(ServerPlayer)` presentation wrapper, wired into `SeasonInfoDisplay` and snowmelt.
- **Spring Afternoon Convective Showers (`StormManager`):**
    - Implemented `StormManager.seasonalSpawn(ServerLevel)` (gated to `Season.SPRING` and afternoon Overworld clock ticks `6000L`–`12000L` via `level.getOverworldClockTime() % 24000L`) delegating to `spawnSpringShowers(level, springProgress)`.
    - Configured `Season.SPRING` parameters (`6000L` -> `1200L` spawn interval via `Mth.lerp`, max `10` storms, `0.85` max intensity, `-0.10` spawn humidity / `45%`, `0.50` boost humidity / `75%`, `+0.15` intensity boost).

---

## Prospective Future Milestones (Milestone 9+)

- **[Milestone 9] Spring Client Polishing & Continued Spring Mechanics:**
    - Client-side morning mist (`AtmosphericFogEnvironmentMixin` sunrise humidity fog), Spring foliage/grass color tinting, custom `16x16` `soil_dry` / `soil_wet` textures, and squelchy muddy footsteps (`SoundType.MUD`) on wet soil/grass/dirt.
    - Accelerated crop germination/growth, active bee pollination, and craftable weather gear (Umbrella & Raincoat).
- **[Milestone 10] Housekeeping & Architecture Refactor Pass (Every 10th Milestone):**
    - Finish splitting `TemperatureMath` and `HumidityMath` cleanly out of `SeasonMath` (keeping `SeasonMath` strictly for calendar/orbital/latitude math).
    - Migrate remaining manual tag JSONs (`potential_ecosystem`, `meltable_snow`, `dryable`, `soakable`) into DataGen (`ModBlockTagProvider`).
    - Sweep magic numbers into named constants (`TICKS_PER_DAY`, `SPRING_SHOWER_START_TICK`, `SPRING_SHOWER_END_TICK`, etc.), apply consistent `final` modifier conventions, and prune unused helper overloads.
    - Expand `COOLING_BLOCKS` tag (water, snow, ice) and hook biome/elevation offsets + `LightLayer.BLOCK` radiative heat into `WorldTemperatureManager`.
- **[Milestone 11] v0.3.1 — Thermal & Weather System Refinement Pass (Bug Fixes & Features):**
    - **Bug Fix — Thawing-Only Gate:** Restrict `springThaw` cooling to actual snow/ice melt rather than rain-soaked soil (`dry soil -> wet soil`).
    - **Bug Fix — Storm Radius & Speed Multipliers:** Re-add `stormRadiusMultiplier` and `stormSpeedMultiplier` into the parameterized `StormManager.spawn(...)` pipeline.
    - **Feature — Diurnal (Day/Night) Temperature Fluctuations:** Add sinusoidal day/night temperature swing across the `24,000`-tick day cycle in `TemperatureMath`.
    - **Feature — Storm Evaporative Cooling:** Apply a slight temperature drop inside active `StormCell`s on `WorldTemperatureManager.tempInCAt`.
- **[Milestone 12–13] v0.4.0 — Summer: Heatwaves, Convective Storms & Droughts:**
    - High Summer temperatures, faster soil drying, arid drought spells, heat/hydration exhaustion without shade/water, deep-green Summer foliage, and slow-moving localized convective downpours.
- **[Milestone 14–15] v0.5.0 — Autumn: Harvest, Foliage Shift, Leaf Shedding & Early Frost:**
    - Progressive `EARLY` → `LATE` Autumn foliage/grass color transitions (golds, oranges, reds), pre-winter harvest window, brisk gusts, and early morning frost near `0°C`.
    - **Deciduous Leaf Cold Tolerance & Spring Regrowth:** Tiered `BlockTags` (`cold_hardy_leaves`, `temperate_leaves`, `warm_leaves`, `tropical_leaves` with `temperate` default for modded `BlockTags.LEAVES`) causing non-hardy leaves to shed when `tempInCAt` drops below species survival thresholds in Autumn/Winter, and regenerating on bare logs when temperatures warm back up in Spring.
- **[Milestone 16–17] v0.6.0 — Winter: Snowfall, Freezing & Hibernation:**
    - Freezing precipitation (`<= 0°C` in `LevelMixin#precipitationAt`), multi-layer snow accumulation & custom snow types (auto-compatible with `meltable_snow` / `Meltable`), water freezing, blizzards, crop dormancy, shelter insulation/warmth, and animal hibernation.
- **[Milestone 18] v0.7.0 — Forecasting & Meteorological Instrumentation:**
    - `StormMath#estimateArrivalTicks` vector projection, Meteorologist villager profession, and Barometer / Weather Vane blocks showing incoming storm type, direction, and arrival ETA.
- **[Milestone 19+] v1.0.0 & Post-Release:**
    - Server-side config file, full `en_us.json` localization, advancements, multiplayer profiling, and CurseForge/Modrinth release.
    - **Post-v1.0:** Tropical Spiral Storms / Cyclones / Typhoons (hemisphere-dependent Trade Wind / Westerly drift & eye-wall falloff) and lateral wind push on entities/players.
