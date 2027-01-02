package data.sc1101rex.shiftsandshelters.client.renderer.fog.environment;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.util.Mth;

import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

public class AtmosFog
{
    private final Predicate<Context> condition;
    private final ToDoubleFunction<Context> intensityCurve;
    private final ToDoubleFunction<Context> multiplier;
    private final double translucentDist;
    private final double opaqueDist;

    private AtmosFog(Predicate<Context> condition,
                    ToDoubleFunction<Context> intensityCurve,
                    ToDoubleFunction<Context> multiplier,
                    double translucentDist,
                    double opaqueDist)
    {
        this.condition = condition;
        this.intensityCurve = intensityCurve;
        this.multiplier = multiplier;
        this.translucentDist = translucentDist;
        this.opaqueDist = opaqueDist;
    }

    public float fogIntensity(Context context)
    {
        // Don't add any intensity if condition did not pass
        if (!condition.test(context))
        {
            return 0.0F;
        }

        return Math.clamp((float) (this.intensityCurve.applyAsDouble(context) * this.multiplier.applyAsDouble(context)),
                0.0F,
                1.0F);
    }

    public double translucentDist()
    {
        return this.translucentDist;
    }

    public double opaqueDist()
    {
        return this.opaqueDist;
    }

    public static class Builder
    {
        private Predicate<Context> condition = context -> true;
        private ToDoubleFunction<Context> intensityCurve = context -> 0.0D;
        private ToDoubleFunction<Context> multiplier = context -> 1.0D;
        private double translucentDist = 0.0D;
        private double opaqueDist = 100.0D;

        public Builder when(Predicate<Context> condition)
        {
            this.condition = condition;

            return this;
        }

        public Builder threshold(ToDoubleFunction<Context> from,
                                 double minThreshold,
                                 double maxThreshold,
                                 double exp)
        {
            this.intensityCurve = payload ->
            {
                double raw = from.applyAsDouble(payload);

                if (raw <= 0.0D)
                {
                    return 0.0D;
                }

                double normalized = Math.clamp(Mth.inverseLerp(raw, minThreshold, maxThreshold),
                        0.0D,
                        1.0D);
                return Math.pow(normalized, exp);
            };

            return this;
        }

        public Builder dist(double translucentDist,
                            double opaqueDist)
        {
            this.translucentDist = translucentDist;
            this.opaqueDist = opaqueDist;

            return this;
        }

        public Builder multiplier(ToDoubleFunction<Context> multiplier)
        {
            ToDoubleFunction<Context> prev = this.multiplier;
            this.multiplier = context ->
                    prev.applyAsDouble(context) * multiplier.applyAsDouble(context);

            return this;
        }

        public AtmosFog build()
        {
            AtmosFog toBuild = new AtmosFog(this.condition,
                    this.intensityCurve,
                    this.multiplier,
                    this.translucentDist,
                    this.opaqueDist);
            AtmosFogManager.addAtmosFog(toBuild);

            return toBuild;
        }
    }

    public record Context(FogData fog,
                          Camera camera,
                          ClientLevel level,
                          float renderDistance,
                          DeltaTracker deltaTracker)
    {
        public FogData data()
        {
            return this.fog;
        }

        public Camera camera()
        {
            return this.camera;
        }

        public ClientLevel level()
        {
            return this.level;
        }

        public float renderDistance()
        {
            return this.renderDistance;
        }

        public float partialTicks()
        {
            return deltaTracker.getGameTimeDeltaPartialTick(false);
        }
    }
}
