package data.sc1101rex.shiftsandshelters.util;

import data.sc1101rex.shiftsandshelters.math.SeasonEnum;
import data.sc1101rex.shiftsandshelters.math.SeasonMath;
import data.sc1101rex.shiftsandshelters.math.SeasonPhaseEnum;
import net.minecraft.ChatFormatting;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class SeasonInfoDisplay
{
    private static final Set<UUID> ENABLED_PLAYERS = new HashSet<>();
    private static final int REFRESH_INTERVAL_TICKS = 20;

    public static boolean toggleByUUID(UUID uuid)
    {
        if (ENABLED_PLAYERS.remove(uuid))
        {
            return false;
        }

        return ENABLED_PLAYERS.add(uuid);
    }

    public static void removeByUUID(UUID uuid)
    {
        ENABLED_PLAYERS.remove(uuid);
    }

    public static void displaySeasonInfo(MinecraftServer server)
    {
        if (server.getTickCount() % REFRESH_INTERVAL_TICKS != 0)
        {
            return;
        }

        for (UUID uuid : ENABLED_PLAYERS)
        {
            ServerPlayer player = server.getPlayerList().getPlayer(uuid);

            if (player == null)
            {
                continue;
            }

            double temperature = SeasonMath.computeTemperatureAtPlayer(player);
            double humidity = SeasonMath.computeHumidityAtPlayer(player);

            SeasonEnum currentSeason = SeasonMath.getCurrentSeason();
            SeasonPhaseEnum currentSeasonPhase = SeasonMath.getCurrentSeasonPhase();

            player.sendOverlayMessage(SystemMessageFormatting.seasonInfoOverlay(
                    temperature,
                    humidity,
                    currentSeasonPhase,
                    currentSeason));
        }
    }
}
