package data.sc1101rex.shiftsandshelters.command;

import com.mojang.brigadier.CommandDispatcher;
import data.sc1101rex.shiftsandshelters.math.SeasonEnum;
import data.sc1101rex.shiftsandshelters.math.SeasonMath;
import data.sc1101rex.shiftsandshelters.math.SeasonPhaseEnum;
import data.sc1101rex.shiftsandshelters.math.WorldSeasonClock;
import data.sc1101rex.shiftsandshelters.util.SeasonInfoDisplay;
import data.sc1101rex.shiftsandshelters.util.SystemMessageFormatting;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;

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
                                getCurrentSeason(c.getSource().getPlayerOrException())))
                .then(Commands.literal("toggle")
                        .then(Commands.literal("info")
                                .executes(c ->
                                        toggleSeasonInfo(c.getSource().getPlayerOrException())))));

        dispatcher.register(Commands.literal("season")
                .then(Commands.literal("advance")
                        .requires(Commands.hasPermission(COMMAND_PERMISSION))
                        .then(Commands.literal("phase")
                                .executes(c ->
                                        advanceSeasonPhase(c.getSource().getPlayerOrException())))
                        .then(Commands.literal("season")
                                .executes(c ->
                                        advanceSeason(c.getSource().getPlayerOrException())))));
    }

    private static int getCurrentSeason(final ServerPlayer player)
    {
        SeasonEnum currentSeason = SeasonMath.getCurrentSeason();
        SeasonPhaseEnum currentSeasonPhase = SeasonMath.getCurrentSeasonPhase();

        player.sendSystemMessage(SystemMessageFormatting.prettyMsg("Current Season",
                currentSeasonPhase.getName() + " " + currentSeason.getName()));

        return 1;
    }

    private static int advanceSeasonPhase(final ServerPlayer player)
    {
        WorldSeasonClock.moveYearProgress(SeasonMath.SEASON_PHASE_LENGTH);

        SeasonEnum currentSeason = SeasonMath.getCurrentSeason();
        SeasonPhaseEnum currentSeasonPhase = SeasonMath.getCurrentSeasonPhase();

        player.sendSystemMessage(SystemMessageFormatting.prettyMsg("Season is now",
                currentSeasonPhase.getName() + " " + currentSeason.getName()));
        return 1;
    }

    private static int advanceSeason(final ServerPlayer player)
    {
        WorldSeasonClock.moveYearProgress(SeasonMath.SEASON_LENGTH);

        SeasonEnum currentSeason = SeasonMath.getCurrentSeason();
        SeasonPhaseEnum currentSeasonPhase = SeasonMath.getCurrentSeasonPhase();

        player.sendSystemMessage(SystemMessageFormatting.prettyMsg("Season is now",
                currentSeasonPhase.getName() + " " + currentSeason.getName()));
        return 1;
    }

    private static int toggleSeasonInfo(final ServerPlayer player)
    {
        boolean toggled = SeasonInfoDisplay.toggleByUUID(player.getUUID());

        String status = toggled ? "On" : "Off";
        if (toggled)
        {
            double temperature = SeasonMath.computeTemperatureAtPlayer(player);
            double humidity = SeasonMath.computeHumidityAtPlayer(player);

            SeasonEnum currentSeason = SeasonMath.getCurrentSeason();
            SeasonPhaseEnum currentSeasonPhase = SeasonMath.getCurrentSeasonPhase();

            player.sendOverlayMessage(SystemMessageFormatting.seasonInfoOverlay(
                    temperature,
                    humidity,
                    currentSeasonPhase,
                    currentSeason
            ));
        }

        player.sendSystemMessage(SystemMessageFormatting.prettyMsg("Season Info Overlay", status));
        return 1;
    }
}
