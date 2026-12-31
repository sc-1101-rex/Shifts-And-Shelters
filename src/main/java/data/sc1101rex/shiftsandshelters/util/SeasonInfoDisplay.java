package data.sc1101rex.shiftsandshelters.util;

import data.sc1101rex.shiftsandshelters.math.humidity.HumidityMath;
import data.sc1101rex.shiftsandshelters.math.temperature.TemperatureMath;
import data.sc1101rex.shiftsandshelters.world.season.Season;
import data.sc1101rex.shiftsandshelters.world.season.SeasonManager;
import data.sc1101rex.shiftsandshelters.world.temperature.TemperatureManager;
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

            double temperature = TemperatureManager.tempInCAtPlayer(player);
            double humidity = HumidityMath.seasonalHumidityAtPlayer(player);

            Season currentSeason = SeasonManager.currentSeason();
            Season.Phase currentSeasonPhase = SeasonManager.currentPhase();

            player.sendOverlayMessage(SystemMessageFormatting.seasonInfoOverlay(
                    temperature,
                    humidity,
                    currentSeasonPhase,
                    currentSeason));
        }
    }
}
