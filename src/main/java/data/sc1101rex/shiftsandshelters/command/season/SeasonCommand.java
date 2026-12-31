package data.sc1101rex.shiftsandshelters.command.season;

import com.mojang.brigadier.CommandDispatcher;
import data.sc1101rex.shiftsandshelters.math.humidity.HumidityMath;
import data.sc1101rex.shiftsandshelters.math.season.SeasonMath;
import data.sc1101rex.shiftsandshelters.math.temperature.TemperatureMath;
import data.sc1101rex.shiftsandshelters.world.season.Season;
import data.sc1101rex.shiftsandshelters.world.season.SeasonManager;
import data.sc1101rex.shiftsandshelters.util.SeasonInfoDisplay;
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

public class SeasonCommand
{
    private static final PermissionCheck COMMAND_PERMISSION =
            new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER);

    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher,
                                CommandBuildContext commandBuildContext,
                                Commands.CommandSelection commandSelection)
    {
        dispatcher.register(Commands.literal("season")
                .then(Commands.literal("get")
                        .executes(c ->
                                currentSeason(c.getSource().getPlayerOrException())))
                .then(Commands.literal("toggle")
                        .then(Commands.literal("info")
                                .executes(c ->
                                        toggleSeasonInfo(c.getSource().getPlayerOrException())))));

        dispatcher.register(Commands.literal("season")
                .then(Commands.literal("advance")
                        .requires(Commands.hasPermission(COMMAND_PERMISSION))
                        .then(Commands.literal("phase")
                                .executes(c ->
                                        advanceSeasonPhase(c.getSource().getPlayerOrException(),
                                                c.getSource().getServer())))
                        .then(Commands.literal("season")
                                .executes(c ->
                                        advanceSeason(c.getSource().getPlayerOrException(),
                                                c.getSource().getServer())))));
    }

    private static int currentSeason(final ServerPlayer player)
    {
        Season currentSeason = SeasonManager.currentSeason();
        Season.Phase currentSeasonPhase = SeasonManager.currentPhase();

        player.sendSystemMessage(SystemMessageFormatting.prettyMsg("Current Season",
                currentSeasonPhase.casedName() + " " + currentSeason.casedName()));

        return 1;
    }

    private static int advanceSeasonPhase(final ServerPlayer player,
                                          final MinecraftServer server)
    {
        Holder<WorldClock> overworldClock = server.registryAccess()
                .lookupOrThrow(Registries.WORLD_CLOCK)
                .getOrThrow(WorldClocks.OVERWORLD);
        server.clockManager().addTicks(overworldClock,
                (int) SeasonMath.yearToTicks(SeasonManager.SEASON_PHASE_LENGTH));

        Season currentSeason = SeasonManager.currentSeason();
        Season.Phase currentSeasonPhase = SeasonManager.currentPhase();

        player.sendSystemMessage(SystemMessageFormatting.prettyMsg("Season is now",
                currentSeasonPhase.casedName() + " " + currentSeason.casedName()));
        return 1;
    }

    private static int advanceSeason(final ServerPlayer player,
                                     final MinecraftServer server)
    {
        Holder<WorldClock> overworldClock = server.registryAccess()
                .lookupOrThrow(Registries.WORLD_CLOCK)
                .getOrThrow(WorldClocks.OVERWORLD);
        server.clockManager().addTicks(overworldClock,
                (int) SeasonMath.yearToTicks(SeasonManager.SEASON_LENGTH));

        Season currentSeason = SeasonManager.currentSeason();
        Season.Phase currentSeasonPhase = SeasonManager.currentPhase();

        player.sendSystemMessage(SystemMessageFormatting.prettyMsg("Season is now",
                currentSeasonPhase.casedName() + " " + currentSeason.casedName()));
        return 1;
    }

    private static int toggleSeasonInfo(final ServerPlayer player)
    {
        boolean toggled = SeasonInfoDisplay.toggleByUUID(player.getUUID());

        String status = toggled ? "On" : "Off";
        if (toggled)
        {
            double temperature = TemperatureManager.tempInCAtPlayer(player);
            double humidity = HumidityMath.seasonalHumidityAtPlayer(player);

            Season currentSeason = SeasonManager.currentSeason();
            Season.Phase currentSeasonPhase = SeasonManager.currentPhase();

            player.sendOverlayMessage(SystemMessageFormatting.seasonInfoOverlay(temperature,
                    humidity,
                    currentSeasonPhase,
                    currentSeason
            ));
        }

        player.sendSystemMessage(SystemMessageFormatting.prettyMsg("Season Info Overlay", status));
        return 1;
    }
}
