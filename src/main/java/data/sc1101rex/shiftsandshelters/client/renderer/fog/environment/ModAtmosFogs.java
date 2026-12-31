package data.sc1101rex.shiftsandshelters.client.renderer.fog.environment;

import data.sc1101rex.shiftsandshelters.world.storm.Storm;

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

    public static void buildAtmosphericFogs() {}
}
