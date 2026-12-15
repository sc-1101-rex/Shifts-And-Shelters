package data.sc1101rex.shiftsandshelters.math;

public final class SeasonMath
{
    private static final double DEFAULT_WAVE_LENGTH = 20000D;
    private static final double BASE_AMPLITUDE_CAP = 0.85D;
    public static final double SEASON_PHASE_LENGTH = 0.125D;
    public static final double SEASON_LENGTH = 2 * SEASON_PHASE_LENGTH;
    private static final double EQUATORAL_SWING_INTERVAL = 0.1D;
    private static final double POLAR_SWING_SCALAR = 0.55D;
    private static final double HUMIDITY_SWING_SCALAR = 0.25D;

    private static final long TICKS_IN_ONE_DAY = 24000L;
    private static final long TICKS_IN_ONE_WEEK = 7 * TICKS_IN_ONE_DAY;
    private static final long TICKS_IN_ONE_SEASON = 4 * TICKS_IN_ONE_WEEK;
    private static final long TICKS_IN_ONE_YEAR = 4 * TICKS_IN_ONE_SEASON;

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
                * (WorldSeasonClock.getCurrentYearProgress() - SEASON_PHASE_LENGTH));
        double swingAmplitude = EQUATORAL_SWING_INTERVAL + POLAR_SWING_SCALAR * Math.abs(lat);
        return Math.clamp(baseTemperature + seasonalTemperatureProgression * swingAmplitude, -1D, 1D);
    }

    public static double computeSeasonPhaseHumidity(double baseHumidity)
    {
        double seasonalHumidityProgression = Math.cos(2D * Math.PI
                * (WorldSeasonClock.getCurrentYearProgress() - SEASON_PHASE_LENGTH));
        return Math.clamp(baseHumidity + seasonalHumidityProgression * HUMIDITY_SWING_SCALAR, -1D, 1D);
    }

    public static double normalizeTicksToYear(long ticks)
    {
        return (double) ticks / TICKS_IN_ONE_YEAR;
    }

    public static SeasonEnum getCurrentSeason()
    {
        double currentYearProgress = WorldSeasonClock.getCurrentYearProgress();

        int seasonIndex = (int) Math.floor(currentYearProgress / SEASON_LENGTH);
        return SeasonEnum.values()[seasonIndex];
    }

    public static SeasonPhaseEnum getCurrentSeasonPhase()
    {
        double currentYearProgress = WorldSeasonClock.getCurrentYearProgress();

        int phaseIndex = (int) Math.floor(currentYearProgress / SEASON_PHASE_LENGTH) % 2;
        return SeasonPhaseEnum.values()[phaseIndex];
    }
}
