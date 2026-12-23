package data.sc1101rex.shiftsandshelters.world.storm;

import data.sc1101rex.shiftsandshelters.math.storm.StormMath;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;

import java.util.*;

public class WorldStormManager
{
    private static final List<StormCell> ACTIVE_STORM_CELLS = new ArrayList<>();
    private static final Map<UUID, Float> LAST_INTENSITY_SENT_TO_PLAYERS = new HashMap<>();
    private static final int REFRESH_INTERVAL_TICKS = 20;
    private static final float MIN_RAIN_LEVEL_CHANGE = 0.02F;

    public static void addStormCell(StormCell stormCell)
    {
        ACTIVE_STORM_CELLS.add(stormCell);
    }

    public static void wipeStormCells()
    {
        ACTIVE_STORM_CELLS.clear();
    }

    public static void updateStormCells(ServerLevel serverLevel, long deltaTicks)
    {
        for (StormCell stormCell : ACTIVE_STORM_CELLS)
        {
            StormMath.moveStormCell(stormCell, deltaTicks);

            BlockPos stormCentre = BlockPos.containing(stormCell.getPositionX(),
                    serverLevel.getSeaLevel(),
                    stormCell.getPositionZ());

            boolean isOverMountain = false;

            if (serverLevel.isLoaded(stormCentre))
            {
                isOverMountain = serverLevel.getBiome(stormCentre).is(BiomeTags.IS_MOUNTAIN);
            }

            StormMath.decayStormCell(stormCell, isOverMountain, deltaTicks);
        }
        ACTIVE_STORM_CELLS.removeIf(StormCell::isDissipated);
    }

    public static double getStormIntensityAt(double positionX, double positionZ)
    {
        double maxIntensity = StormMath.STORM_CELL_MIN_INTENSITY;

        for (StormCell stormCell : ACTIVE_STORM_CELLS)
        {
            double intensity = StormMath.computeStormIntensityAtPosition(positionX, positionZ, stormCell);
            maxIntensity = StormMath.fuseIntensities(maxIntensity, intensity);
        }

        return maxIntensity;
    }

    public static void updateStormOnClient(ServerLevel serverLevel)
    {
        if (serverLevel.getServer().getTickCount() % REFRESH_INTERVAL_TICKS != 0)
        {
            return;
        }

        for (ServerPlayer player : serverLevel.players())
        {
            float currentIntensity = (float) getStormIntensityAt(player.getX(), player.getZ());
            float lastIntensity = LAST_INTENSITY_SENT_TO_PLAYERS.getOrDefault(player.getUUID(), -1.0F);

            boolean significantIntensityChange = Math.abs(currentIntensity - lastIntensity) >= MIN_RAIN_LEVEL_CHANGE;
            boolean stormDissipated = (currentIntensity == 0.0F && lastIntensity > 0.0F);

            if (significantIntensityChange || stormDissipated)
            {
                LAST_INTENSITY_SENT_TO_PLAYERS.put(player.getUUID(), currentIntensity);
                player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.RAIN_LEVEL_CHANGE,
                        currentIntensity));

                float thunderLevel = StormMath.computeThunderLevel(currentIntensity);
                player.connection.send(
                        new ClientboundGameEventPacket(ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE,
                                thunderLevel));
            }
        }
    }

    public static void removeByUUID(UUID uuid)
    {
        LAST_INTENSITY_SENT_TO_PLAYERS.remove(uuid);
    }
}
