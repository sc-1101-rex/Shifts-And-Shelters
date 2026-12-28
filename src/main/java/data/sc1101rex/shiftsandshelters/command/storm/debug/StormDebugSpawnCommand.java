package data.sc1101rex.shiftsandshelters.command.storm.debug;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import data.sc1101rex.shiftsandshelters.command.storm.argument.StormIntensityArgument;
import data.sc1101rex.shiftsandshelters.command.storm.argument.StormTypeArgument;
import data.sc1101rex.shiftsandshelters.util.SystemMessageFormatting;
import data.sc1101rex.shiftsandshelters.world.storm.StormCell;
import data.sc1101rex.shiftsandshelters.world.storm.StormIntensityEnum;
import data.sc1101rex.shiftsandshelters.world.storm.StormTypeEnum;
import data.sc1101rex.shiftsandshelters.world.storm.WorldStormManager;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;

import java.util.Arrays;
import java.util.Locale;

public class StormDebugSpawnCommand
{
    private static final PermissionCheck COMMAND_PERMISSION =
            new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER);

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher,
                                CommandBuildContext commandBuildContext,
                                Commands.CommandSelection commandSelection)
    {
        dispatcher.register(
                Commands.literal("stormdebug")
                        .requires(Commands.hasPermission(COMMAND_PERMISSION))
                        .then(Commands.literal("spawn")
                                .then(Commands.argument("type", StormTypeArgument.stormType())
                                        .then(Commands.argument("intensity", StormIntensityArgument.stormIntensity())
                                                .executes(c ->
                                                        spawnStormCell(c.getSource().getPlayerOrException(),
                                                                StormTypeArgument.getStormType(c, "type"),
                                                                StormIntensityArgument.getStormIntensity(c, "intensity")))))));
    }

    private static int spawnStormCell(final ServerPlayer player,
                                      final StormTypeEnum type,
                                      final StormIntensityEnum intensity)
    {
        StormCell toSpawn = new StormCell.Builder()
                .type(type)
                .intensity(intensity)
                .position(player.getX(), player.getZ())
                .velocity(0.01D, 0.01D)
                .build();

        WorldStormManager.addStormCell(toSpawn);
        player.sendSystemMessage(SystemMessageFormatting.debugStormMsg("New Storm Cell",
                "Spawned a new storm cell of type " + type.getName()
                        + " and intensity " + intensity.getName() + "!"));
        return 1;
    }
}
