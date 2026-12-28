package data.sc1101rex.shiftsandshelters.math.storm;

import data.sc1101rex.shiftsandshelters.world.storm.StormCell;
import data.sc1101rex.shiftsandshelters.world.storm.StormIntensityEnum;
import data.sc1101rex.shiftsandshelters.world.storm.StormTypeEnum;
import net.minecraft.server.level.ServerPlayer;

import java.util.Locale;

public final class StormMath
{
    private static final double STORM_CELL_DECAY_RATE = 0.0001D;

    public static final double STORM_CELL_MIN_INTENSITY = 0.0D;
    public static final double STORM_CELL_MAX_INTENSITY = 1.0D;

    private StormMath()
    {
        throw new UnsupportedOperationException("You may not instantiate StormMath as an object!");
    }

    public static double computeStormDistanceFromPlayer(final ServerPlayer player, StormCell stormCell)
    {
        double playerX = player.getX();
        double playerZ = player.getZ();

        return computeStormDistanceFromPosition(playerX, playerZ, stormCell);
    }

    public static double computeStormDistanceFromPosition(double positionX, double positionZ, StormCell stormCell)
    {
        double stormX = stormCell.getPositionX();
        double stormZ = stormCell.getPositionZ();

        return computeDistance(positionX, positionZ, stormX, stormZ);
    }

    public static double computeStormIntensityAtPlayer(final ServerPlayer player, StormCell stormCell)
    {
        double playerX = player.getX();
        double playerZ = player.getZ();

        return computeStormIntensityAtPosition(playerX, playerZ, stormCell);
    }

    public static double computeStormIntensityAtPosition(double positionX, double positionZ, StormCell stormCell)
    {
        double intensity = stormCell.getIntensity();
        double distance = computeStormDistanceFromPosition(positionX, positionZ, stormCell);
        return intensity * computeRadialFalloff(distance, stormCell);
    }

    public static StormIntensityEnum classifyIntensity(double intensity)
    {
        double clampedIntensity = Math.clamp(intensity, STORM_CELL_MIN_INTENSITY, STORM_CELL_MAX_INTENSITY);
        for (StormIntensityEnum stormIntensity : StormIntensityEnum.values())
        {
            if (stormIntensity.containsIntensity(clampedIntensity))
            {
                return stormIntensity;
            }
        }
        return StormIntensityEnum.DOWNPOUR;
    }

    public static double fuseIntensities(double... intensities)
    {
        double maxIntensity = 0.0D;
        for (double intensity : intensities)
        {
            if (intensity > maxIntensity)
            {
                maxIntensity = intensity;
            }
        }

        return Math.clamp(maxIntensity, STORM_CELL_MIN_INTENSITY, STORM_CELL_MAX_INTENSITY);
    }

    public static void moveStormCell(StormCell stormCell, long deltaTicks)
    {
        double stormPositionX = stormCell.getPositionX();
        double stormPositionZ = stormCell.getPositionZ();

        double stormVelocityX = stormCell.getVelocityX();
        double stormVelocityZ = stormCell.getVelocityZ();

        stormCell.setPositionX(stormPositionX + stormVelocityX * deltaTicks);
        stormCell.setPositionZ(stormPositionZ + stormVelocityZ * deltaTicks);
    }

    public static void decayStormCell(StormCell stormCell, boolean isOverMountain, long deltaTicks)
    {
        double toDecay = isOverMountain ? stormCell.getType().getMountainDecayMultiplier() : 0.25D;
        double lastIntensity = stormCell.getIntensity();

        toDecay *= STORM_CELL_DECAY_RATE;

        double change = Math.clamp(
                lastIntensity - toDecay * deltaTicks,
                STORM_CELL_MIN_INTENSITY,
                STORM_CELL_MAX_INTENSITY);

        if (change <= 0D)
        {
            stormCell.setDissipated(true);
        }

        stormCell.setIntensity(change);
    }

    public static double computeDistance(double x1, double z1, double x2, double z2)
    {
        return Math.hypot(x1 - x2, z1 - z2);
    }

    public static double computeRadialFalloff(double distance, StormCell stormCell)
    {
        double radius = stormCell.getRadius();

        if (radius <= 0D)
        {
            return STORM_CELL_MIN_INTENSITY;
        }

        // ratio computation can be swapped in the future.
        double ratio = distance / radius;

        if (ratio >= 1D)
        {
            return STORM_CELL_MIN_INTENSITY;
        }

        return Math.clamp(1D - ratio, STORM_CELL_MIN_INTENSITY, STORM_CELL_MAX_INTENSITY);
    }

    public static float computeThunderLevel(float currentIntensity)
    {
        float threshold = (float) StormIntensityEnum.DOWNPOUR.getMinIntensity();
        float thunderLevel = (currentIntensity - threshold) / ((float) STORM_CELL_MAX_INTENSITY - threshold);

        return Math.clamp(thunderLevel, (float) STORM_CELL_MIN_INTENSITY, (float) STORM_CELL_MAX_INTENSITY);
    }

    public static StormTypeEnum getStormTypeByName(String name)
    {
        for (StormTypeEnum type : StormTypeEnum.values())
        {
            if (name.equalsIgnoreCase(type.getName()))
            {
                return type;
            }
        }
        throw new IllegalArgumentException("The name " + name + " does not correspond to any Storm Type!");
    }

    public static StormIntensityEnum getStormIntensityByName(String name)
    {
        for (StormIntensityEnum intensity : StormIntensityEnum.values())
        {
            if (name.equalsIgnoreCase(intensity.getName()))
            {
                return intensity;
            }
        }
        throw new IllegalArgumentException("The name " + name + " does not correspond to any Storm Intensity!");
    }
}
