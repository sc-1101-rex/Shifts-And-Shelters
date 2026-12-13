package data.sc1101rex.shiftsandshelters.math;

public final class SeasonMath
{
    private static final double DEFAULT_WAVE_LENGTH = 20000D;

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

    public static double computeTemperatureAtLat(double lat)
    {
        return 1.0 - 2.0 * Math.abs(lat);
    }

    public static double computeHumidityAtLat(double lat)
    {
        return -Math.cos(2.0 * Math.PI * lat);
    }
}
