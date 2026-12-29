package data.sc1101rex.shiftsandshelters.block.behaviour;

import data.sc1101rex.shiftsandshelters.block.ModBlocks;
import data.sc1101rex.shiftsandshelters.block.SoilBlock;
import data.sc1101rex.shiftsandshelters.block.tag.ModBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class RandomTickDispatcher
{
    private static final Dryable VANILLA_DRYABLE = new Dryable() {};
    private static final Soakable VANILLA_SOAKABLE = new Soakable() {};
    private static final Meltable VANILLA_MELTABLE = new Meltable() {};

    private RandomTickDispatcher()
    {
        throw new UnsupportedOperationException("You may not instantiate RandomTickDispatcher as an object!");
    }


    public static void bulkTick(BlockState state,
                                ServerLevel level,
                                BlockPos pos,
                                RandomSource random)
    {
        if (state.is(ModBlockTags.DRYABLE) && VANILLA_DRYABLE.attemptDry(level, pos, random))
        {
            dryThisBlock(state, level, pos, random);
            return;
        }

        if (state.is(ModBlockTags.SOAKABLE) && VANILLA_SOAKABLE.attemptSoak(level, pos, random))
        {
            soakThisBlock(state, level, pos, random);
            return;
        }

        if (state.is(ModBlockTags.MELTABLE) && VANILLA_MELTABLE.attemptMelt(level, pos, random))
        {
            meltThisBlock(state, level, pos, random);
        }
    }

    public static void dryThisBlock(BlockState state,
                                    ServerLevel level,
                                    BlockPos pos,
                                    RandomSource random)
    {
        // 15% of becoming dirt
        if (state.is(Blocks.MUD) && random.nextDouble() < 0.15D)
        {
            VANILLA_DRYABLE.dry(level, pos, Blocks.DIRT.defaultBlockState());
        }
    }

    public static void soakThisBlock(BlockState state,
                                     ServerLevel level,
                                     BlockPos pos,
                                     RandomSource random)
    {
        if (state.getBlock() instanceof SoilBlock soil)
        {
            soil.soak(level, pos, state, SoilBlock.WET);
            return;
        }

        BlockState candidateSoilState = SoilBlock.updateDistance(
                ModBlocks.SOIL.defaultBlockState().setValue(SoilBlock.WET, true),
                level,
                pos);

        // 5% chance of becoming Soil if connected to a local Log
        if (candidateSoilState.getValue(SoilBlock.DISTANCE) < SoilBlock.MAX_DISTANCE_FROM_A_LOG
                && random.nextDouble() < 0.05D)
        {
            VANILLA_SOAKABLE.soak(level, pos, candidateSoilState);
            return;
        }

        if (state.is(Blocks.GRASS_BLOCK))
        {
            return;
        }

        // 5% chance of becoming Mud
        if (random.nextDouble() < 0.05D)
        {
            VANILLA_SOAKABLE.soak(level, pos, Blocks.MUD.defaultBlockState());
        }
    }

    public static void meltThisBlock(BlockState state,
                                     ServerLevel level,
                                     BlockPos pos,
                                     RandomSource random)
    {
        BlockState belowState = level.getBlockState(pos.below());

        if (state.is(Blocks.SNOW))
        {
            VANILLA_MELTABLE.meltLayer(level, pos, state, 1);

            if (belowState.is(ModBlockTags.SOAKABLE))
            {
                soakThisBlock(belowState, level, pos.below(), random);
            }

            return;
        }

        VANILLA_MELTABLE.melt(level, pos, state);

        if (belowState.is(ModBlockTags.SOAKABLE))
        {
            soakThisBlock(belowState, level, pos.below(), random);
        }
    }
}
