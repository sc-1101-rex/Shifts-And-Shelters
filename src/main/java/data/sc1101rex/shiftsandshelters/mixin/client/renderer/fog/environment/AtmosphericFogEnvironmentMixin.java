package data.sc1101rex.shiftsandshelters.mixin.client.renderer.fog.environment;

import data.sc1101rex.shiftsandshelters.client.renderer.fog.environment.AtmosFogManager;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.AtmosphericFogEnvironment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AtmosphericFogEnvironment.class)
public abstract class AtmosphericFogEnvironmentMixin
{


    @Inject(method = "setupFog", at = @At("TAIL"))
    private void setupFogMixin(FogData fog,
                               Camera camera,
                               ClientLevel level,
                               float renderDistance,
                               DeltaTracker deltaTracker,
                               CallbackInfo ci)
    {
        AtmosFogManager.applyAtmosFogs(fog,
                camera,
                level,
                renderDistance,
                deltaTracker);
    }
}
