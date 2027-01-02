package data.sc1101rex.shiftsandshelters.client.renderer.fog.environment;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

public final class AtmosFogManager
{
    private static final List<AtmosFog> ATMOS_FOGS = new ArrayList<>();

    private AtmosFogManager()
    {
        throw new UnsupportedOperationException("You may not instantiate AtmosphericFogManager as an object!");
    }

    public static void applyAtmosFogs(FogData fog,
                                      Camera camera,
                                      ClientLevel level,
                                      float renderDistance,
                                      DeltaTracker deltaTracker)
    {
        if (ATMOS_FOGS.isEmpty())
        {
            return;
        }

        AtmosFog.Context context = new AtmosFog.Context(fog, camera, level, renderDistance, deltaTracker);

        float translucentBase = fog.environmentalStart;
        float opaqueBase = fog.environmentalEnd;

        for (AtmosFog atmosFog : ATMOS_FOGS)
        {
            float intensity = atmosFog.fogIntensity(context);

            if (intensity <= 0.0F)
            {
                continue;
            }

            float translucentTarget = Mth.lerp(intensity, translucentBase, (float) atmosFog.translucentDist());
            float opaqueTarget = Mth.lerp(intensity, opaqueBase, (float) atmosFog.opaqueDist());

            translucentBase = Math.min(translucentBase, translucentTarget);
            opaqueBase = Math.min(opaqueBase, opaqueTarget);
        }

        fog.environmentalStart = Math.min(fog.environmentalStart, translucentBase);
        fog.environmentalEnd = Math.min(fog.environmentalEnd, opaqueBase);
        fog.cloudEnd = Math.min(fog.cloudEnd, opaqueBase);
        fog.skyEnd = Math.min(fog.skyEnd, opaqueBase);
    }

    public static void addAtmosFog(AtmosFog atmosFog)
    {
        ATMOS_FOGS.add(atmosFog);
    }
}
