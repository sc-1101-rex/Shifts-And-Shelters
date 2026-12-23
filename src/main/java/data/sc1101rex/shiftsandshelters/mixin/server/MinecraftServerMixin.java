package data.sc1101rex.shiftsandshelters.mixin.server;

import data.sc1101rex.shiftsandshelters.world.storm.StormCell;
import data.sc1101rex.shiftsandshelters.world.storm.StormIntensityEnum;
import data.sc1101rex.shiftsandshelters.world.storm.StormTypeEnum;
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
            WorldStormManager.wipeStormCells();
            ci.cancel();
            return;
        }

        StormIntensityEnum stormCellIntensity = thundering ? StormIntensityEnum.DOWNPOUR : StormIntensityEnum.RAIN;

        BlockPos position = !serverPlayers.isEmpty()
                ? serverPlayers.getFirst().blockPosition()
                : overworld.getRespawnData().pos();

        StormCell stormCell = new StormCell.Builder()
                .type(StormTypeEnum.OROGRAPHIC)
                .intensity(stormCellIntensity)
                .position(position.getX(), position.getZ())
                .velocity(0.1D, 0.1D)
                .build();

        WorldStormManager.addStormCell(stormCell);
        ci.cancel();
    }
}
