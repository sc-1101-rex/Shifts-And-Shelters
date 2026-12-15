package data.sc1101rex.shiftsandshelters.util;

import data.sc1101rex.shiftsandshelters.command.SeasonCommand;
import data.sc1101rex.shiftsandshelters.command.debug.GetDebugCommand;
import data.sc1101rex.shiftsandshelters.command.debug.SetDebugCommand;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

public class ModRegistries
{
    public static void registerModUtils()
    {
        registerCommands();
    }

    private static void registerCommands()
    {
        CommandRegistrationCallback.EVENT.register(GetDebugCommand::register);
        CommandRegistrationCallback.EVENT.register(SetDebugCommand::register);

        CommandRegistrationCallback.EVENT.register(SeasonCommand::register);
    }
}
