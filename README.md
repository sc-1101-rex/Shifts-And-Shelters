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

### v0.3.0 — Season Specifics: Spring
- **[Milestone 8] Season Specifics: Spring (Server-Sided):**
  - **Housekeeping & Refactor Pass:** Shortened core math/ticker names (`zToLat`, `tempAtLat`, `VanillaBlockTicker.tick`, `GeneralMath.dist` / `distSqr`), and began splitting `TemperatureMath` & `HumidityMath` out of `SeasonMath`.
  - **`Soil` Block (`shiftsandshelters:soil`) & DataGen:** Registered in `ModBlocks` (`speedFactor(0.65F)`, `strength(0.5F)`), `BooleanProperty WET` + `IntegerProperty DISTANCE` (`1..7` tree-root connectivity from `BlockTags.LOGS`), and `ModModelProvider` DataGen (`soil_dry` / `soil_wet`).
  - **ISP Capability Interfaces & `VanillaBlockTicker`:** `Dryable`, `Soakable`, `Meltable`, `Percolatable<T>`, `ModBlockTags` (`POTENTIAL_ECOSYSTEM`, `MELTABLE_SNOW`, `DRYABLE`, `SOAKABLE`), and balanced terrain loop hooked via `BlockBehaviourMixin` and `SnowLayerBlockMixin`.
  - **Local Thaw Cooling (`TemperatureMath` & `WorldTemperatureManager`):** Implemented logistic `TemperatureMath.thawCoolingInC(int wetSoilCount)` and radius-2 (`dx² + dz² <= 4`, `y` & `y - 1`) `Predicate<BlockState>` circle scanner in `GeneralMath`; built `WorldTemperatureManager.tempInCAt(ServerLevel, BlockPos)` + `tempInFAtPlayer(ServerPlayer)` presentation wrapper, wired into `SeasonInfoDisplay` and snowmelt.
  - **Spring Afternoon Convective Showers (`StormManager` & `Storm.Type.SHOWER`):** Added `Storm.Type.SHOWER` (`250.0D`–`400.0D` block radius, `3.5D` mountain decay multiplier), implemented `StormManager.seasonalSpawn(ServerLevel)` (`Season.SPRING`, `6000L`–`12000L` Overworld clock ticks, quantized `600L` interval snapping `6000L` → `1200L`), and synced `/season advance` through `ServerClockManager`.
- **[Milestone 9] Season Specifics: Spring (Client-Sided):**
  - **Morning Mist (`AtmosphericFogEnvironmentMixin`):** Humidity-driven misty fog at early morning sunrise during `Early Spring`, fading smoothly to zero as `Early Spring` progresses.
  - **Soil Block Textures:** Connected textures for dry and wet `Soil` blocks (`soil_dry` / `soil_wet`, may continue evolving across later milestones).
  - **Stepping on Soakables:** Water/mud-like stepping sounds (`SoundType.MUD` / splash audio) when walking on wet `Soakable` blocks, `Grass Block`, and `Mud Block`, plus puddle-like splash footprints on `Grass Block` and `Mud Block` during active storms.
  - **Spring Colour Tinting:** Vegetation (grass, foliage, birch, and tintable leaves) shifts into fresh Spring greens (`Biome` + `FoliageColor` Mixin with once-per-day `levelRenderer.allChanged()` refresh). *(Note: Non-tinted leaves such as Poplar & Cherry use their tintable versions or vanilla foliage-colored leaves temporarily until Milestone 11.)*

---

## Prospective Future Milestones (Milestone 10+)

### v0.3.0 — Season Specifics: Spring (Wrap-Up: Milestone 10)
- **[Milestone 10] Housekeeping & Architecture Refactor Pass (Every 10th Milestone):**
  - Finish splitting `TemperatureMath` and `HumidityMath` cleanly out of `SeasonMath` (keeping `SeasonMath` strictly for calendar/orbital/latitude math).
  - Migrate remaining manual tag JSONs (`potential_ecosystem`, `meltable_snow`, `dryable`, `soakable`) into DataGen (`ModBlockTagProvider`).
  - Sweep magic numbers into named constants (`TICKS_PER_DAY`, `SPRING_SHOWER_START_TICK`, `SPRING_SHOWER_END_TICK`, `SPAWN_STEP_TICKS`, etc.), apply consistent `final` modifier conventions, and prune unused helper overloads.
  - Expand `COOLING_BLOCKS` tag (water, snow, ice) and hook biome/elevation offsets + `LightLayer.BLOCK` radiative heat into `WorldTemperatureManager`.

### v0.3.1 — Thermal/Weather Fixes & Dynamic Leaf Swapping/Regrowth (Milestone 11)
- **[Milestone 11] Patch Release — Bug Fixes & System Refinements:**
  - **Bug Fix — Thawing-Only Gate:** Restrict `springThaw` cooling to actual snow/ice melt rather than rain-soaked soil (`dry soil → wet soil`).
  - **Bug Fix — Storm Radius & Speed Multipliers:** Re-add `stormRadiusMultiplier` and `stormSpeedMultiplier` into the parameterized `StormManager.spawn(...)` pipeline.
  - **Bug Fix — Snowmelt Chunk-Border Feathering:** Smooth out sharp simulation-distance chunk borders when snow melts (player-distance probability fade / chunk-load catch-up).
  - **Feature — Diurnal (Day/Night) Temperature Fluctuations:** Add sinusoidal day/night temperature swing across the `24,000`-tick day cycle in `TemperatureMath`.
  - **Feature — Storm Evaporative Cooling:** Apply a slight temperature drop inside active `StormCell`s on `WorldTemperatureManager.tempInCAt`.
  - **Feature — Seasonal Leaf Swapping & Spring Foliage Regrowth:**
    - Swap `Poplar` leaves to their tintable versions outside Autumn, and swap `Cherry Blossoms` to their tintable green/autumn versions outside Cherry Blossom Season (**first week of Late Spring**, days 15–21) while dropping vanilla items on Silk Touch.
    - Upright trees (`BlockTags.LOGS`, excluding fallen logs) that previously lost their leaves gradually regrow them in Spring once temperatures warm up.

### v0.4.0 — Summer: Heatwaves, Convective Storms & Droughts (Milestones 12–13)
- **[Milestone 12–13] Summer Mechanics & Atmosphere:**
  - High Summer temperatures, faster soil drying, arid drought spells, heat/hydration exhaustion without shade/water, deep-green Summer foliage, and slow-moving localized convective downpours.

### v0.5.0 — Autumn: Harvest, Foliage Shift, Leaf Shedding & Early Frost (Milestones 14–15)
- **[Milestone 14–15] Autumn Mechanics & Atmosphere:**
  - Progressive `EARLY` → `LATE` Autumn foliage/grass color transitions (golds, oranges, reds), pre-winter harvest window, brisk gusts, and early morning frost near `0°C`.
  - **Deciduous Leaf Cold Tolerance:** Tiered `BlockTags` (`cold_hardy_leaves`, `temperate_leaves`, `warm_leaves`, `tropical_leaves` with `temperate` default for modded `BlockTags.LEAVES`) causing non-hardy leaves to shed when `tempInCAt` drops below species survival thresholds in Autumn/Winter.

### v0.6.0 — Winter: Snowfall, Freezing & Hibernation (Milestones 16–17)
- **[Milestone 16–17] Winter Mechanics & Atmosphere:**
  - Freezing precipitation (`<= 0°C` in `LevelMixin#precipitationAt`), multi-layer snow accumulation & custom snow types (auto-compatible with `meltable_snow` / `Meltable`), water freezing, blizzards, crop dormancy, shelter insulation/warmth, and animal hibernation.

### v0.7.0 — Forecasting & Meteorological Instrumentation (Milestone 18)
- **[Milestone 18] Weather Prediction & Devices:**
  - `StormMath#estimateArrivalTicks` vector projection, Meteorologist villager profession, and Barometer / Weather Vane blocks showing incoming storm type, direction, and arrival ETA.

### v1.0.0 & Post-Release (Milestone 19+)
- **[Milestone 19+] Polish & Release:**
  - Server-side config file, full `en_us.json` localization, advancements, multiplayer profiling, and CurseForge/Modrinth release.
  - **Post-v1.0:** Tropical Spiral Storms / Cyclones / Typhoons (hemisphere-dependent Trade Wind / Westerly drift & eye-wall falloff) and lateral wind push on entities/players.
