package data.sc1101rex.shiftsandshelters.client.renderer.fog.environment;

import data.sc1101rex.shiftsandshelters.math.humidity.HumidityMath;
import data.sc1101rex.shiftsandshelters.math.season.SeasonMath;
import data.sc1101rex.shiftsandshelters.world.season.Season;
import data.sc1101rex.shiftsandshelters.world.season.SeasonManager;
import data.sc1101rex.shiftsandshelters.world.storm.Storm;
import net.minecraft.util.Mth;

public class ModAtmosFogs
{
    // .when(some true / false condition)
    // .threshold(value being compared, minimum required, maximum to not exceed, raise to what power)
    // .dist(when it starts fogging up, when you no longer see blocks beyond)
    public static final AtmosFog THUNDER_FOG =
            new AtmosFog.Builder()
                    .threshold(context ->
                            context.level().getRainLevel(context.partialTicks()),
                            Storm.Intensity.CLEAR.minIntensity(),
                            Storm.Intensity.DOWNPOUR.maxIntensity(),
                            3.0D)
                    .dist(1.0D, 20.0D)
                    .build();

    public static final AtmosFog SPRING_MIST_FOG =
            new AtmosFog.Builder()
                    .when(context -> SeasonManager.currentSeason() == Season.SPRING
                            && SeasonManager.currentPhase() == Season.Phase.EARLY)
                    .threshold(context ->
                            (double) (6000L - Math.floorMod(context.level().getOverworldClockTime(),
                                    SeasonMath.TICKS_IN_ONE_DAY)),
                            0L,
                            6000L,
                            1D)
                    .dist(5.0D, 100.0D)
                    .multiplier(context ->
                    {
                        double lat = SeasonMath.zToLatitude(context.camera().position().z(), 0D);
                        double baseHumidity = HumidityMath.humidityAtLat(lat);
                        double seasonalHumidity = HumidityMath.seasonalHumidityAtLat(baseHumidity);
                        return HumidityMath.toPercent(seasonalHumidity) * 0.01;
                    })
                    .multiplier(context -> Math.clamp(Mth.inverseLerp(SeasonManager.currentProgress(),
                            SeasonManager.SEASON_PHASE_LENGTH, 0.0D), 0.0D, 1.0D))
                    .build();

    public static void buildAtmosphericFogs() {}
}
