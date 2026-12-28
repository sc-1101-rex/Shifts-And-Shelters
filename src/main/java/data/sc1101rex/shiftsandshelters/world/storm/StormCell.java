package data.sc1101rex.shiftsandshelters.world.storm;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import data.sc1101rex.shiftsandshelters.math.season.SeasonMath;

import java.util.Random;

public class StormCell
{
    private final StormTypeEnum type;
    private double intensity;
    private final double radius;
    private double positionX;
    private double positionZ;
    private double velocityX;
    private double velocityZ;
    private boolean isDissipated;

    public static final Codec<StormCell> CODEC = RecordCodecBuilder.create(stormCellInstance ->
            stormCellInstance.group(
                    Codec.STRING.xmap(StormTypeEnum::valueOf, Enum::name)
                            .fieldOf("type")
                            .forGetter(StormCell::getType),
                    Codec.DOUBLE.fieldOf("intensity").forGetter(StormCell::getIntensity),
                    Codec.DOUBLE.fieldOf("radius").forGetter(StormCell::getRadius),
                    Codec.DOUBLE.fieldOf("position_x").forGetter(StormCell::getPositionX),
                    Codec.DOUBLE.fieldOf("position_z").forGetter(StormCell::getPositionZ),
                    Codec.DOUBLE.fieldOf("velocity_x").forGetter(StormCell::getVelocityX),
                    Codec.DOUBLE.fieldOf("velocity_z").forGetter(StormCell::getVelocityZ)
            ).apply(stormCellInstance, (type,
                                        intensity,
                                        radius,
                                        positionX,
                                        positionZ,
                                        velocityX,
                                        velocityZ) ->
                    new Builder()
                        .type(type)
                        .position(positionX, positionZ)
                        .velocity(velocityX, velocityZ)
                        .buildExact(intensity, radius)));

    private StormCell(StormTypeEnum type,
                      double intensity,
                      double radius,
                      double positionX,
                      double positionZ,
                      double velocityX,
                      double velocityZ)
    {
        this.type = type;
        this.intensity = intensity;
        this.radius = radius;
        this.positionX = positionX;
        this.positionZ = positionZ;
        this.velocityX = velocityX;
        this.velocityZ = velocityZ;
        this.isDissipated = false;
    }

    public StormTypeEnum getType()
    {
        return this.type;
    }

    public double getIntensity()
    {
        return this.intensity;
    }

    public void setIntensity(double intensity)
    {
        this.intensity = intensity;
    }

    public double getRadius()
    {
        return this.radius;
    }

    public double getPositionX()
    {
        return this.positionX;
    }

    public void setPositionX(double positionX)
    {
        this.positionX = positionX;
    }

    public double getPositionZ()
    {
        return this.positionZ;
    }

    public void setPositionZ(double positionZ)
    {
        this.positionZ = positionZ;
    }

    public double getVelocityX()
    {
        return this.velocityX;
    }

    public void setVelocityX(double velocityX)
    {
        this.velocityX = velocityX;
    }

    public double getVelocityZ()
    {
        return this.velocityZ;
    }

    public void setVelocityZ(double velocityZ)
    {
        this.velocityZ = velocityZ;
    }

    public boolean isDissipated()
    {
        return this.isDissipated;
    }

    public void setDissipated(boolean isDissipated)
    {
        this.isDissipated = isDissipated;
    }

    public static class Builder
    {
        private StormTypeEnum type = StormTypeEnum.OROGRAPHIC;
        private StormIntensityEnum intensity = StormIntensityEnum.DRIZZLE;
        private double positionX = 0D;
        private double positionZ = 0D;
        private double velocityX = 0D;
        private double velocityZ = 0D;
        private double radiusMultiplier = 1D;

        public Builder type(StormTypeEnum type)
        {
            this.type = type;
            return this;
        }

        public Builder intensity(StormIntensityEnum intensity)
        {
            if (intensity == StormIntensityEnum.CLEAR)
            {
                throw new IllegalArgumentException("A StormCell object must not have a CLEAR storm intensity!");
            }

            this.intensity = intensity;
            return this;
        }

        public Builder position(double positionX, double positionZ)
        {
            this.positionX = positionX;
            this.positionZ = positionZ;
            return this;
        }

        public Builder velocity(double velocityX, double velocityZ)
        {
            this.velocityX = velocityX;
            this.velocityZ = velocityZ;
            return this;
        }

        public Builder applyRadiusMultiplier(double radiusMultiplier)
        {
            this.radiusMultiplier = radiusMultiplier;
            return this;
        }

        public StormCell build()
        {
            Random rand = new Random();

            double intensitySpan = this.intensity.getMaxIntensity() - this.intensity.getMinIntensity();
            double radiusSpan = this.type.getMaxRadius() - this.type.getMinRadius();
            return new StormCell(
                    type,
                    rand.nextDouble(intensitySpan) + this.intensity.getMinIntensity(),
                    (rand.nextDouble(radiusSpan) + this.type.getMinRadius()) * this.radiusMultiplier,
                    this.positionX,
                    this.positionZ,
                    this.velocityX,
                    this.velocityZ);
        }

        public StormCell buildExact(double intensity, double radius)
        {
            return new StormCell(
                    this.type,
                    intensity,
                    radius,
                    this.positionX,
                    this.positionZ,
                    this.velocityX,
                    this.velocityZ);
        }
    }
}
