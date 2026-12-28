package data.sc1101rex.shiftsandshelters.world.storm;

import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.NonNull;

public enum StormIntensityEnum implements StringRepresentable
{
    CLEAR("Clear", 0.0D, 0.0D),
    DRIZZLE("Drizzle", 0.0D, 0.25D),
    RAIN("Rain", 0.25D, 0.65D),
    DOWNPOUR("Downpour", 0.65D, 1D);

    private final String name;

    private final double minIntensity;
    private final double maxIntensity;

    // Note: Whenever referencing the StormIntensity enum, make sure the intensity being compared is between 0D and 1D.
    // Note: intensity in (minIntensity, maxIntensity].
    StormIntensityEnum(String name,
                       double minIntensity,
                       double maxIntensity)
    {
        this.name = name;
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

    public String getName()
    {
        return this.name;
    }

    @Override
    public @NonNull String getSerializedName()
    {
        return this.name;
    }
}
