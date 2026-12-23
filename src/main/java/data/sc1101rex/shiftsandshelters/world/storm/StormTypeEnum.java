package data.sc1101rex.shiftsandshelters.world.storm;

public enum StormTypeEnum
{
    MARITIME(1000D, 1800D, 2.0D),
    OROGRAPHIC(500D, 900D, 1.5D);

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
