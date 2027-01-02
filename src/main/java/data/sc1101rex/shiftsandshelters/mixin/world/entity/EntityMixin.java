package data.sc1101rex.shiftsandshelters.mixin.world.entity;

import data.sc1101rex.shiftsandshelters.block.tag.ModBlockTags;
import data.sc1101rex.shiftsandshelters.client.particle.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin
{
    @Shadow
    public abstract Level level();

    @Shadow
    public abstract void playSound(SoundEvent sound, float volume, float pitch);

    @Shadow
    @Final
    protected RandomSource random;

    @Shadow
    public abstract double getX();

    @Shadow
    public abstract double getZ();

    @Inject(method = "playStepSound", at = @At("TAIL"))
    private void playStepSoundMixin(BlockPos pos,
                                    BlockState blockState,
                                    CallbackInfo ci)
    {
        if (this.level().isRainingAt(pos.above())
                && blockState.is(ModBlockTags.SOAKABLE))
        {
            // Play Water Puddle Sound alongside whatever the block's default sound is
            this.playSound(SoundEvents.GENERIC_SPLASH,
                    0.30F,
                    1.5F + (this.random.nextFloat() - this.random.nextFloat()) * 0.20F);
            // Play the particle
            if (this.level().isClientSide())
            {
                this.level().addParticle(ModParticles.RIPPLE,
                        this.getX(),
                        pos.above().getY(),
                        this.getZ(),
                        0.0D, 0.0D, 0.0D);
                this.level().addParticle(ParticleTypes.SPLASH,
                        this.getX(),
                        pos.above().getY() + 0.05D,
                        this.getZ(),
                        0.0D, 0.0D, 0.0D);

                this.level().addParticle(ParticleTypes.FISHING,
                        this.getX(),
                        pos.above().getY() + 0.05D,
                        this.getZ(),
                        0.0D, 0.0D, 0.0D);
            }
        }
    }
}
