package data.sc1101rex.shiftsandshelters.util;

import data.sc1101rex.shiftsandshelters.command.debug.GetDebugCommand;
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
    }
}
