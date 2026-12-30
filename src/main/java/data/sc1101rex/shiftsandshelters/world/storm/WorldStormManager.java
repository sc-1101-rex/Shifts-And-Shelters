package data.sc1101rex.shiftsandshelters.world.storm;

import data.sc1101rex.shiftsandshelters.data.StormSavedData;
import data.sc1101rex.shiftsandshelters.math.humidity.HumidityMath;
import data.sc1101rex.shiftsandshelters.math.season.SeasonMath;
import data.sc1101rex.shiftsandshelters.math.storm.StormMath;
import data.sc1101rex.shiftsandshelters.world.season.SeasonManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;

import java.util.*;

public class WorldStormManager
{
    private static final Random STORM_RAND = new Random();

    private static final List<Storm> ACTIVE_STORM_CELLS = new ArrayList<>();
    private static final Map<UUID, Float> LAST_INTENSITY_SENT_TO_PLAYERS = new HashMap<>();

    private static final int REFRESH_INTERVAL_TICKS = 20;
    private static final float MIN_RAIN_LEVEL_CHANGE = 0.02F;
    private static final long SPAWN_INTERVAL_TICKS = 200L;
    private static final int MAX_SIMULTANEOUS_STORM_CELLS = 8;

    private static final double IDEAL_HUMIDITY_THRESHOLD = -0.25D;
    private static final double BOOSTER_HUMIDITY_THRESHOLD = 0.5D;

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

    public static void spawn(ServerLevel serverLevel)
    {
        if (serverLevel.getServer().getTickCount() % SPAWN_INTERVAL_TICKS != 0)
        {
            return;
        }

        if (ACTIVE_STORM_CELLS.size() >= MAX_SIMULTANEOUS_STORM_CELLS
                || serverLevel.players().isEmpty())
        {
            return;
        }

        double angle = STORM_RAND.nextDouble(2D * Math.PI);
        double maxPossibleRadius = Storm.Type.MARITIME.maxRadius()
                * Math.max(1.0D, SeasonManager.currentSeason().stormRadiusMultiplier());
        double offsetDistance = maxPossibleRadius + STORM_RAND.nextDouble(120D) + 100D;

        // Assume facing north = 0 rads, negate offsetZ as positive Z is south
        double offsetX = offsetDistance * Math.cos(angle);
        double offsetZ = -(offsetDistance * Math.sin(angle));

        ServerPlayer anchorPlayer = serverLevel.players().get(STORM_RAND.nextInt(serverLevel.players().size()));

        double candidateX = anchorPlayer.getX() + offsetX;
        double candidateZ = anchorPlayer.getZ() + offsetZ;

        BlockPos candidatePosition = BlockPos.containing(candidateX, serverLevel.getSeaLevel(), candidateZ);

        Holder<Biome> biomeHolder = serverLevel.isLoaded(candidatePosition)
                ? serverLevel.getBiome(candidatePosition)
                : serverLevel.getUncachedBiome(QuartPos.fromBlock(candidatePosition.getX()),
                        QuartPos.fromBlock(candidatePosition.getY()),
                        QuartPos.fromBlock(candidatePosition.getZ()));

        boolean isMaritime = biomeHolder.is(BiomeTags.IS_OCEAN)
                || biomeHolder.is(BiomeTags.IS_DEEP_OCEAN)
                || biomeHolder.is(BiomeTags.IS_RIVER);
        boolean isMountainous = biomeHolder.is(BiomeTags.IS_MOUNTAIN);

        if (!isMaritime && !isMountainous)
        {
            return;
        }

        Storm.Type stormType = isMaritime && !isMountainous ? Storm.Type.MARITIME : Storm.Type.OROGRAPHIC;
        double latitude = SeasonMath.zToLatitude(candidateZ, 0D);
        double humidityAtCandidate = HumidityMath.humidityAtLat(latitude);

        double humidityThreshold = Math.clamp(IDEAL_HUMIDITY_THRESHOLD
                        + SeasonManager.currentSeason().stormHumidityVariance()
                        + SeasonManager.currentPhase().stormHumidityVariance(),
                SeasonMath.NORMALIZED_MIN, SeasonMath.NORMALIZED_MAX);

        // Will never return if humidityThreshold is -1;
        // always return if humidityThreshold is 1, unless humidityAtCandidate is 1
        if (humidityAtCandidate < humidityThreshold)
        {
            return;
        }

        double stormIntensityValue = STORM_RAND.nextDouble(StormMath.STORM_CELL_MAX_INTENSITY);

        if (humidityAtCandidate >= BOOSTER_HUMIDITY_THRESHOLD)
        {
            stormIntensityValue += STORM_RAND.nextDouble(StormMath.STORM_CELL_MAX_INTENSITY * 0.25D);
        }

        Storm.Intensity stormIntensity = StormMath.classifyIntensity(stormIntensityValue);

        if (stormIntensity == Storm.Intensity.CLEAR)
        {
            return;
        }

        double dx = anchorPlayer.getX() - candidateX;
        double dz = anchorPlayer.getZ() - candidateZ;
        double distance = Math.hypot(dx, dz);
        double speed = (STORM_RAND.nextDouble(STORM_SPEED_VARIANCE) + STORM_SPEED_THRESHOLD)
                * SeasonManager.currentSeason().stormSpeedMultiplier();
        double velocityX = (dx / distance) * speed;
        double velocityZ = (dz / distance) * speed;

        // Spawn Storm Cell
        add(new Storm.Builder()
                .type(stormType)
                .intensity(stormIntensity)
                .pos(candidateX, candidateZ)
                .vel(velocityX, velocityZ)
                .applyRadiusMultiplier(SeasonManager.currentSeason().stormRadiusMultiplier())
                .build());
    }

    public static void update(ServerLevel serverLevel, long deltaTicks)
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

    private static void markDirty()
    {
        if (activeSavedData != null)
        {
            activeSavedData.setActiveStormCells(ACTIVE_STORM_CELLS);
            activeSavedData.setDirty();
        }
    }

    public static List<Storm> activeStormCells()
    {
        return ACTIVE_STORM_CELLS;
    }
}
