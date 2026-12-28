package data.sc1101rex.shiftsandshelters.command.storm.debug;

import com.mojang.brigadier.CommandDispatcher;
import data.sc1101rex.shiftsandshelters.util.SystemMessageFormatting;
import data.sc1101rex.shiftsandshelters.world.storm.StormCell;
import data.sc1101rex.shiftsandshelters.world.storm.StormTypeEnum;
import data.sc1101rex.shiftsandshelters.world.storm.WorldStormManager;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;

import java.util.List;

public class StormDebugListCommand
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
                        .then(Commands.literal("list")
                                .executes(c ->
                                        listActiveStormCells(c.getSource().getPlayerOrException()))));
    }

    private static int listActiveStormCells(final ServerPlayer player)
    {
        List<StormCell> activeStormCells = WorldStormManager.getActiveStormCells();
        player.sendSystemMessage(SystemMessageFormatting.debugStormMsg("Active Storm Cells",
                String.valueOf(activeStormCells.size())));

        for (int index = 0; index < activeStormCells.size(); index++)
        {
            StormCell stormCell = activeStormCells.get(index);

            player.sendSystemMessage(SystemMessageFormatting.debugStormMsg("Storm",
                    "#" + String.valueOf(index + 1)));

            player.sendSystemMessage(SystemMessageFormatting.displayStormCell("Type",
                    stormCell.getType().getName()));
            player.sendSystemMessage(SystemMessageFormatting.displayStormCell("Intensity",
                    String.format("%.3f", stormCell.getIntensity())));
            player.sendSystemMessage(SystemMessageFormatting.displayStormCell("Radius",
                    String.format("%.3f", stormCell.getRadius())));
            player.sendSystemMessage(SystemMessageFormatting.displayStormCell("Position",
                    "X: " + String.format("%.3f", stormCell.getPositionX())
                            + ", Z: " + String.format("%.3f", stormCell.getPositionZ())));
            player.sendSystemMessage(SystemMessageFormatting.displayStormCell("Velocity",
                    "X: " + String.format("%.3f", stormCell.getVelocityX())
                            + ", Z: " + String.format("%.3f", stormCell.getVelocityZ())));
        }

        return 1;
    }
}
