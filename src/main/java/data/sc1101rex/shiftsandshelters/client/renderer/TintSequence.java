package data.sc1101rex.shiftsandshelters.client.renderer;

import data.sc1101rex.shiftsandshelters.world.season.SeasonManager;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

public class TintSequence
{
    private final List<Tint> stack;

    public TintSequence(List<Tint> stack)
    {
        this.stack = stack;
    }

    public int apply(Tint.Context context)
    {
        if (this.stack.isEmpty())
        {
            return context.baseColour();
        }

        if (this.stack.size() == 1)
        {
            return this.stack.getFirst().apply(context);
        }

        double progress = SeasonManager.currentProgress();
        int stackIndex = 0;
        for (int index = 0; index < this.stack.size(); index++)
        {
            if (this.stack.get(index).endAt() > progress)
            {
                stackIndex = index;
                break;
            }
        }

        int prevIndex = (stackIndex - 1 + this.stack.size()) % this.stack.size();
        int nextIndex = (stackIndex + 1) % this.stack.size();

        Tint prev = this.stack.get(prevIndex); // The last tint
        Tint current = this.stack.get(stackIndex); // The current tint
        Tint next = this.stack.get(nextIndex); // The next tint after the current tint

        // Do interpolation here
        // Normally, prev.endAt should be less than current.endAt as yearProgress flows from 0 to 1
        // if prev.endAt is greater than curretn.endAt, it means we've wrapped around a full year
        double startAt = prev.endAt() >= current.endAt() ? 0.0D : prev.endAt();

        // Controls how much we go from the currentColour and the nextColour
        float blendToNext = (float) Math.clamp(Mth.inverseLerp(context.yearProgress(), startAt, current.endAt()),
                0.0D,
                1.0D);

        int currentColour = current.apply(context);
        int nextColour = next.apply(context);

        return ARGB.linearLerp(blendToNext, currentColour, nextColour);
    }

    public static class Builder
    {
        private final List<Tint> stack = new ArrayList<>();

        public Builder add(Tint tint)
        {
            this.stack.add(tint);
            return this;
        }

        public TintSequence build()
        {
            return new TintSequence(this.stack);
        }
    }
}
