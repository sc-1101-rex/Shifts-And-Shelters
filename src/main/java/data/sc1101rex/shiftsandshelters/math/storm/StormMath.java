package data.sc1101rex.shiftsandshelters.math.storm;

import data.sc1101rex.shiftsandshelters.world.storm.Storm;
import net.minecraft.server.level.ServerPlayer;

public final class StormMath
{
    private static final double STORM_CELL_DECAY_RATE = 0.0001D;

    public static final double STORM_CELL_MIN_INTENSITY = 0.0D;
    public static final double STORM_CELL_MAX_INTENSITY = 1.0D;

    private StormMath()
    {
        throw new UnsupportedOperationException("You may not instantiate StormMath as an object!");
    }

    public static double distFromPlayer(final ServerPlayer player,
                                        Storm storm)
    {
        double playerX = player.getX();
        double playerZ = player.getZ();

        return distFrom(playerX, playerZ, storm);
    }

    public static double distFrom(double posX,
                                  double posZ,
                                  Storm storm)
    {
        double stormX = storm.posX();
        double stormZ = storm.posZ();

        return dist(posX, posZ, stormX, stormZ);
    }

    public static double intensityAtPlayer(final ServerPlayer player,
                                           Storm storm)
    {
        double playerX = player.getX();
        double playerZ = player.getZ();

        return intensityAt(playerX, playerZ, storm);
    }

    public static double intensityAt(double posX,
                                     double posZ,
                                     Storm storm)
    {
        double intensity = storm.intensity();
        double dist = distFrom(posX, posZ, storm);
        return intensity * radialFalloff(dist, storm);
    }

    public static Storm.Intensity classifyIntensity(double intensityValue)
    {
        double clampedIntensity = Math.clamp(intensityValue, STORM_CELL_MIN_INTENSITY, STORM_CELL_MAX_INTENSITY);
        for (Storm.Intensity intensity : Storm.Intensity.values())
        {
            if (intensity.hasIntensity(clampedIntensity))
            {
                return intensity;
            }
        }
        return Storm.Intensity.DOWNPOUR;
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

    public static void move(Storm storm,
                            long deltaTicks)
    {
        double stormPositionX = storm.posX();
        double stormPositionZ = storm.posZ();

        double stormVelocityX = storm.velX();
        double stormVelocityZ = storm.velZ();

        storm.setPosX(stormPositionX + stormVelocityX * deltaTicks);
        storm.setPosZ(stormPositionZ + stormVelocityZ * deltaTicks);
    }

    public static void decay(Storm storm,
                             boolean isOverMountain,
                             long deltaTicks)
    {
        double toDecay = isOverMountain ? storm.type().mountainDecayMultiplier() : 0.25D;
        double lastIntensity = storm.intensity();

        toDecay *= STORM_CELL_DECAY_RATE;

        double change = Math.clamp(lastIntensity - toDecay * deltaTicks,
                STORM_CELL_MIN_INTENSITY,
                STORM_CELL_MAX_INTENSITY);

        if (change <= 0D)
        {
            storm.setDissipated(true);
        }

        storm.setIntensity(change);
    }

    public static double dist(double x1,
                                  double z1,
                                  double x2,
                                  double z2)
    {
        return Math.hypot(x1 - x2, z1 - z2);
    }

    public static double radialFalloff(double dist,
                                       Storm storm)
    {
        double radius = storm.radius();

        if (radius <= 0D)
        {
            return STORM_CELL_MIN_INTENSITY;
        }

        // ratio computation can be swapped in the future.
        double ratio = dist / radius;

        if (ratio >= 1D)
        {
            return STORM_CELL_MIN_INTENSITY;
        }

        return Math.clamp(1D - ratio, STORM_CELL_MIN_INTENSITY, STORM_CELL_MAX_INTENSITY);
    }

    public static float thunderLevel(float currentIntensity)
    {
        float threshold = (float) Storm.Intensity.DOWNPOUR.minIntensity();
        float thunderLevel = (currentIntensity - threshold) / ((float) STORM_CELL_MAX_INTENSITY - threshold);

        return Math.clamp(thunderLevel, (float) STORM_CELL_MIN_INTENSITY, (float) STORM_CELL_MAX_INTENSITY);
    }

    public static Storm.Type typeByName(String name)
    {
        for (Storm.Type type : Storm.Type.values())
        {
            if (name.equalsIgnoreCase(type.casedName()))
            {
                return type;
            }
        }
        throw new IllegalArgumentException("The name " + name + " does not correspond to any Storm Type!");
    }

    public static Storm.Intensity intensityByName(String name)
    {
        for (Storm.Intensity intensity : Storm.Intensity.values())
        {
            if (name.equalsIgnoreCase(intensity.casedName()))
            {
                return intensity;
            }
        }
        throw new IllegalArgumentException("The name " + name + " does not correspond to any Storm Intensity!");
    }
}
