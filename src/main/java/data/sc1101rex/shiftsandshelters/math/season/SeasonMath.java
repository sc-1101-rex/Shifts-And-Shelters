package data.sc1101rex.shiftsandshelters.math.season;

public final class SeasonMath
{
    private static final double DEFAULT_WAVE_LENGTH = 20000D;
    public static final double BASE_AMPLITUDE_CAP = 0.85D;

    public static final long TICKS_IN_ONE_DAY = 24000L;
    private static final long TICKS_IN_ONE_WEEK = 7 * TICKS_IN_ONE_DAY;
    private static final long TICKS_IN_ONE_SEASON = 4 * TICKS_IN_ONE_WEEK;
    public static final long TICKS_IN_ONE_YEAR = 4 * TICKS_IN_ONE_SEASON;

    public static final double NORMALIZED_MIN = -1.0D;
    public static final double NORMALIZED_MAX = 1.0D;

    public static final double MIN_T = 0.0D;
    public static final double MAX_T = 1.0D;

    private SeasonMath()
    {
        throw new UnsupportedOperationException("You may not instantiate SeasonMath as an object!");
    }

    public static double zToLatitude(double z,
                                     double offsetZ)
    {
        return zToLatitude(z, offsetZ, DEFAULT_WAVE_LENGTH);
    }

    public static double zToLatitude(double z,
                                     double offsetZ,
                                     double waveLength)
    {
        // angle is in rads
        double angle = (2D * Math.PI * (z - offsetZ)) / waveLength;
        return -Math.sin(angle);
    }

    public static double ticksToYear(long ticks)
    {
        return (double) ticks / TICKS_IN_ONE_YEAR;
    }

    public static long yearToTicks(double year)
    {
        return (long) (year * TICKS_IN_ONE_YEAR);
    }
}
