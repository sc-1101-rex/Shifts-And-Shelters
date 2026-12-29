package data.sc1101rex.shiftsandshelters.block;

import data.sc1101rex.shiftsandshelters.block.behaviour.BooleanPercolatable;
import data.sc1101rex.shiftsandshelters.block.behaviour.Dryable;
import data.sc1101rex.shiftsandshelters.block.behaviour.Soakable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import org.jspecify.annotations.Nullable;

public class SoilBlock extends Block implements Dryable, Soakable, BooleanPercolatable
{
    public static final BooleanProperty WET = BooleanProperty.create("wet");
    public static final IntegerProperty DISTANCE = BlockStateProperties.DISTANCE;

    public static final int MAX_DISTANCE_FROM_A_LOG = 7;

    public SoilBlock(Properties properties)
    {
        super(properties);

        // When Grass / Dirt become Soil, it'll change WET to true
        this.registerDefaultState(this.getStateDefinition().any()
                .setValue(WET, false)
                .setValue(DISTANCE, MAX_DISTANCE_FROM_A_LOG));
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state)
    {
        // When we are WET, we get to be Dryable and Percolatable
        // When we are !WET, we get to be Soakable
        return true;
    }

    @Override
    protected void randomTick(BlockState state,
                              ServerLevel level,
                              BlockPos pos,
                              RandomSource random)
    {
        if (state.getValue(WET) && this.attemptDry(level, pos, random))
        {
            this.dry(level, pos, state, WET);
            return;
        }

        if (!state.getValue(WET) && this.attemptSoak(level, pos, random))
        {
            this.soak(level, pos, state, WET);
            return;
        }

        if (state.getValue(WET))
        {
            this.findPercolationTarget(level, pos, state, WET, state.getValue(WET), random)
                    .ifPresent(neighbourPos ->
                            this.percolate(
                                    level,
                                    neighbourPos,
                                    level.getBlockState(neighbourPos),
                                    WET,
                                    state.getValue(WET)));
        }
    }

    @Override
    protected void tick(BlockState state,
                        ServerLevel level,
                        BlockPos pos,
                        RandomSource random)
    {
        level.setBlock(pos, updateDistance(state, level, pos), Block.UPDATE_ALL);
    }

    private static BlockState updateDistance(final BlockState state,
                                             final LevelAccessor level,
                                             final BlockPos pos)
    {
        int newDistance = MAX_DISTANCE_FROM_A_LOG;
        BlockPos.MutableBlockPos neighbourPos = new BlockPos.MutableBlockPos();

        for (Direction direction : Direction.values())
        {
            neighbourPos.setWithOffset(pos, direction);
            newDistance = Math.min(newDistance, getDistanceAt(level.getBlockState(neighbourPos)) + 1);
            if (newDistance == 1)
            {
                break;
            }
        }

        return state.setValue(DISTANCE, newDistance);
    }

    private static int getDistanceAt(BlockState neighbour)
    {
        if (neighbour.is(BlockTags.LOGS))
        {
            return 0;
        }

        if (neighbour.getBlock() instanceof SoilBlock)
        {
            return neighbour.getValue(DISTANCE);
        }

        return MAX_DISTANCE_FROM_A_LOG;
    }

    @Override
    protected BlockState updateShape(BlockState state,
                                     LevelReader level,
                                     ScheduledTickAccess ticks,
                                     BlockPos pos,
                                     Direction directionToNeighbour,
                                     BlockPos neighbourPos,
                                     BlockState neighbourState,
                                     RandomSource random)
    {
        if (getDistanceAt(neighbourState) != 7 || state.getValue(DISTANCE) != 7)
        {
            ticks.scheduleTick(pos, this, 1);
        }

        return state;
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context)
    {
        return updateDistance(this.defaultBlockState(), context.getLevel(), context.getClickedPos());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(WET, DISTANCE);
    }
}
