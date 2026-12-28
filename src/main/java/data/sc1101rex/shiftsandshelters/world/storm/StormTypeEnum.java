package data.sc1101rex.shiftsandshelters.world.storm;

import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.NonNull;

public enum StormTypeEnum implements StringRepresentable
{
    MARITIME("Maritime", 1000D, 1800D, 2.0D),
    OROGRAPHIC("Orographic", 500D, 900D, 1.5D);

    private final String name;
    private final double minRadius;
    private final double maxRadius;
    private final double mountainDecayMultiplier;

    StormTypeEnum(String name,
                  double minRadius,
                  double maxRadius,
                  double mountainDecayMultiplier)
    {
        this.name = name;
        this.minRadius = minRadius;
        this.maxRadius = maxRadius;
        this.mountainDecayMultiplier = mountainDecayMultiplier;
    }

    public String getName()
    {
        return this.name;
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

    @Override
    public @NonNull String getSerializedName()
    {
        return this.name;
    }
}
