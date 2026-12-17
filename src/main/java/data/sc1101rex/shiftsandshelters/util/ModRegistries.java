package data.sc1101rex.shiftsandshelters.util;

import data.sc1101rex.shiftsandshelters.command.SeasonCommand;
import data.sc1101rex.shiftsandshelters.command.debug.GetDebugCommand;
import data.sc1101rex.shiftsandshelters.command.debug.SetDebugCommand;
import data.sc1101rex.shiftsandshelters.math.WorldSeasonClock;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

public class ModRegistries
{
    public static void registerModUtils()
    {
        registerCommands();
        registerSeasonClock();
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
}
