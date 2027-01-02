package data.sc1101rex.shiftsandshelters.world.season;

import data.sc1101rex.shiftsandshelters.client.renderer.Tint;

public enum Season
{
    // .base(0xAARRGGBB)
    SPRING("Spring",
            6000L,
            1200L,
            10,
            0.85D,
            -0.10D,
            0.50D,
            0.15D),
    SUMMER("Summer",
            0L,
            0L,
            0,
            0.0D,
            0.0D,
            0.0D,
            0.0D),
    FALL("Fall",
            0L,
            0L,
            0,
            0.0D,
            0.0D,
            0.0D,
            0.0D),
    WINTER("Winter",
            0L,
            0L,
            0,
            0.0D,
            0.0D,
            0.0D,
            0.0D);

    private final String casedName;

    // Storm attributes
    private final long minStormSpawnInterval;
    private final long maxStormSpawnInterval;
    private final int maxSimultaneousStorms;
    private final double maxStormIntensity;
    private final double requiredHumidityToSpawnStorm;
    private final double requiredHumidityToBoostStorm;
    private final double stormIntensityBoost;

    Season(String casedName,
           long minStormSpawnInterval,
           long maxStormSpawnInterval,
           int maxSimultaneousStorms,
           double maxStormIntensity,
           double requiredHumidityToSpawnStorm,
           double requiredHumidityToBoostStorm,
           double stormIntensityBoost)
    {
        this.casedName = casedName;

        this.minStormSpawnInterval = minStormSpawnInterval;
        this.maxStormSpawnInterval = maxStormSpawnInterval;
        this.maxSimultaneousStorms = maxSimultaneousStorms;
        this.maxStormIntensity = maxStormIntensity;
        this.requiredHumidityToSpawnStorm = requiredHumidityToSpawnStorm;
        this.requiredHumidityToBoostStorm = requiredHumidityToBoostStorm;
        this.stormIntensityBoost = stormIntensityBoost;
    }

    public String casedName()
    {
        return this.casedName;
    }

    public long minStormSpawnInterval()
    {
        return this.minStormSpawnInterval;
    }

    public long maxStormSpawnInterval()
    {
        return this.maxStormSpawnInterval;
    }

    public int maxSimultaneousStorms()
    {
        return maxSimultaneousStorms;
    }

    public double maxStormIntensity()
    {
        return maxStormIntensity;
    }

    public double requiredHumidityToSpawnStorm()
    {
        return this.requiredHumidityToSpawnStorm;
    }

    public double requiredHumidityToBoostStorm()
    {
        return this.requiredHumidityToBoostStorm;
    }

    public double stormIntensityBoost()
    {
        return this.stormIntensityBoost;
    }

    public enum Phase
    {
        EARLY("Early"),
        LATE("Late");

        private final String casedName;

        Phase(String casedName)
        {
            this.casedName = casedName;
        }

        public String casedName()
        {
            return this.casedName;
        }
    }
}
