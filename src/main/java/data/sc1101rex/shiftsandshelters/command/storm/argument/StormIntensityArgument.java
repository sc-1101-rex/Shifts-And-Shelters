package data.sc1101rex.shiftsandshelters.command.storm.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import data.sc1101rex.shiftsandshelters.math.storm.StormMath;
import data.sc1101rex.shiftsandshelters.world.storm.StormIntensityEnum;
import data.sc1101rex.shiftsandshelters.world.storm.StormTypeEnum;
import net.minecraft.commands.ParseContext;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

import java.util.Arrays;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public class StormIntensityArgument implements SerializableArgument<StormIntensityEnum>
{
    public static final StormIntensityArgument INSTANCE = new StormIntensityArgument();
    public static final Type<StormIntensityArgument> TYPE =
            SerializableArgument.singletonType(INSTANCE);

    private static final DynamicCommandExceptionType ERROR_INVALID_STORM_INTENSITY =
        new DynamicCommandExceptionType(name ->
                Component.literal("Unknown storm intensity: " + name));

    private StormIntensityArgument() {}

    @Override
    public @NonNull StormIntensityEnum parse(StringReader reader, @NonNull ParseContext context) throws CommandSyntaxException
    {
        int startCursor = reader.getCursor();
        String rawName = reader.readUnquotedString();

        try
        {
            return StormMath.getStormIntensityByName(rawName.toLowerCase(Locale.ROOT));
        }
        catch (IllegalArgumentException e)
        {
            reader.setCursor(startCursor);
            throw ERROR_INVALID_STORM_INTENSITY.createWithContext(reader, rawName);
        }
    }

    @Override
    public @NonNull Type<? extends SerializableArgument<StormIntensityEnum>> type()
    {
        return TYPE;
    }

    @Override
    public @NonNull CompletableFuture<Suggestions> listSuggestions(@NonNull CommandContext<? extends SuggestionContext> context,
                                                                   @NonNull SuggestionsBuilder builder) throws CommandSyntaxException
    {
        return SuggestionContext.suggest(Arrays.stream(StormIntensityEnum.values()).map(StormIntensityEnum::getName), builder);
    }

    public static ArgumentType<StormIntensityEnum> stormIntensity()
    {
        return INSTANCE.toBrigadier();
    }

    public static StormIntensityEnum getStormIntensity(final CommandContext<?> context,
                                             final String name) throws CommandSyntaxException
    {
        return context.getArgument(name, StormIntensityEnum.class);
    }
}
