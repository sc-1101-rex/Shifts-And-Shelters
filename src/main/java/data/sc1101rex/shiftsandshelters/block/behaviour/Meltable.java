package data.sc1101rex.shiftsandshelters.block.behaviour;

import data.sc1101rex.shiftsandshelters.math.season.SeasonMath;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;

public interface Meltable
{
    double MELT_CHANCE = 0.25D;

    default boolean attemptMelt(ServerLevel level,
                                BlockPos pos,
                                RandomSource random)
    {
        double latitude = SeasonMath.computeLat(pos.getZ(), 0D);
        double baseTemperature = SeasonMath.computeBaseTemperatureAtLat(latitude);
        double seasonalTemperature = SeasonMath.computeSeasonPhaseTemperature(baseTemperature, latitude);
        double celsiusTemperature = SeasonMath.convertToCelsius(seasonalTemperature);

        return random.nextDouble() < MELT_CHANCE && celsiusTemperature >= 0.0D;
    }

    default void melt(ServerLevel level,
                      BlockPos pos,
                      BlockState state)
    {
        level.removeBlock(pos, false);
        level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(state));
    }

    default void meltLayer(ServerLevel level,
                           BlockPos pos,
                           BlockState state,
                           int layers)
    {
        int currentLayers = state.getValue(BlockStateProperties.LAYERS);
        int layersToRemove = currentLayers - layers;

        if (layersToRemove <= 0)
        {
            level.removeBlock(pos, false);
            level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(state));
            return;
        }

        level.setBlock(pos, state.setValue(BlockStateProperties.LAYERS, layersToRemove), Block.UPDATE_ALL);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
    }
}
