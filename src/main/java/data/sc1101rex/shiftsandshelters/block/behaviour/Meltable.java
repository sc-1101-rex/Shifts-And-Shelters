package data.sc1101rex.shiftsandshelters.block.behaviour;

import data.sc1101rex.shiftsandshelters.math.season.SeasonMath;
import data.sc1101rex.shiftsandshelters.math.temperature.TemperatureMath;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;

public interface Meltable
{
    double MELT_CHANCE = 0.25D;

    default boolean canMelt(ServerLevel level,
                            BlockPos pos,
                            RandomSource random)
    {
        double lat = SeasonMath.zToLatitude(pos.getZ(), 0D);
        double temp = TemperatureMath.tempAtLat(lat);
        double seasonalTemp = TemperatureMath.seasonalTempAtLat(temp, lat);
        double tempInCelsius = TemperatureMath.toC(seasonalTemp);

        return random.nextDouble() < MELT_CHANCE && tempInCelsius >= 0.0D;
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
        int lastLayers = state.getValue(BlockStateProperties.LAYERS);
        int nowLayers = lastLayers - layers;

        if (nowLayers <= 0)
        {
            level.removeBlock(pos, false);
            level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(state));
            return;
        }

        level.setBlock(pos, state.setValue(BlockStateProperties.LAYERS, nowLayers), Block.UPDATE_ALL);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
    }
}
