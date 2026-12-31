package data.sc1101rex.shiftsandshelters.math.general;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Predicate;

public final class GeneralMath
{
    private GeneralMath()
    {
        throw new UnsupportedOperationException("You may not instantiate GeneralMath as an object!");
    }

    public static double dist(double x1,
                              double z1,
                              double x2,
                              double z2)
    {
        return Math.sqrt(distSqr(x1, z1, x2, z2));
    }

    public static double distSqr(double x1,
                                 double z1,
                                 double x2,
                                 double z2)
    {
        double dx = x1 - x2;
        double dz = z1 - z2;

        return dx * dx + dz * dz;
    }

    public static double logistic(double maxCapacity,
                                  double x,
                                  double midpoint,
                                  double steepness)
    {
        return maxCapacity
                / (1 + Math.pow(Math.E,
                -steepness * (x - midpoint)));
    }

    public static int matchStateAround(final ServerLevel level,
                                       BlockPos centre,
                                       Predicate<BlockState> state,
                                       int sampleRadius)
    {
        int toReturn = 0;

        double radiusSqr = sampleRadius * sampleRadius;

        int lowerBoundX = centre.getX() - sampleRadius;
        int upperBoundX = centre.getX() + sampleRadius;

        int lowerBoundZ = centre.getZ() - sampleRadius;
        int upperBoundZ = centre.getZ() + sampleRadius;

        BlockPos.MutableBlockPos currentPos = new BlockPos.MutableBlockPos();
        for (int posX = lowerBoundX; posX <= upperBoundX; posX++)
        {
            for (int posZ = lowerBoundZ; posZ <= upperBoundZ; posZ++)
            {
                if (distSqr(centre.getX(), centre.getZ(), posX, posZ) > radiusSqr)
                {
                    continue;
                }

                currentPos.set(posX, centre.getY(), posZ);
                BlockState currentState = level.getBlockState(currentPos.immutable());
                if (state.test(currentState))
                {
                    toReturn++;
                }

                currentPos.setY(centre.getY() - 1);
                currentState = level.getBlockState(currentPos.immutable());
                if (state.test(currentState))
                {
                    toReturn++;
                }
            }
        }

        return toReturn;
    }
}
