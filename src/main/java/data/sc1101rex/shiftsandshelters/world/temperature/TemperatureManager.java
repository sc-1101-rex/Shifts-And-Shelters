package data.sc1101rex.shiftsandshelters.world.temperature;

import data.sc1101rex.shiftsandshelters.block.ModBlocks;
import data.sc1101rex.shiftsandshelters.block.SoilBlock;
import data.sc1101rex.shiftsandshelters.math.general.GeneralMath;
import data.sc1101rex.shiftsandshelters.math.season.SeasonMath;
import data.sc1101rex.shiftsandshelters.math.temperature.TemperatureMath;
import data.sc1101rex.shiftsandshelters.world.season.Season;
import data.sc1101rex.shiftsandshelters.world.season.SeasonManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public class TemperatureManager
{
    public static double tempInCAtPlayer(final ServerPlayer player)
    {
        return tempInCAt(player.level(), player.blockPosition());
    }

    public static double tempInFAtPlayer(final ServerPlayer player)
    {
        return TemperatureMath.toF(tempInCAtPlayer(player));
    }

    public static double tempInCAt(final ServerLevel level,
                                   BlockPos pos)
    {
        double lat = SeasonMath.zToLatitude(pos.getZ(), 0D);
        double baseTemp = TemperatureMath.tempAtLat(lat);
        double seasonalTemp = TemperatureMath.seasonalTempAtLat(baseTemp, lat);
        double tempInC = TemperatureMath.toC(seasonalTemp);

        double springThawing = springThawing(level, pos);

        return tempInC - springThawing;
    }

    private static double springThawing(final ServerLevel level,
                                        BlockPos pos)
    {
        if (SeasonManager.currentSeason() != Season.SPRING)
        {
            return 0.0D;
        }

        double thawEffect = TemperatureMath.thawCoolingInC(
                GeneralMath.matchStateAround(level,
                        pos,
                        state ->
                                state.is(ModBlocks.SOIL) && state.getValue(SoilBlock.WET),
                        2));
        double springProgress = Math.clamp(SeasonManager.currentProgress() * 4,
                SeasonMath.MIN_T,
                SeasonMath.MAX_T);

        return (1 - springProgress) * thawEffect;
    }
}
