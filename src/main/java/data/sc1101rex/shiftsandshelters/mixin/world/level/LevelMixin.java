package data.sc1101rex.shiftsandshelters.mixin.world.level;

import data.sc1101rex.shiftsandshelters.math.storm.StormMath;
import data.sc1101rex.shiftsandshelters.world.storm.Storm;
import data.sc1101rex.shiftsandshelters.world.storm.WorldStormManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public abstract class LevelMixin
{
    @Inject(method = "precipitationAt", at = @At("HEAD"), cancellable = true)
    private void precipitationAtMixin(BlockPos pos,
                                      CallbackInfoReturnable<Biome.Precipitation> cir)
    {
        Level level = (Level) (Object) this;
        if (level.isClientSide()
                || level.dimension() != Level.OVERWORLD)
        {
            return;
        }

        double intensity = WorldStormManager.stormIntensityAt(pos.getX(), pos.getZ());
        if (StormMath.classifyIntensity(intensity) == Storm.Intensity.CLEAR
                || !level.canSeeSky(pos)
                || level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos).getY() > pos.getY())
        {
            cir.setReturnValue(Biome.Precipitation.NONE);
            return;
        }

        Biome biome = level.getBiome(pos).value();
        cir.setReturnValue(biome.getPrecipitationAt(pos, level.getSeaLevel()));
    }
}
