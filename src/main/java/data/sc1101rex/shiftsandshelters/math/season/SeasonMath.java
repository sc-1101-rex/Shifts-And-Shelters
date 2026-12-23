package data.sc1101rex.shiftsandshelters.math.season;

import data.sc1101rex.shiftsandshelters.world.season.SeasonEnum;
import data.sc1101rex.shiftsandshelters.world.season.SeasonPhaseEnum;
import data.sc1101rex.shiftsandshelters.world.season.WorldSeasonManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;

public final class SeasonMath
{
    private static final double DEFAULT_WAVE_LENGTH = 20000D;
    private static final double BASE_AMPLITUDE_CAP = 0.85D;
    private static final double EQUATORAL_SWING_INTERVAL = 0.1D;
    private static final double POLAR_SWING_SCALAR = 0.55D;
    private static final double HUMIDITY_SWING_SCALAR = 0.25D;

    private static final long TICKS_IN_ONE_DAY = 24000L;
    private static final long TICKS_IN_ONE_WEEK = 7 * TICKS_IN_ONE_DAY;
    private static final long TICKS_IN_ONE_SEASON = 4 * TICKS_IN_ONE_WEEK;
    private static final long TICKS_IN_ONE_YEAR = 4 * TICKS_IN_ONE_SEASON;

    private static final double NORMALIZED_MIN = -1.0D;
    private static final double NORMALIZED_MAX = 1.0D;

    private static final double MIN_CELSIUS = -40.0D;
    private static final double MAX_CELSIUS = 45.0D;
    private static final double MIN_HUMIDITY_PERCENT = 0.0D;
    private static final double MAX_HUMIDITY_PERCENT = 95.0D;

    private static final double MIN_T = 0.0D;
    private static final double MAX_T = 1.0D;

    private static final double C_TO_F_RATIO = 9.0D / 5.0D;
    private static final double C_TO_F_OFFSET = 32;

    public static final double SEASON_PHASE_LENGTH = 0.125D;
    public static final double SEASON_LENGTH = 2 * SEASON_PHASE_LENGTH;

    private SeasonMath()
    {
        throw new UnsupportedOperationException("You may not instantiate SeasonMath as an object!");
    }

    public static double computeLat(double z, double offsetZ)
    {
        return computeLat(z, offsetZ, DEFAULT_WAVE_LENGTH);
    }

    public static double computeLat(double z, double offsetZ, double waveLength)
    {
        // angle is in rads
        double angle = (2D * Math.PI * (z - offsetZ)) / waveLength;
        return -Math.sin(angle);
    }

    public static double computeBaseTemperatureAtLat(double lat)
    {
        return BASE_AMPLITUDE_CAP * Math.cos(Math.PI * lat);
    }

    public static double computeBaseHumidityAtLat(double lat)
    {
        return BASE_AMPLITUDE_CAP * -Math.cos(2D * Math.PI * lat);
    }

    public static double computeSeasonPhaseTemperature(double baseTemperature, double lat)
    {
        double seasonalTemperatureProgression = Math.sin(2D * Math.PI
                * (WorldSeasonManager.getCurrentYearProgress() - SEASON_PHASE_LENGTH));
        double swingAmplitude = EQUATORAL_SWING_INTERVAL + POLAR_SWING_SCALAR * Math.abs(lat);
        return Math.clamp(baseTemperature + seasonalTemperatureProgression * swingAmplitude,
                NORMALIZED_MIN,
                NORMALIZED_MAX);
    }

    public static double computeSeasonPhaseHumidity(double baseHumidity)
    {
        double seasonalHumidityProgression = Math.cos(2D * Math.PI
                * (WorldSeasonManager.getCurrentYearProgress() - SEASON_PHASE_LENGTH));
        return Math.clamp(baseHumidity + seasonalHumidityProgression * HUMIDITY_SWING_SCALAR,
                NORMALIZED_MIN,
                NORMALIZED_MAX);
    }

    public static double computeTemperatureAtPlayer(final ServerPlayer player)
    {
        double playerZ = player.getZ();
        double playerLat = SeasonMath.computeLat(playerZ, 0D);
        double baseTemperature = SeasonMath.computeBaseTemperatureAtLat(playerLat);

        // Update yearProgress such that it takes in the current phase after season shifts are added.
        return SeasonMath.computeSeasonPhaseTemperature(
                baseTemperature,
                playerLat);
    }

    public static double computeHumidityAtPlayer(final ServerPlayer player)
    {
        double playerZ = player.getZ();
        double playerLat = SeasonMath.computeLat(playerZ, 0D);
        double baseHumidity = SeasonMath.computeBaseHumidityAtLat(playerLat);

        // Update yearProgress such that it takes in the current phase after season shifts are added.
        return SeasonMath.computeSeasonPhaseHumidity(
                baseHumidity);
    }

    public static double normalizeTicksToYear(long ticks)
    {
        return (double) ticks / TICKS_IN_ONE_YEAR;
    }

    public static double convertToCelsius(double temperature)
    {
        double t = Math.clamp(Mth.inverseLerp(temperature, NORMALIZED_MIN, NORMALIZED_MAX),
                MIN_T,
                MAX_T);
        return Mth.lerp(t, MIN_CELSIUS, MAX_CELSIUS);
    }

    public static double convertToFahrenheit(double celsius)
    {
        return celsius * C_TO_F_RATIO + C_TO_F_OFFSET;
    }

    public static double convertToHumidityPercent(double humidity)
    {
        double t = Math.clamp(Mth.inverseLerp(humidity, NORMALIZED_MIN, NORMALIZED_MAX),
                MIN_T,
                MAX_T);
        return Mth.lerp(t, MIN_HUMIDITY_PERCENT, MAX_HUMIDITY_PERCENT);
    }

    public static SeasonEnum getCurrentSeason()
    {
        double currentYearProgress = WorldSeasonManager.getCurrentYearProgress();

        int seasonIndex = (int) Math.floor(currentYearProgress / SEASON_LENGTH);
        return SeasonEnum.values()[seasonIndex];
    }

    public static SeasonPhaseEnum getCurrentSeasonPhase()
    {
        double currentYearProgress = WorldSeasonManager.getCurrentYearProgress();

        int phaseIndex = (int) Math.floor(currentYearProgress / SEASON_PHASE_LENGTH) % 2;
        return SeasonPhaseEnum.values()[phaseIndex];
    }
}
