package data.sc1101rex.shiftsandshelters.command.debug;

import com.mojang.brigadier.CommandDispatcher;
import data.sc1101rex.shiftsandshelters.math.SeasonMath;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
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
                                getLatitude(c.getSource().getPlayerOrException())))));
    }

    private static int getTemperature(final ServerPlayer player)
    {
        double playerZ = player.getZ();
        double playerLat = SeasonMath.computeLat(playerZ, 0D);
        double baseTemperature = SeasonMath.computeBaseTemperatureAtLat(playerLat);

        // Update yearProgress such that it takes in the current phase after season shifts are added.
        double temperature = SeasonMath.computeSeasonPhaseTemperature(
                baseTemperature,
                playerLat,
                0D
        );

        player.sendSystemMessage(Component
                .literal("[Season Debug]").withStyle(ChatFormatting.AQUA)
                .append(Component.literal(" Temperature: ").withStyle(ChatFormatting.GREEN))
                .append(Component.literal(String.format("%.3f", temperature)).withStyle(ChatFormatting.WHITE)));
        return 1;
    }

    private static int getHumidity(final ServerPlayer player)
    {
        double playerZ = player.getZ();
        double playerLat = SeasonMath.computeLat(playerZ, 0D);
        double baseHumidity = SeasonMath.computeBaseHumidityAtLat(playerLat);

        // Update yearProgress such that it takes in the current phase after season shifts are added.
        double humidity = SeasonMath.computeSeasonPhaseHumidity(
                baseHumidity,
                0D
        );

        player.sendSystemMessage(Component
                .literal("[Season Debug]").withStyle(ChatFormatting.AQUA)
                .append(Component.literal(" Humidity: ").withStyle(ChatFormatting.GREEN))
                .append(Component.literal(String.format("%.3f", humidity)).withStyle(ChatFormatting.WHITE)));
        return 1;
    }

    private static int getLatitude(final ServerPlayer player)
    {
        double playerZ = player.getZ();
        double playerLat = SeasonMath.computeLat(playerZ, 0D);

        player.sendSystemMessage(Component
                .literal("[Season Debug]").withStyle(ChatFormatting.AQUA)
                .append(Component.literal(" Latitude: ").withStyle(ChatFormatting.GREEN))
                .append(Component.literal(String.format("%.3f", playerLat)).withStyle(ChatFormatting.WHITE)));
        return 1;
    }
}
