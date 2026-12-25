package data.sc1101rex.shiftsandshelters.world.season;

public enum SeasonPhaseEnum
{
    EARLY("Early", 0.10D),
    LATE("Late", -0.10D);

    private final String name;
    private final double stormIdealHumidityVariance;

    SeasonPhaseEnum(String name,
                    double stormIdealHumidityVariance)
    {
        this.name = name;
        this.stormIdealHumidityVariance = stormIdealHumidityVariance;
    }

    public String getName()
    {
        return this.name;
    }

    public double getStormIdealHumidityVariance()
    {
        return this.stormIdealHumidityVariance;
    }
}
