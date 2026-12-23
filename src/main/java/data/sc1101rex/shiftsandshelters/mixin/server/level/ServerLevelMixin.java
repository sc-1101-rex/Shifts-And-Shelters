package data.sc1101rex.shiftsandshelters.mixin.server.level;

import data.sc1101rex.shiftsandshelters.world.storm.WorldStormManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin
{
    @Inject(method = "advanceWeatherCycle", at = @At("HEAD"), cancellable = true)
    private void advanceWeatherCycleMixin(CallbackInfo ci)
    {
        ServerLevel serverLevel = (ServerLevel) (Object) this;
        if (serverLevel.dimension() != Level.OVERWORLD)
        {
            return;
        }

        WorldStormManager.spawnStormCell(serverLevel);
        WorldStormManager.updateStormOnClient(serverLevel);
        ci.cancel();
    }
}
