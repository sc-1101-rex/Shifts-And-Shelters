package data.sc1101rex.shiftsandshelters.mixin.server;

import data.sc1101rex.shiftsandshelters.world.storm.Storm;
import data.sc1101rex.shiftsandshelters.world.storm.WorldStormManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(MinecraftServer.class)
public class MinecraftServerMixin
{
    @Inject(method = "setWeatherParameters", at = @At("HEAD"), cancellable = true)
    private void setWeatherParametersMixin(int clearTime,
                                           int rainTime,
                                           boolean raining,
                                           boolean thundering,
                                           CallbackInfo ci)
    {
        MinecraftServer server = (MinecraftServer) (Object) this;
        ServerLevel overworld = server.overworld();
        List<ServerPlayer> serverPlayers = overworld.players();

        // /weather clear
        if (!raining && !thundering)
        {
            WorldStormManager.wipe();
            ci.cancel();
            return;
        }

        Storm.Intensity stormCellIntensity = thundering ? Storm.Intensity.DOWNPOUR : Storm.Intensity.RAIN;

        BlockPos position = !serverPlayers.isEmpty()
                ? serverPlayers.getFirst().blockPosition()
                : overworld.getRespawnData().pos();

        Storm storm = new Storm.Builder()
                .type(Storm.Type.OROGRAPHIC)
                .intensity(stormCellIntensity)
                .pos(position.getX(), position.getZ())
                .vel(0.1D, 0.1D)
                .build();

        WorldStormManager.add(storm);
        ci.cancel();
    }
}
