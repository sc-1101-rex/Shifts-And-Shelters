package data.sc1101rex.shiftsandshelters.command.debug;

import com.mojang.brigadier.CommandDispatcher;
import data.sc1101rex.shiftsandshelters.math.SeasonMath;
import data.sc1101rex.shiftsandshelters.math.WorldSeasonClock;
import data.sc1101rex.shiftsandshelters.util.SystemMessageFormatting;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;

public class GetDebugCommand
{
    private static final PermissionCheck COMMAND_PERMISSION =
            new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER);

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher,
                                CommandBuildContext commandBuildContext,
                                Commands.CommandSelection commandSelection)
    {
        dispatcher.register(
                Commands.literal("seasondebug")
                        .requires(Commands.hasPermission(COMMAND_PERMISSION))
                        .then(Commands.literal("get")
                                .then(Commands.literal("temperature").executes(c ->
                                        getTemperature(c.getSource().getPlayerOrException())))
                                .then(Commands.literal("humidity").executes(c ->
                                        getHumidity(c.getSource().getPlayerOrException())))
                                .then(Commands.literal("latitude").executes(c ->
                                        getLatitude(c.getSource().getPlayerOrException())))
                                .then(Commands.literal("progress").executes(c ->
                                        getCurrentYearProgress(c.getSource().getPlayerOrException())))));
    }

    private static int getTemperature(final ServerPlayer player)
    {
        double playerZ = player.getZ();
        double playerLat = SeasonMath.computeLat(playerZ, 0D);
        double baseTemperature = SeasonMath.computeBaseTemperatureAtLat(playerLat);

        // Update yearProgress such that it takes in the current phase after season shifts are added.
        double temperature = SeasonMath.computeSeasonPhaseTemperature(
                baseTemperature,
                playerLat);

        player.sendSystemMessage(SystemMessageFormatting.debugMsg(
                "Temperature",
                String.format("%.3f", SeasonMath.convertToCelsius(temperature))));
        return 1;
    }

    private static int getHumidity(final ServerPlayer player)
    {
        double playerZ = player.getZ();
        double playerLat = SeasonMath.computeLat(playerZ, 0D);
        double baseHumidity = SeasonMath.computeBaseHumidityAtLat(playerLat);

        // Update yearProgress such that it takes in the current phase after season shifts are added.
        double humidity = SeasonMath.computeSeasonPhaseHumidity(
                baseHumidity);

        player.sendSystemMessage(SystemMessageFormatting.debugMsg(
                "Humidity",
                String.format("%.3f", SeasonMath.convertToHumidityPercent(humidity))));
        return 1;
    }

    private static int getLatitude(final ServerPlayer player)
    {
        double playerZ = player.getZ();
        double playerLat = SeasonMath.computeLat(playerZ, 0D);

        player.sendSystemMessage(SystemMessageFormatting.debugMsg(
                "Latitude",
                String.format("%.3f", playerLat)));
        return 1;
    }

    private static int getCurrentYearProgress(final ServerPlayer player)
    {
        double currentYearProgress = WorldSeasonClock.getCurrentYearProgress();

        player.sendSystemMessage(SystemMessageFormatting.debugMsg(
                "Current Year Progress",
                String.format("%.3f", currentYearProgress)));
        return 1;
    }
}
