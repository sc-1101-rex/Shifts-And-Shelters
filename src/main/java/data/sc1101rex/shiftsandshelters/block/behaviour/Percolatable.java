package data.sc1101rex.shiftsandshelters.block.behaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.Optional;

public interface Percolatable<T extends Comparable<T>>
{
    double PERCOLATABLE_CHANCE = 0.25D;

    default Optional<BlockPos> findPercolationTarget(ServerLevel level,
                                                     BlockPos pos,
                                                     BlockState state,
                                                     Property<T> toPercolate,
                                                     T value,
                                                     Direction[] legalNeighbours,
                                                     RandomSource random)
    {
        // Skip if we "chose" not to percolate this attempt
        if (random.nextDouble() > PERCOLATABLE_CHANCE)
        {
            return Optional.empty();
        }

        // Skip if we cannot legally percolate
        if (!state.hasProperty(toPercolate) || !this.checkLegalPercolation(state.getValue(toPercolate), value))
        {
            return Optional.empty();
        }

        // Goes through each direction and pick one
        BlockPos.MutableBlockPos neighbourPos = new BlockPos.MutableBlockPos();
        for (Direction direction : legalNeighbours)
        {
            neighbourPos.setWithOffset(pos, direction);
            BlockState neighbourBlockState = level.getBlockState(neighbourPos);

            if (neighbourBlockState.hasProperty(toPercolate)
                    && !neighbourBlockState.getValue(toPercolate).equals(value))
            {
                return Optional.of(neighbourPos.immutable());
            }
        }
        return Optional.empty();
    }

    default Optional<BlockPos> findPercolationTarget(ServerLevel level,
                                                     BlockPos pos,
                                                     BlockState state,
                                                     Property<T> toPercolate,
                                                     T value,
                                                     RandomSource random)
    {
        return this.findPercolationTarget(level, pos, state, toPercolate, value, Direction.values(), random);
    }

    default void percolate(ServerLevel level,
                           BlockPos targetPos,
                           BlockState state,
                           Property<T> toPercolate,
                           T value)
    {
        // Skip if we don't have that specific property (Should be stolen from BlockStateProperties.java)
        // or if property values match
        if (!state.hasProperty(toPercolate) || state.getValue(toPercolate).equals(value))
        {
            return;
        }

        level.setBlock(targetPos, state.setValue(toPercolate, value), Block.UPDATE_ALL);
    }

    boolean checkLegalPercolation(T sourceValue, T targetValue);
}
