package data.sc1101rex.shiftsandshelters.util;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public final class SystemMessageFormatting
{
    private SystemMessageFormatting()
    {
        throw new UnsupportedOperationException("You may not instantiate SystemMessageFormatting as an object!");
    }

    public static Component debugMsg(String context, String msg)
    {
        return Component.literal("[Season Debug] ").withStyle(ChatFormatting.AQUA)
                .append(Component.literal(context + ": ").withStyle(ChatFormatting.GREEN)
                .append(Component.literal(msg).withStyle(ChatFormatting.WHITE)));
    }
}
