package data.sc1101rex.shiftsandshelters.client.renderer;

import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.ColorResolver;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Predicate;

public class Tint
{
    private final int colour;
    private final Predicate<Context> condition;
    private final double endAt;
    private final Set<ColorResolver> resolvers;
    private final double strength;

    public Tint(int colour,
                Predicate<Context> condition,
                double endAt,
                Set<ColorResolver> resolver,
                double strength)
    {
        this.colour = colour;
        this.condition = condition;
        this.endAt = endAt;
        this.resolvers = resolver;
        this.strength = strength;
    }

    public int apply(Context context)
    {
        if (condition.test(context) && this.hasResolver(context.colourResolver()))
        {
            return ARGB.linearLerp((float) Math.clamp(this.strength, 0.0D, 1.0D), context.baseColour(), this.colour);
        }
        return context.baseColour;
    }

    public boolean hasResolver(ColorResolver resolver)
    {
        return this.resolvers.contains(resolver);
    }

    public Set<ColorResolver> resolvers()
    {
        return this.resolvers;
    }

    public double endAt()
    {
        return this.endAt;
    }

    public static class Builder
    {
        private int colour = 0xFFFFFF;
        private Predicate<Context> condition = _ -> true;
        private double endAt = -1.0D;
        private final Set<ColorResolver> resolvers = new HashSet<>();
        private double strength = 1.0D;

        public Builder colour(int colour)
        {
            this.colour = colour;
            return this;
        }

        public Builder when(Predicate<Context> condition)
        {
            this.condition = condition;
            return this;
        }

        public Builder endAt(double endAt)
        {
            this.endAt = endAt;
            return this;
        }

        public Builder resolver(ColorResolver resolver)
        {
            this.resolvers.add(resolver);
            return this;
        }

        public Builder strength(double strength)
        {
            this.strength = strength;
            return this;
        }

        public Tint build()
        {
            return new Tint(this.colour,
                    this.condition,
                    this.endAt,
                    this.resolvers,
                    this.strength);
        }
    }

    public record Context(int baseColour,
                          BlockPos pos,
                          ColorResolver colourResolver,
                          double yearProgress) {}
}
