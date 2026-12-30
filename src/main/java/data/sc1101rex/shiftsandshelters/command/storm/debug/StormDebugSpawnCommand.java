package data.sc1101rex.shiftsandshelters.command.storm.debug;

import com.mojang.brigadier.CommandDispatcher;
import data.sc1101rex.shiftsandshelters.command.storm.argument.StormIntensityArgument;
import data.sc1101rex.shiftsandshelters.command.storm.argument.StormTypeArgument;
import data.sc1101rex.shiftsandshelters.util.SystemMessageFormatting;
import data.sc1101rex.shiftsandshelters.world.storm.Storm;
import data.sc1101rex.shiftsandshelters.world.storm.WorldStormManager;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;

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
                                      final Storm.Type type,
                                      final Storm.Intensity intensity)
    {
        Storm toSpawn = new Storm.Builder()
                .type(type)
                .intensity(intensity)
                .pos(player.getX(), player.getZ())
                .vel(0.01D, 0.01D)
                .build();

        WorldStormManager.add(toSpawn);
        player.sendSystemMessage(SystemMessageFormatting.debugStormMsg("New Storm Cell",
                "Spawned a new storm cell of type " + type.casedName()
                        + " and intensity " + intensity.casedName() + "!"));
        return 1;
    }
}
