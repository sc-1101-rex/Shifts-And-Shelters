package data.sc1101rex.shiftsandshelters.world.storm;

public enum StormIntensityEnum
{
    CLEAR(0.0D, 0.0D),
    DRIZZLE(0.0D, 0.25D),
    RAIN(0.25D, 0.75D),
    DOWNPOUR(0.75D, 1D);

    private final double minIntensity;
    private final double maxIntensity;

    // Note: Whenever referencing the StormIntensity enum, make sure the intensity being compared is between 0D and 1D.
    // Note: intensity in (minIntensity, maxIntensity].
    StormIntensityEnum(double minIntensity, double maxIntensity)
    {
        this.minIntensity = minIntensity;
        this.maxIntensity = maxIntensity;
    }

    public double getMinIntensity()
    {
        return this.minIntensity;
    }

    public double getMaxIntensity()
    {
        return this.maxIntensity;
    }

    public boolean containsIntensity(double intensity)
    {
        return this.minIntensity < intensity && intensity <= this.maxIntensity;
    }
}
