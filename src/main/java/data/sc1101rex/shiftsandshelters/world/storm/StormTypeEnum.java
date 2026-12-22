package data.sc1101rex.shiftsandshelters.world.storm;

public enum StormTypeEnum
{
    MARITIME(500D, 900D, 4.0D),
    OROGRAPHIC(250D, 450D, 3.0D);

    private final double minRadius;
    private final double maxRadius;
    private final double mountainDecayMultiplier;

    StormTypeEnum(double minRadius,
                  double maxRadius,
                  double mountainDecayMultiplier)
    {
        this.minRadius = minRadius;
        this.maxRadius = maxRadius;
        this.mountainDecayMultiplier = mountainDecayMultiplier;
    }

    public double getMinRadius()
    {
        return this.minRadius;
    }

    public double getMaxRadius()
    {
        return this.maxRadius;
    }

    public double getMountainDecayMultiplier()
    {
        return this.mountainDecayMultiplier;
    }
}
