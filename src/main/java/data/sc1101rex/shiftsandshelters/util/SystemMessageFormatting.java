package data.sc1101rex.shiftsandshelters.util;

import data.sc1101rex.shiftsandshelters.math.humidity.HumidityMath;
import data.sc1101rex.shiftsandshelters.math.temperature.TemperatureMath;
import data.sc1101rex.shiftsandshelters.world.season.Season;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class SystemMessageFormatting
{
    private SystemMessageFormatting()
    {
        throw new UnsupportedOperationException("You may not instantiate SystemMessageFormatting as an object!");
    }

    public static Component debugSeasonMsg(String context,
                                           String msg)
    {
        return conjoin(
                buildLiteralComponent("[Season Debug] ", ChatFormatting.AQUA),
                buildLiteralComponent(context + ": ", ChatFormatting.GREEN),
                buildLiteralComponent(msg, ChatFormatting.WHITE));
    }

    public static Component debugStormMsg(String context,
                                          String msg)
    {
        return conjoin(
                buildLiteralComponent("[Storm Debug] ", ChatFormatting.DARK_AQUA),
                buildLiteralComponent(context + ": ", ChatFormatting.GREEN),
                buildLiteralComponent(msg, ChatFormatting.WHITE));
    }

    public static Component prettyMsg(String context,
                                      String msg)
    {
        return conjoin(
                buildLiteralComponent("[Shifts and Shelters] ",
                        ChatFormatting.GOLD,
                        ChatFormatting.BOLD),
                buildLiteralComponent(context + ": "),
                buildLiteralComponent(msg,
                        ChatFormatting.GRAY,
                        ChatFormatting.ITALIC));
    }

    public static Component seasonInfoOverlay(double temperature,
                                              double humidity,
                                              Season.Phase currentSeasonPhase,
                                              Season currentSeason)
    {
        return SystemMessageFormatting.conjoin(
                SystemMessageFormatting.buildLiteralComponent("Temperature: ",
                        ChatFormatting.GOLD,
                        ChatFormatting.BOLD),
                SystemMessageFormatting.buildLiteralComponent(
                        String.format("%.1f", TemperatureMath.toC(temperature)),
                        ChatFormatting.GRAY,
                        ChatFormatting.ITALIC),
                SystemMessageFormatting.buildLiteralComponent(" °C | Humidity: ",
                        ChatFormatting.GOLD,
                        ChatFormatting.BOLD),
                SystemMessageFormatting.buildLiteralComponent(
                        String.format("%.1f", HumidityMath.toPercent(humidity)),
                        ChatFormatting.GRAY,
                        ChatFormatting.ITALIC),
                SystemMessageFormatting.buildLiteralComponent(" % | Season: ",
                        ChatFormatting.GOLD,
                        ChatFormatting.BOLD),
                SystemMessageFormatting.buildLiteralComponent(
                        currentSeasonPhase.casedName() + " " + currentSeason.casedName(),
                        ChatFormatting.GRAY,
                        ChatFormatting.ITALIC)
        );
    }

    public static Component displayStormCell(String context,
                                             String info)
    {
        return conjoin(
                buildLiteralComponent(" - " + context + ": ", ChatFormatting.DARK_GREEN),
                buildLiteralComponent(info,
                        ChatFormatting.ITALIC,
                        ChatFormatting.GRAY)
        );
    }

    public static Component conjoin(Component... toConjoin)
    {
        MutableComponent toReturn = Component.empty();
        for (Component component : toConjoin)
        {
            toReturn.append(component);
        }
        return toReturn;
    }

    public static Component buildLiteralComponent(String literal,
                                                  ChatFormatting... styles)
    {
        return Component.literal(literal).withStyle(styles);
    }

    public static Component buildTranslatableComponent(String key,
                                                       ChatFormatting... styles)
    {
        return Component.translatable(key).withStyle(styles);
    }
}
