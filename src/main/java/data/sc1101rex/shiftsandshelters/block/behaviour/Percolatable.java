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

    default Optional<BlockPos> toPercolate(ServerLevel level,
                                           BlockPos pos,
                                           BlockState state,
                                           Property<T> property,
                                           T value,
                                           Direction[] neighbours,
                                           RandomSource random)
    {
        // Skip if we "chose" not to percolate this attempt
        if (random.nextDouble() > PERCOLATABLE_CHANCE)
        {
            return Optional.empty();
        }

        // Skip if we cannot legally percolate
        if (!state.hasProperty(property) || !this.isLegal(state.getValue(property), value))
        {
            return Optional.empty();
        }

        // Goes through each direction and pick one
        BlockPos.MutableBlockPos neighbourPos = new BlockPos.MutableBlockPos();
        for (Direction direction : neighbours)
        {
            neighbourPos.setWithOffset(pos, direction);
            BlockState neighbourBlockState = level.getBlockState(neighbourPos);

            if (neighbourBlockState.hasProperty(property)
                    && !neighbourBlockState.getValue(property).equals(value))
            {
                return Optional.of(neighbourPos.immutable());
            }
        }
        return Optional.empty();
    }

    default Optional<BlockPos> toPercolate(ServerLevel level,
                                           BlockPos pos,
                                           BlockState state,
                                           Property<T> property,
                                           T value,
                                           RandomSource random)
    {
        return this.toPercolate(level, pos, state, property, value, Direction.values(), random);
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

    boolean isLegal(T sourceValue, T targetValue);
}
