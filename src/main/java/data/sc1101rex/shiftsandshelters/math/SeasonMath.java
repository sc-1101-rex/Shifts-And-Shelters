package data.sc1101rex.shiftsandshelters.math;

public final class SeasonMath
{
    private static final double DEFAULT_WAVE_LENGTH = 20000D;
    private static final double SEASON_PHASE_LENGTH = 0.125D;
    private static final double EQUATORAL_SWING_INTERVAL = 0.1D;
    private static final double POLAR_SWING_SCALAR = 0.55D;
    private static final double HUMIDITY_SWING_SCALAR = 0.25D;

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
        double angle = (2 * Math.PI * (z - offsetZ)) / waveLength;
        return Math.cos(angle);
    }

    public static double computeBaseTemperatureAtLat(double lat)
    {
        return 1.0 - 2.0 * Math.abs(lat);
    }

    public static double computeBaseHumidityAtLat(double lat)
    {
        return -Math.cos(2.0 * Math.PI * lat);
    }

    public static double computeSeasonPhaseTemperature(double baseTemperature, double lat, double yearProgress)
    {
        double seasonalTemperatureProgression = Math.sin(2 * Math.PI * (yearProgress - SEASON_PHASE_LENGTH));
        double swingAmplitude = EQUATORAL_SWING_INTERVAL + POLAR_SWING_SCALAR * Math.abs(lat);
        return Math.clamp(baseTemperature + seasonalTemperatureProgression * swingAmplitude, -1.0D, 1.0D);
    }

    public static double computeSeasonPhaseHumidity(double baseHumidity, double yearProgress)
    {
        double seasonalHumidityProgression = Math.cos(2 * Math.PI * (yearProgress - SEASON_PHASE_LENGTH));
        return Math.clamp(baseHumidity + seasonalHumidityProgression * HUMIDITY_SWING_SCALAR, -1.0D, 1.0D);
    }
}
