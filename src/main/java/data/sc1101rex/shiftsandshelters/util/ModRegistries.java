package data.sc1101rex.shiftsandshelters.util;

import data.sc1101rex.shiftsandshelters.ShiftsAndShelters;
import data.sc1101rex.shiftsandshelters.command.season.SeasonCommand;
import data.sc1101rex.shiftsandshelters.command.season.debug.SeasonDebugGetCommand;
import data.sc1101rex.shiftsandshelters.command.season.debug.SeasonDebugSetCommand;
import data.sc1101rex.shiftsandshelters.command.storm.argument.StormIntensityArgument;
import data.sc1101rex.shiftsandshelters.command.storm.argument.StormTypeArgument;
import data.sc1101rex.shiftsandshelters.command.storm.debug.StormDebugClearCommand;
import data.sc1101rex.shiftsandshelters.command.storm.debug.StormDebugListCommand;
import data.sc1101rex.shiftsandshelters.command.storm.debug.StormDebugSpawnCommand;
import data.sc1101rex.shiftsandshelters.world.season.WorldSeasonManager;
import data.sc1101rex.shiftsandshelters.world.storm.WorldStormManager;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class ModRegistries
{
    public static void registerModUtils()
    {
        registerCommandArguments();
        registerCommands();
        registerSeasonManager();
        registerStormManager();
        registerSeasonInfoDisplay();
    }

    private static void registerCommandArguments()
    {
        Registry.register(
                BuiltInRegistries.COMMAND_ARGUMENT_TYPE,
                ShiftsAndShelters.id("storm_type_argument"),
                StormTypeArgument.TYPE);
        Registry.register(
                BuiltInRegistries.COMMAND_ARGUMENT_TYPE,
                ShiftsAndShelters.id("storm_intensity_argument"),
                StormIntensityArgument.TYPE);
    }

    private static void registerCommands()
    {
        CommandRegistrationCallback.EVENT.register(SeasonDebugGetCommand::register);
        CommandRegistrationCallback.EVENT.register(SeasonDebugSetCommand::register);

        CommandRegistrationCallback.EVENT.register(SeasonCommand::register);

        CommandRegistrationCallback.EVENT.register(StormDebugClearCommand::register);
        CommandRegistrationCallback.EVENT.register(StormDebugListCommand::register);
        CommandRegistrationCallback.EVENT.register(StormDebugSpawnCommand::register);
    }

    private static void registerSeasonManager()
    {
        ServerLifecycleEvents.SERVER_STARTED.register(WorldSeasonManager::loadFromServer);
    }

    private static void registerStormManager()
    {
        ServerLifecycleEvents.SERVER_STARTED.register(WorldStormManager::loadFromServer);
        ServerPlayConnectionEvents.DISCONNECT.register((listener, server) ->
                WorldStormManager.removeByUUID(listener.player.getUUID()));
    }

    private static void registerSeasonInfoDisplay()
    {
        ServerTickEvents.END_SERVER_TICK.register(SeasonInfoDisplay::displaySeasonInfo);
        ServerPlayConnectionEvents.DISCONNECT.register(((listener, server) ->
                SeasonInfoDisplay.removeByUUID(listener.player.getUUID())));
    }
}
