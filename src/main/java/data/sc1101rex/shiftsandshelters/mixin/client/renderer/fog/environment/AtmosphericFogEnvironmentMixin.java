package data.sc1101rex.shiftsandshelters.mixin.client.renderer.fog.environment;

import data.sc1101rex.shiftsandshelters.world.storm.StormIntensityEnum;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.AtmosphericFogEnvironment;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AtmosphericFogEnvironment.class)
public abstract class AtmosphericFogEnvironmentMixin
{
    @Unique
    private static final float shiftsandshelters$MIN_INTENSITY =
            (float) StormIntensityEnum.CLEAR.getMinIntensity();

    @Unique
    private static final float shiftsandshelters$MAX_INTENSITY = (float) StormIntensityEnum.DOWNPOUR.getMaxIntensity();

    @Unique
    private static final float shiftsandshelters$MIN_VIEW_BECOMES_TRANSLUCENT = 1.0F;

    @Unique
    private static final float shiftsandshelters$MIN_VIEW_BECOMES_OPAQUE = 20.0F;

    @Inject(method = "setupFog", at = @At("TAIL"))
    private void setupFogMixin(FogData fog,
                               Camera camera,
                               ClientLevel level,
                               float renderDistance,
                               DeltaTracker deltaTracker,
                               CallbackInfo ci)
    {
        float partialTicks = deltaTracker.getGameTimeDeltaPartialTick(false);
        float rainLevel = level.getRainLevel(partialTicks);

        if (rainLevel <= shiftsandshelters$MIN_INTENSITY)
        {
            return;
        }

        float normalizedIntensity = Math.clamp(
                (rainLevel - shiftsandshelters$MIN_INTENSITY) / (shiftsandshelters$MAX_INTENSITY - shiftsandshelters$MIN_INTENSITY),
                0.0F,
                1.0F);

        // Squaring it
        normalizedIntensity = (float) Math.pow(normalizedIntensity, 3);

        float targetBecomesTranslucent = Mth.lerp(normalizedIntensity,
                fog.environmentalStart, shiftsandshelters$MIN_VIEW_BECOMES_TRANSLUCENT);
        float targetBecomesOpaque = Mth.lerp(normalizedIntensity,
                fog.environmentalEnd, shiftsandshelters$MIN_VIEW_BECOMES_OPAQUE);

        fog.environmentalStart = Math.min(fog.environmentalStart, targetBecomesTranslucent);
        fog.environmentalEnd = Math.min(fog.environmentalEnd, targetBecomesOpaque);
        fog.cloudEnd = Math.min(fog.cloudEnd, targetBecomesOpaque);
        fog.skyEnd = Math.min(fog.skyEnd, targetBecomesOpaque);
    }
}
