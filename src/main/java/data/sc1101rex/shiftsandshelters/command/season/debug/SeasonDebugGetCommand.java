package data.sc1101rex.shiftsandshelters.command.season.debug;

import com.mojang.brigadier.CommandDispatcher;
import data.sc1101rex.shiftsandshelters.math.humidity.HumidityMath;
import data.sc1101rex.shiftsandshelters.math.season.SeasonMath;
import data.sc1101rex.shiftsandshelters.math.temperature.TemperatureMath;
import data.sc1101rex.shiftsandshelters.world.season.SeasonManager;
import data.sc1101rex.shiftsandshelters.util.SystemMessageFormatting;
import data.sc1101rex.shiftsandshelters.world.temperature.TemperatureManager;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.clock.WorldClocks;

public class SeasonDebugGetCommand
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
                                        getCurrentYearProgress(c.getSource().getPlayerOrException())))
                                .then(Commands.literal("timesynced").executes(c ->
                                        isTimeSynchronized(c.getSource().getPlayerOrException(),
                                                c.getSource().getServer())))));
    }

    private static int getTemperature(final ServerPlayer player)
    {
        double temperature = TemperatureManager.tempInCAtPlayer(player);

        player.sendSystemMessage(SystemMessageFormatting.debugSeasonMsg(
                "Temperature",
                String.format("%.3f", temperature)));
        return 1;
    }

    private static int getHumidity(final ServerPlayer player)
    {
        double humidity = HumidityMath.seasonalHumidityAtPlayer(player);

        player.sendSystemMessage(SystemMessageFormatting.debugSeasonMsg(
                "Humidity",
                String.format("%.3f", HumidityMath.toPercent(humidity))));
        return 1;
    }

    private static int getLatitude(final ServerPlayer player)
    {
        double playerZ = player.getZ();
        double playerLat = SeasonMath.zToLatitude(playerZ, 0D);

        player.sendSystemMessage(SystemMessageFormatting.debugSeasonMsg(
                "Latitude",
                String.format("%.3f", playerLat)));
        return 1;
    }

    private static int getCurrentYearProgress(final ServerPlayer player)
    {
        double currentYearProgress = SeasonManager.currentProgress();

        player.sendSystemMessage(SystemMessageFormatting.debugSeasonMsg(
                "Current Year Progress",
                String.format("%.3f", currentYearProgress)));
        return 1;
    }

    private static int isTimeSynchronized(final ServerPlayer player,
                                          final MinecraftServer server)
    {
        Holder<WorldClock> overworldClock = server.registryAccess()
                .lookupOrThrow(Registries.WORLD_CLOCK)
                .getOrThrow(WorldClocks.OVERWORLD);
        long tickOfDay = server.clockManager().getInstance(overworldClock).totalTicks() % 24000L;
        long totalYearTicks = Math.round(SeasonManager.currentProgress() * SeasonMath.TICKS_IN_ONE_YEAR);
        long tickOfDayFromSeason = Math.floorMod(totalYearTicks, SeasonMath.TICKS_IN_ONE_DAY);

        String isSynced = tickOfDay == tickOfDayFromSeason ? "Yes" : "No";

        player.sendSystemMessage(SystemMessageFormatting.debugSeasonMsg(
                "Time Synchronized", isSynced));
        return 1;
    }
}
