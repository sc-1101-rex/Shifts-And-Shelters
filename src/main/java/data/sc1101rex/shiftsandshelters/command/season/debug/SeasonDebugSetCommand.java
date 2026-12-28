package data.sc1101rex.shiftsandshelters.command.season.debug;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import data.sc1101rex.shiftsandshelters.math.season.SeasonMath;
import data.sc1101rex.shiftsandshelters.world.season.WorldSeasonManager;
import data.sc1101rex.shiftsandshelters.util.SystemMessageFormatting;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.TimeArgument;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;

public class SeasonDebugSetCommand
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
                        .then(Commands.literal("set")
                                .then(Commands.literal("progress")
                                        .then(Commands.argument("ticks", TimeArgument.time(1)).executes(
                                                        c -> modifyYearProgression(
                                                                c.getSource().getPlayerOrException(),
                                                                IntegerArgumentType.getInteger(c, "ticks")))))));
    }

    private static int modifyYearProgression(final ServerPlayer player, int ticks)
    {
        double toMove = SeasonMath.normalizeTicksToYear(ticks);

        WorldSeasonManager.moveYearProgress(toMove);
        player.sendSystemMessage(SystemMessageFormatting.debugSeasonMsg("Modified Current Year Progress",
                "now " + String.format("%.3f", WorldSeasonManager.getCurrentYearProgress()) + " (modified by: "
                     + String.format("%.3f", toMove) + ")"));
        return 1;
    }
}
