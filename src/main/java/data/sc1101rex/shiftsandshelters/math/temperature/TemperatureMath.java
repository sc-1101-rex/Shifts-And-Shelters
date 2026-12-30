package data.sc1101rex.shiftsandshelters.math.temperature;

import data.sc1101rex.shiftsandshelters.math.general.GeneralMath;
import data.sc1101rex.shiftsandshelters.math.season.SeasonMath;
import data.sc1101rex.shiftsandshelters.world.season.SeasonManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;

public final class TemperatureMath
{
    private static final double EQUATORAL_SWING_INTERVAL = 0.1D;
    private static final double POLAR_SWING_SCALAR = 0.55D;

    private static final double MIN_CELSIUS = -40.0D;
    private static final double MAX_CELSIUS = 45.0D;

    private static final double C_TO_F_RATIO = 9.0D / 5.0D;
    private static final double C_TO_F_OFFSET = 32;

    private static final double THAW_MAX_IN_C = 2.5D;
    private static final double THAW_MIDPOINT = 8.0D;
    private static final double THAW_STEEPNESS = 4.0D / 9.0D;

    private TemperatureMath()
    {
        throw new UnsupportedOperationException("You may not instantiate TemperatureMath as an object!");
    }

    public static double tempAtLat(double lat)
    {
        return SeasonMath.BASE_AMPLITUDE_CAP * Math.cos(Math.PI * lat);
    }

    public static double seasonalTempAtLat(double baseTemperature,
                                           double lat)
    {
        double progression = Math.sin(2D * Math.PI
                * (SeasonManager.currentProgress() - SeasonManager.SEASON_PHASE_LENGTH));
        double amplitude = EQUATORAL_SWING_INTERVAL + POLAR_SWING_SCALAR * Math.abs(lat);
        return Math.clamp(baseTemperature + progression * amplitude,
                SeasonMath.NORMALIZED_MIN,
                SeasonMath.NORMALIZED_MAX);
    }

    public static double seasonalTempAtPlayer(final ServerPlayer player)
    {
        double playerZ = player.getZ();
        double playerLat = SeasonMath.zToLatitude(playerZ, 0D);
        double baseTemperature = tempAtLat(playerLat);

        // Update yearProgress such that it takes in the current phase after season shifts are added.
        return seasonalTempAtLat(
                baseTemperature,
                playerLat);
    }

    public static double thawCoolingInC(int wetSoilCount)
    {
        if (wetSoilCount <= 0)
        {
            return 0.0D;
        }

        double zero = GeneralMath.logistic(1.0D,
                0.0D,
                THAW_MIDPOINT,
                THAW_STEEPNESS);
        double raw = GeneralMath.logistic(1.0D,
                wetSoilCount,
                THAW_MIDPOINT,
                THAW_STEEPNESS);
        return THAW_MAX_IN_C * ((raw - zero) / (1 - zero));
    }

    public static double toC(double temperature)
    {
        double t = Math.clamp(Mth.inverseLerp(temperature,
                        SeasonMath.NORMALIZED_MIN,
                        SeasonMath.NORMALIZED_MAX),
                SeasonMath.MIN_T,
                SeasonMath.MAX_T);
        return Mth.lerp(t, MIN_CELSIUS, MAX_CELSIUS);
    }

    public static double toF(double celsius)
    {
        return celsius * C_TO_F_RATIO + C_TO_F_OFFSET;
    }
}
