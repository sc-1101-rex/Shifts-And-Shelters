package data.sc1101rex.shiftsandshelters.math.humidity;

import data.sc1101rex.shiftsandshelters.math.season.SeasonMath;
import data.sc1101rex.shiftsandshelters.world.season.SeasonManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;

public class HumidityMath
{
    private static final double HUMIDITY_SWING_SCALAR = 0.25D;

    private static final double MIN_HUMIDITY_PERCENT = 0.0D;
    private static final double MAX_HUMIDITY_PERCENT = 100.0D;

    private HumidityMath()
    {
        throw new UnsupportedOperationException("You may not instantiate HumidityMath as an object!");
    }

    public static double humidityAtLat(double lat)
    {
        return SeasonMath.BASE_AMPLITUDE_CAP * -Math.cos(2D * Math.PI * lat);
    }

    public static double seasonalHumidityAtLat(double baseHumidity)
    {
        double seasonalHumidityProgression = Math.cos(2D * Math.PI
                * (SeasonManager.currentProgress() - SeasonManager.SEASON_PHASE_LENGTH));
        return Math.clamp(baseHumidity + seasonalHumidityProgression * HUMIDITY_SWING_SCALAR,
                SeasonMath.NORMALIZED_MIN,
                SeasonMath.NORMALIZED_MAX);
    }

    public static double seasonalHumidityAtPlayer(final ServerPlayer player)
    {
        double playerZ = player.getZ();
        double playerLat = SeasonMath.zToLatitude(playerZ, 0D);
        double baseHumidity = humidityAtLat(playerLat);

        // Update yearProgress such that it takes in the current phase after season shifts are added.
        return seasonalHumidityAtLat(baseHumidity);
    }

    public static double toPercent(double humidity)
    {
        double t = Math.clamp(Mth.inverseLerp(humidity,
                        SeasonMath.NORMALIZED_MIN,
                        SeasonMath.NORMALIZED_MAX),
                SeasonMath.MIN_T,
                SeasonMath.MAX_T);
        return Mth.lerp(t, MIN_HUMIDITY_PERCENT, MAX_HUMIDITY_PERCENT);
    }

}
