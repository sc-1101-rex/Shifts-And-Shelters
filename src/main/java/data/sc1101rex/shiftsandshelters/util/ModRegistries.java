package data.sc1101rex.shiftsandshelters.util;

import data.sc1101rex.shiftsandshelters.command.SeasonCommand;
import data.sc1101rex.shiftsandshelters.command.debug.GetDebugCommand;
import data.sc1101rex.shiftsandshelters.command.debug.SetDebugCommand;
import data.sc1101rex.shiftsandshelters.math.season.WorldSeasonClock;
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
        CommandRegistrationCallback.EVENT.register(GetDebugCommand::register);
        CommandRegistrationCallback.EVENT.register(SetDebugCommand::register);

        CommandRegistrationCallback.EVENT.register(SeasonCommand::register);
    }

    private static void registerSeasonClock()
    {
        ServerLifecycleEvents.SERVER_STARTED.register(WorldSeasonClock::loadFromServer);
    }

    private static void registerSeasonInfoDisplay()
    {
        ServerTickEvents.END_SERVER_TICK.register(SeasonInfoDisplay::displaySeasonInfo);
        ServerPlayConnectionEvents.DISCONNECT.register(((listener, server) ->
                SeasonInfoDisplay.removeByUUID(listener.player.getUUID())));
    }
}
