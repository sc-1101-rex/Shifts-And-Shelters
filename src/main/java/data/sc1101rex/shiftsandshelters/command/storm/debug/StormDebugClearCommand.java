package data.sc1101rex.shiftsandshelters.command.storm.debug;

import com.mojang.brigadier.CommandDispatcher;
import data.sc1101rex.shiftsandshelters.util.SystemMessageFormatting;
import data.sc1101rex.shiftsandshelters.world.storm.WorldStormManager;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;

public class StormDebugClearCommand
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
                        .then(Commands.literal("clear")
                                .executes(c ->
                                        clearActiveStormCells(c.getSource().getPlayerOrException(),
                                                c.getSource().getLevel()))));
    }

    private static int clearActiveStormCells(final ServerPlayer player,
                                             final ServerLevel serverLevel)
    {
        WorldStormManager.wipe();
        WorldStormManager.updateClient(serverLevel);
        player.sendSystemMessage(SystemMessageFormatting.debugStormMsg("Clear Active Storm Cells",
                "All active storm cells are no more!"));
        return 1;
    }
}