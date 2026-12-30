package data.sc1101rex.shiftsandshelters.world.season;

public enum Season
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

    private final String casedName;

    private final double stormRadiusMultiplier;
    private final double stormSpeedMultiplier;
    private final double stormHumidityVariance;

    Season(String casedName,
           double stormRadiusMultiplier,
           double stormSpeedMultiplier,
           double stormHumidityVariance)
    {
        this.casedName = casedName;
        this.stormRadiusMultiplier = stormRadiusMultiplier;
        this.stormSpeedMultiplier = stormSpeedMultiplier;
        this.stormHumidityVariance = stormHumidityVariance;
    }

    public String casedName()
    {
        return this.casedName;
    }

    public double stormRadiusMultiplier()
    {
        return this.stormRadiusMultiplier;
    }

    public double stormSpeedMultiplier()
    {
        return this.stormSpeedMultiplier;
    }

    public double stormHumidityVariance()
    {
        return this.stormHumidityVariance;
    }

    public enum Phase
    {
        EARLY("Early", 0.10D),
        LATE("Late", -0.10D);

        private final String casedName;
        private final double stormHumidityVariance;

        Phase(String casedName,
              double stormHumidityVariance)
        {
            this.casedName = casedName;
            this.stormHumidityVariance = stormHumidityVariance;
        }

        public String casedName()
        {
            return this.casedName;
        }

        public double stormHumidityVariance()
        {
            return this.stormHumidityVariance;
        }
    }
}
