package data.sc1101rex.shiftsandshelters.world.storm;

import data.sc1101rex.shiftsandshelters.data.StormSavedData;
import data.sc1101rex.shiftsandshelters.math.humidity.HumidityMath;
import data.sc1101rex.shiftsandshelters.math.season.SeasonMath;
import data.sc1101rex.shiftsandshelters.math.storm.StormMath;
import data.sc1101rex.shiftsandshelters.util.SystemMessageFormatting;
import data.sc1101rex.shiftsandshelters.world.season.Season;
import data.sc1101rex.shiftsandshelters.world.season.SeasonManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.*;

public class StormManager
{
    private static final Random STORM_RAND = new Random();

    private static final List<Storm> ACTIVE_STORM_CELLS = new ArrayList<>();
    private static final Map<UUID, Float> LAST_INTENSITY_SENT_TO_PLAYERS = new HashMap<>();

    private static final int REFRESH_INTERVAL_TICKS = 20;
    private static final float MIN_RAIN_LEVEL_CHANGE = 0.02F;

    public static final double STORM_SPEED_VARIANCE = 0.40D;
    public static final double STORM_SPEED_THRESHOLD = 0.30D;

    private static StormSavedData activeSavedData;

    public static void add(Storm storm)
    {
        ACTIVE_STORM_CELLS.add(storm);
        markDirty();
    }

    public static void wipe()
    {
        ACTIVE_STORM_CELLS.clear();
        LAST_INTENSITY_SENT_TO_PLAYERS.clear();
        markDirty();
    }

    public static void seasonalSpawn(final ServerLevel level)
    {
        long dayTime = level.getOverworldClockTime() % 24000L;

        if (SeasonManager.currentSeason() == Season.SPRING)
        {
            if (dayTime < 6000L || dayTime > 12000L)
            {
                return;
            }

            double springProgress = Math.clamp(SeasonManager.currentProgress() * 4,
                    SeasonMath.MIN_T,
                    SeasonMath.MAX_T);
            spawnSpringShowers(level, springProgress);
        }
    }

    public static void update(ServerLevel serverLevel,
                              long deltaTicks)
    {
        if (ACTIVE_STORM_CELLS.isEmpty())
        {
            return;
        }

        for (Storm storm : ACTIVE_STORM_CELLS)
        {
            StormMath.move(storm, deltaTicks);

            BlockPos stormCentre = BlockPos.containing(storm.posX(),
                    serverLevel.getSeaLevel(),
                    storm.posZ());

            boolean isOverMountain = false;

            if (serverLevel.isLoaded(stormCentre))
            {
                isOverMountain = serverLevel.getBiome(stormCentre).is(BiomeTags.IS_MOUNTAIN);
            }

            StormMath.decay(storm, isOverMountain, deltaTicks);
        }
        ACTIVE_STORM_CELLS.removeIf(Storm::dissipated);
        markDirty();
    }

    public static double stormIntensityAt(double positionX, double positionZ)
    {
        double maxIntensity = StormMath.STORM_CELL_MIN_INTENSITY;

        for (Storm storm : ACTIVE_STORM_CELLS)
        {
            double intensity = StormMath.intensityAt(positionX, positionZ, storm);
            maxIntensity = StormMath.fuseIntensities(maxIntensity, intensity);
        }

        return maxIntensity;
    }

    public static void updateClient(ServerLevel serverLevel)
    {
        if (serverLevel.getServer().getTickCount() % REFRESH_INTERVAL_TICKS != 0)
        {
            return;
        }

        for (ServerPlayer player : serverLevel.players())
        {
            float currentIntensity = (float) stormIntensityAt(player.getX(), player.getZ());
            float lastIntensity = LAST_INTENSITY_SENT_TO_PLAYERS.getOrDefault(player.getUUID(), -1.0F);

            boolean significantIntensityChange = Math.abs(currentIntensity - lastIntensity) >= MIN_RAIN_LEVEL_CHANGE;
            boolean stormDissipated = (currentIntensity == 0.0F && lastIntensity > 0.0F);

            if (significantIntensityChange || stormDissipated)
            {
                LAST_INTENSITY_SENT_TO_PLAYERS.put(player.getUUID(), currentIntensity);
                player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.RAIN_LEVEL_CHANGE,
                        currentIntensity));

                float thunderLevel = StormMath.thunderLevel(currentIntensity);
                player.connection.send(
                        new ClientboundGameEventPacket(ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE,
                                thunderLevel));
            }
        }
    }

    public static void load(MinecraftServer server)
    {
        activeSavedData = null;
        wipe();
        activeSavedData = server.getDataStorage().computeIfAbsent(StormSavedData.TYPE);
        ACTIVE_STORM_CELLS.addAll(activeSavedData.getActiveStormCells());
    }

    public static void removeByUUID(UUID uuid)
    {
        LAST_INTENSITY_SENT_TO_PLAYERS.remove(uuid);
    }

    public static List<Storm> activeStormCells()
    {
        return ACTIVE_STORM_CELLS;
    }

    private static void spawnSpringShowers(final ServerLevel level,
                                           double springProgress)
    {
        // Long interval at Early Spring, Short interval at Late Spring
        long rawInterval = (long) Mth.lerp(springProgress,
                Season.SPRING.maxStormSpawnInterval(),
                Season.SPRING.minStormSpawnInterval());

        // How many 30 seconds in between each spawn
        long interval = Math.max(Season.SPRING.minStormSpawnInterval(), (rawInterval / 600L) * 600L);

        // Sparse storms at Early Spring, Frequent storms at Late Spring
        int maxSimultaneousStorms = Math.max(1, (int) (springProgress * Season.SPRING.maxSimultaneousStorms()));

        // Weaker intensity at Early Spring, Stronger Intensity at Late Spring
        double maxIntensity = springProgress * Season.SPRING.maxStormIntensity();
        double humidityNeededToSpawn = Season.SPRING.requiredHumidityToSpawnStorm();
        double humidityNeededToBoost = Season.SPRING.requiredHumidityToBoostStorm();
        double intensityBoost = Season.SPRING.stormIntensityBoost();

        spawn(level,
                interval,
                maxSimultaneousStorms,
                maxIntensity,
                humidityNeededToSpawn,
                humidityNeededToBoost,
                intensityBoost);
    }

    private static void spawn(final ServerLevel level,
                             long interval,
                             int maxSimultaneousStorms,
                             double maxIntensity,
                             double humidityNeededToSpawn,
                             double humidityNeededToBoost,
                             double intensityBoost)
    {
        if (level.getOverworldClockTime() % interval != 0)
        {
            return;
        }

        if (ACTIVE_STORM_CELLS.size() >= maxSimultaneousStorms
                || level.players().isEmpty())
        {
            return;
        }
        
        ServerPlayer anchorPlayer = level.players().get(STORM_RAND.nextInt(level.players().size()));
        BlockPos candidatePosition = candidatePosition(level, anchorPlayer);

        Holder<Biome> biomeHolder = biomeHolder(level, candidatePosition);

        boolean isMaritime = biomeHolder.is(BiomeTags.IS_OCEAN)
                || biomeHolder.is(BiomeTags.IS_DEEP_OCEAN)
                || biomeHolder.is(BiomeTags.IS_RIVER);
        boolean isMountainous = biomeHolder.is(BiomeTags.IS_MOUNTAIN);

        Storm.Type stormType = typeToSpawn(isMaritime, isMountainous);

        Storm.Intensity stormIntensity = intensityToSpawn(candidatePosition,
                maxIntensity,
                humidityNeededToSpawn,
                humidityNeededToBoost,
                intensityBoost);

        if (stormIntensity == Storm.Intensity.CLEAR)
        {
            return;
        }

        spawnAndAdd(anchorPlayer, candidatePosition, stormType, stormIntensity);
    }
    
    private static BlockPos candidatePosition(final ServerLevel level,
                                              final ServerPlayer player)
    {
        double angle = STORM_RAND.nextDouble(2D * Math.PI);
        double maxPossibleRadius = Storm.Type.MARITIME.maxRadius();
        double offsetDistance = maxPossibleRadius + STORM_RAND.nextDouble(120D) + 100D;

        // Assume facing north = 0 rads, negate offsetZ as positive Z is south
        double offsetX = offsetDistance * Math.cos(angle);
        double offsetZ = -(offsetDistance * Math.sin(angle));

        double candidateX = player.getX() + offsetX;
        double candidateZ = player.getZ() + offsetZ;
        
        return BlockPos.containing(candidateX, level.getSeaLevel(), candidateZ);
    }

    private static @NonNull Holder<Biome> biomeHolder(final ServerLevel level,
                                                      final BlockPos candidatePosition)
    {
        return level.isLoaded(candidatePosition)
                ? level.getBiome(candidatePosition)
                : level.getUncachedBiome(QuartPos.fromBlock(candidatePosition.getX()),
                QuartPos.fromBlock(candidatePosition.getY()),
                QuartPos.fromBlock(candidatePosition.getZ()));
    }

    private static Storm.@NonNull Type typeToSpawn(boolean isMaritime,
                                                   boolean isMountainous)
    {
        if (!isMaritime && !isMountainous)
        {
            return Storm.Type.SHOWER;
        }

        if (isMaritime && !isMountainous)
        {
            return Storm.Type.MARITIME;
        }

        return Storm.Type.OROGRAPHIC;
    }

    private static Storm.@Nullable Intensity intensityToSpawn(BlockPos candidatePosition,
                                                              double maxIntensity,
                                                              double humidityNeededToSpawn,
                                                              double humidityNeededToBoost,
                                                              double intensityBoost)
    {
        double latitude = SeasonMath.zToLatitude(candidatePosition.getZ(), 0D);
        double humidityAtCandidate = HumidityMath.humidityAtLat(latitude);

        // Will never return if humidityNeeded is -1;
        // always return if humidityNeeded is 1, unless humidityAtCandidate is 1
        if (humidityAtCandidate < humidityNeededToSpawn)
        {
            return Storm.Intensity.CLEAR;
        }

        double stormIntensityValue = STORM_RAND.nextDouble(maxIntensity);

        if (humidityAtCandidate >= humidityNeededToBoost)
        {
            stormIntensityValue += STORM_RAND.nextDouble(intensityBoost);
        }

        return StormMath.classifyIntensity(stormIntensityValue);
    }

    private static void spawnAndAdd(final ServerPlayer anchorPlayer,
                                    BlockPos candidatePosition,
                                    Storm.Type stormType,
                                    Storm.Intensity stormIntensity)
    {
        double dx = anchorPlayer.getX() - candidatePosition.getX();
        double dz = anchorPlayer.getZ() - candidatePosition.getZ();
        double distance = Math.hypot(dx, dz);
        double speed = (STORM_RAND.nextDouble(STORM_SPEED_VARIANCE) + STORM_SPEED_THRESHOLD);
        double velocityX = (dx / distance) * speed;
        double velocityZ = (dz / distance) * speed;

        // Spawn Storm Cell
        add(new Storm.Builder()
                .type(stormType)
                .intensity(stormIntensity)
                .pos(candidatePosition.getX(), candidatePosition.getZ())
                .vel(velocityX, velocityZ)
                .build());
    }

    private static void markDirty()
    {
        if (activeSavedData != null)
        {
            activeSavedData.setActiveStormCells(ACTIVE_STORM_CELLS);
            activeSavedData.setDirty();
        }
    }
}
