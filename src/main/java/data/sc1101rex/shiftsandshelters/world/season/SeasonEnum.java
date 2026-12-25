package data.sc1101rex.shiftsandshelters.world.season;

public enum SeasonEnum
{
    SPRING("Spring",
            1.00D,
            1.10D,
            -0.10D),
    SUMMER("Summer",
            0.65D,
            0.70D,
            0.05D),
    FALL("Fall",
            1.10D,
            1.35D,
            -0.05D),
    WINTER("Winter",
            1.25D,
            1.30D,
            0.15D);

    private final String name;

    private final double stormRadiusMultiplier;
    private final double stormSpeedMultiplier;
    private final double stormIdealHumidityVariance;

    SeasonEnum(String name,
               double stormRadiusMultiplier,
               double stormSpeedMultiplier,
               double stormIdealHumidityVariance)
    {
        this.name = name;
        this.stormRadiusMultiplier = stormRadiusMultiplier;
        this.stormSpeedMultiplier = stormSpeedMultiplier;
        this.stormIdealHumidityVariance = stormIdealHumidityVariance;
    }

    public String getName()
    {
        return this.name;
    }

    public double getStormRadiusMultiplier()
    {
        return this.stormRadiusMultiplier;
    }

    public double getStormSpeedMultiplier()
    {
        return this.stormSpeedMultiplier;
    }

    public double getStormIdealHumidityVariance()
    {
        return this.stormIdealHumidityVariance;
    }
}
