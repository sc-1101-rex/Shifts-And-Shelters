package data.sc1101rex.shiftsandshelters.mixin.world.level.block.state;

import data.sc1101rex.shiftsandshelters.block.behaviour.RandomTickDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.class)
public abstract class BlockBehaviourMixin
{
    @Inject(method = "isRandomlyTicking", at = @At("HEAD"), cancellable = true)
    private void isRandomlyTickingMixin(BlockState state,
                                        CallbackInfoReturnable<Boolean> cir)
    {
        if (state.is(Blocks.DIRT)
                || state.is(Blocks.GRASS_BLOCK)
                || state.is(Blocks.SNOW_BLOCK)
                || state.is(Blocks.POWDER_SNOW))
        {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "randomTick", at = @At("HEAD"))
    private void randomTickMixin(BlockState state,
                                 ServerLevel level,
                                 BlockPos pos,
                                 RandomSource random,
                                 CallbackInfo ci)
    {
        RandomTickDispatcher.bulkTick(state, level, pos, random);
    }
}
