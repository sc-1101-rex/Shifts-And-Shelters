package data.sc1101rex.shiftsandshelters.storm;

import data.sc1101rex.shiftsandshelters.math.storm.StormIntensityEnum;
import data.sc1101rex.shiftsandshelters.math.storm.StormTypeEnum;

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

        public StormCell build()
        {
            Random rand = new Random();

            double intensitySpan = this.intensity.getMaxIntensity() - this.intensity.getMinIntensity();
            double radiusSpan = this.type.getMaxRadius() - this.type.getMinRadius();
            return new StormCell(
                    type,
                    rand.nextDouble(intensitySpan) + this.intensity.getMinIntensity(),
                    rand.nextDouble(radiusSpan) + this.type.getMinRadius(),
                    this.positionX,
                    this.positionZ,
                    this.velocityX,
                    this.velocityZ);
        }
    }
}
