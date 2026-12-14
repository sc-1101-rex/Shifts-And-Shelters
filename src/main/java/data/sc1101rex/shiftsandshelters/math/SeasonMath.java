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
        double angle = (2D * Math.PI * (z - offsetZ)) / waveLength;
        return -Math.sin(angle);
    }

    public static double computeBaseTemperatureAtLat(double lat)
    {
        return 1D - 2D * Math.abs(lat);
    }

    public static double computeBaseHumidityAtLat(double lat)
    {
        return -Math.cos(2D * Math.PI * lat);
    }

    public static double computeSeasonPhaseTemperature(double baseTemperature, double lat, double yearProgress)
    {
        double seasonalTemperatureProgression = Math.sin(2D * Math.PI * (yearProgress - SEASON_PHASE_LENGTH));
        double swingAmplitude = EQUATORAL_SWING_INTERVAL + POLAR_SWING_SCALAR * Math.abs(lat);
        return Math.clamp(baseTemperature + seasonalTemperatureProgression * swingAmplitude, -1D, 1D);
    }

    public static double computeSeasonPhaseHumidity(double baseHumidity, double yearProgress)
    {
        double seasonalHumidityProgression = Math.cos(2D * Math.PI * (yearProgress - SEASON_PHASE_LENGTH));
        return Math.clamp(baseHumidity + seasonalHumidityProgression * HUMIDITY_SWING_SCALAR, -1D, 1D);
    }
}
