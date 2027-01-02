package data.sc1101rex.shiftsandshelters.mixin.client.renderer;

import data.sc1101rex.shiftsandshelters.client.renderer.TintManager;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ColorResolver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BiomeColors.class)
public abstract class BiomeColoursMixin
{
    @Inject(method = "getAverageColor", at = @At("RETURN"), cancellable = true)
    private static void getAverageColourMixin(BlockAndTintGetter level,
                                              BlockPos pos,
                                              ColorResolver colourResolver,
                                              CallbackInfoReturnable<Integer> cir)
    {
        cir.setReturnValue(TintManager.applySeasonalTint(cir.getReturnValueI(),
                pos,
                colourResolver));
    }
}
