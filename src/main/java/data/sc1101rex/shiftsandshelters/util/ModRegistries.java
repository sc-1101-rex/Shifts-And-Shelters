package data.sc1101rex.shiftsandshelters.util;

import data.sc1101rex.shiftsandshelters.command.season.SeasonCommand;
import data.sc1101rex.shiftsandshelters.command.season.debug.SeasonDebugGetCommand;
import data.sc1101rex.shiftsandshelters.command.season.debug.SeasonDebugSetCommand;
import data.sc1101rex.shiftsandshelters.world.season.WorldSeasonManager;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

public class ModRegistries
{
    public static void registerModUtils()
    {
        registerCommands();
        registerSeasonClock();
        registerSeasonInfoDisplay();
    }

    private static void registerCommands()
    {
        CommandRegistrationCallback.EVENT.register(SeasonDebugGetCommand::register);
        CommandRegistrationCallback.EVENT.register(SeasonDebugSetCommand::register);

        CommandRegistrationCallback.EVENT.register(SeasonCommand::register);
    }

    private static void registerSeasonClock()
    {
        ServerLifecycleEvents.SERVER_STARTED.register(WorldSeasonManager::loadFromServer);
    }

    private static void registerSeasonInfoDisplay()
    {
        ServerTickEvents.END_SERVER_TICK.register(SeasonInfoDisplay::displaySeasonInfo);
        ServerPlayConnectionEvents.DISCONNECT.register(((listener, server) ->
                SeasonInfoDisplay.removeByUUID(listener.player.getUUID())));
    }
}
