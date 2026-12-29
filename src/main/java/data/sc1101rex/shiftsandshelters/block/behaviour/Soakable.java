package data.sc1101rex.shiftsandshelters.block.behaviour;

import data.sc1101rex.shiftsandshelters.world.storm.WorldStormManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;

public interface Soakable
{
    double SOAK_CHANCE = 0.25D;

    default boolean attemptSoak(ServerLevel level,
                                BlockPos pos,
                                RandomSource random)
    {
        // If we "chose" to soak this attempt
        // If we are locally raining
        // or If some kind of fluid is above us
        // or If snow or ice just melted
        return random.nextDouble() < SOAK_CHANCE
                && (WorldStormManager.getStormIntensityAt(pos.getX(), pos.getZ()) > 0.0D
                || !level.getFluidState(pos.above()).isEmpty());
    }

    default void soak(ServerLevel level,
                      BlockPos pos,
                      BlockState state,
                      BooleanProperty wet)
    {
        // Skip if we either can't be WET
        // or is already WET
        if (!state.hasProperty(wet) || state.getValue(wet))
        {
            return;
        }

        level.setBlock(pos, state.setValue(wet, true), Block.UPDATE_ALL);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
    }

    default void soak(ServerLevel level,
                      BlockPos pos,
                      BlockState soakedForm)
    {
        level.setBlock(pos, soakedForm, Block.UPDATE_ALL);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(soakedForm));
    }
}
