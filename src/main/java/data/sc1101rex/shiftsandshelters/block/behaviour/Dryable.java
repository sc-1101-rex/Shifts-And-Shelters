package data.sc1101rex.shiftsandshelters.block.behaviour;

import data.sc1101rex.shiftsandshelters.world.storm.WorldStormManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;

public interface Dryable
{
    double DRY_CHANCE = 0.25D;

    default boolean attemptDry(ServerLevel level,
                               BlockPos pos,
                               RandomSource random)
    {
        // If we "chose" to dry this attempt
        // If we are not locally raining
        // If we can see daylight
        // If no fluid is above us
        return random.nextDouble() < DRY_CHANCE
                && WorldStormManager.getStormIntensityAt(pos.getX(), pos.getZ()) <= 0.0D
                && level.canSeeSky(pos.above())
                && level.getFluidState(pos.above()).isEmpty();
    }

    default void dry(ServerLevel level,
                     BlockPos pos,
                     BlockState state,
                     BooleanProperty wet)
    {
        // Skip if we either can't be WET
        // or is already !WET
        if (!state.hasProperty(wet) || !state.getValue(wet))
        {
            return;
        }

        level.setBlock(pos, state.setValue(wet, false), Block.UPDATE_ALL);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
    }

    default void dry(ServerLevel level,
                     BlockPos pos,
                     BlockState driedForm)
    {
        level.setBlock(pos, driedForm, Block.UPDATE_ALL);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(driedForm));
    }
}
