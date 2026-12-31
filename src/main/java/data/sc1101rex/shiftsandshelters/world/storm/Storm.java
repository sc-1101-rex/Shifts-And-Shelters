package data.sc1101rex.shiftsandshelters.world.storm;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.NonNull;

import java.util.Random;

public class Storm
{
    private final Type type;
    private double intensity;
    private final double radius;
    private double posX;
    private double posZ;
    private double velX;
    private double velZ;
    private boolean dissipated;

    public static final Codec<Storm> CODEC = RecordCodecBuilder.create(stormCellInstance ->
            stormCellInstance.group(
                    Codec.STRING.xmap(Type::valueOf, Enum::name)
                            .fieldOf("type")
                            .forGetter(Storm::type),
                    Codec.DOUBLE.fieldOf("intensity").forGetter(Storm::intensity),
                    Codec.DOUBLE.fieldOf("radius").forGetter(Storm::radius),
                    Codec.DOUBLE.fieldOf("position_x").forGetter(Storm::posX),
                    Codec.DOUBLE.fieldOf("position_z").forGetter(Storm::posZ),
                    Codec.DOUBLE.fieldOf("velocity_x").forGetter(Storm::velX),
                    Codec.DOUBLE.fieldOf("velocity_z").forGetter(Storm::velZ)
            ).apply(stormCellInstance, (type,
                                        intensity,
                                        radius,
                                        positionX,
                                        positionZ,
                                        velocityX,
                                        velocityZ) ->
                    new Builder()
                        .type(type)
                        .pos(positionX, positionZ)
                        .vel(velocityX, velocityZ)
                        .buildExact(intensity, radius)));

    private Storm(Type type,
                  double intensity,
                  double radius,
                  double posX,
                  double posZ,
                  double velX,
                  double velZ)
    {
        this.type = type;
        this.intensity = intensity;
        this.radius = radius;
        this.posX = posX;
        this.posZ = posZ;
        this.velX = velX;
        this.velZ = velZ;
        this.dissipated = false;
    }

    public Type type()
    {
        return this.type;
    }

    public double intensity()
    {
        return this.intensity;
    }

    public void setIntensity(double intensity)
    {
        this.intensity = intensity;
    }

    public double radius()
    {
        return this.radius;
    }

    public double posX()
    {
        return this.posX;
    }

    public void setPosX(double posX)
    {
        this.posX = posX;
    }

    public double posZ()
    {
        return this.posZ;
    }

    public void setPosZ(double posZ)
    {
        this.posZ = posZ;
    }

    public double velX()
    {
        return this.velX;
    }

    public void setVelX(double velX)
    {
        this.velX = velX;
    }

    public double velZ()
    {
        return this.velZ;
    }

    public void setVelZ(double velZ)
    {
        this.velZ = velZ;
    }

    public boolean dissipated()
    {
        return this.dissipated;
    }

    public void setDissipated(boolean isDissipated)
    {
        this.dissipated = isDissipated;
    }

    public static class Builder
    {
        private Type type = Type.OROGRAPHIC;
        private Intensity intensity = Intensity.DRIZZLE;
        private double posX = 0D;
        private double posZ = 0D;
        private double velX = 0D;
        private double velZ = 0D;
        private double radiusMultiplier = 1D;

        public Builder type(Type type)
        {
            this.type = type;
            return this;
        }

        public Builder intensity(Intensity intensity)
        {
            if (intensity == Intensity.CLEAR)
            {
                throw new IllegalArgumentException("A StormCell object must not have a CLEAR storm intensity!");
            }

            this.intensity = intensity;
            return this;
        }

        public Builder pos(double posX, double posZ)
        {
            this.posX = posX;
            this.posZ = posZ;
            return this;
        }

        public Builder vel(double velX, double velZ)
        {
            this.velX = velX;
            this.velZ = velZ;
            return this;
        }

        public Builder applyRadiusMultiplier(double radiusMultiplier)
        {
            this.radiusMultiplier = radiusMultiplier;
            return this;
        }

        public Storm build()
        {
            Random rand = new Random();

            double intensitySpan = this.intensity.maxIntensity() - this.intensity.minIntensity();
            double radiusSpan = this.type.maxRadius() - this.type.minRadius();
            return new Storm(
                    type,
                    rand.nextDouble(intensitySpan) + this.intensity.minIntensity(),
                    (rand.nextDouble(radiusSpan) + this.type.minRadius()) * this.radiusMultiplier,
                    this.posX,
                    this.posZ,
                    this.velX,
                    this.velZ);
        }

        public Storm buildExact(double intensity, double radius)
        {
            return new Storm(
                    this.type,
                    intensity,
                    radius,
                    this.posX,
                    this.posZ,
                    this.velX,
                    this.velZ);
        }
    }

    public enum Type implements StringRepresentable
    {
        MARITIME("Maritime",
                1000D,
                1800D,
                2.0D),
        OROGRAPHIC("Orographic",
                500D,
                900D,
                1.5D),
        SHOWER("Shower",
                250D,
                400D,
                35.D);

        private final String casedName;
        private final double minRadius;
        private final double maxRadius;
        private final double mountainDecayMultiplier;

        Type(String casedName,
             double minRadius,
             double maxRadius,
             double mountainDecayMultiplier)
        {
            this.casedName = casedName;
            this.minRadius = minRadius;
            this.maxRadius = maxRadius;
            this.mountainDecayMultiplier = mountainDecayMultiplier;
        }

        public String casedName()
        {
            return this.casedName;
        }

        public double minRadius()
        {
            return this.minRadius;
        }

        public double maxRadius()
        {
            return this.maxRadius;
        }

        public double mountainDecayMultiplier()
        {
            return this.mountainDecayMultiplier;
        }

        @Override
        public @NonNull String getSerializedName()
        {
            return this.casedName;
        }
    }

    public enum Intensity implements StringRepresentable
    {
        CLEAR("Clear",
                0.0D,
                0.0D),
        DRIZZLE("Drizzle",
                0.0D,
                0.25D),
        RAIN("Rain",
                0.25D,
                0.65D),
        DOWNPOUR("Downpour",
                0.65D,
                1D);

        private final String casedName;

        private final double minIntensity;
        private final double maxIntensity;

        // Note: Whenever referencing the StormIntensity enum, make sure the intensity being compared is between 0D and 1D.
        // Note: intensity in (minIntensity, maxIntensity].
        Intensity(String casedName,
                  double minIntensity,
                  double maxIntensity)
        {
            this.casedName = casedName;
            this.minIntensity = minIntensity;
            this.maxIntensity = maxIntensity;
        }

        public double minIntensity()
        {
            return this.minIntensity;
        }

        public double maxIntensity()
        {
            return this.maxIntensity;
        }

        public boolean hasIntensity(double intensity)
        {
            return this.minIntensity < intensity && intensity <= this.maxIntensity;
        }

        public String casedName()
        {
            return this.casedName;
        }

        @Override
        public @NonNull String getSerializedName()
        {
            return this.casedName;
        }
    }
}
