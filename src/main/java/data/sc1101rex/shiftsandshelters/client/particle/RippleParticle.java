package data.sc1101rex.shiftsandshelters.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class RippleParticle extends SingleQuadParticle
{
    private static final FacingCameraMode LOOK_AT_XZ =
            (quaternion, camera, partialTick) ->
                    quaternion.rotationX((float) (-Math.PI / 2.0D));

    protected RippleParticle(ClientLevel level,
                             double x,
                             double y,
                             double z,
                             TextureAtlasSprite sprite)
    {
        super(level, x, y + 0.02D, z, 0.0D, 0.0D, 0.0D, sprite);
        this.lifetime = 14;
        this.quadSize = 0.12F;
        this.alpha = 0.85F;
        this.gravity = 0.0F;
    }

    @Override
    public @NonNull FacingCameraMode getFacingCameraMode()
    {
        return LOOK_AT_XZ;
    }

    @Override
    public void tick()
    {
        if (this.age++ >= this.lifetime)
        {
            this.remove();
            return;
        }

        // Increase the ring size
        float progress = this.age / (float) this.lifetime;
        this.quadSize = Mth.lerp(progress, 0.12F, 0.57F);
        this.alpha = Mth.lerp(progress, 0.85F, 0.0F);
    }

    @Override
    protected @NonNull Layer getLayer()
    {
        return Layer.TRANSLUCENT;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType>
    {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites)
        {
            this.sprites = sprites;
        }


        @Override
        public @Nullable Particle createParticle(SimpleParticleType options,
                                                 ClientLevel level,
                                                 double x,
                                                 double y,
                                                 double z,
                                                 double xAux,
                                                 double yAux,
                                                 double zAux,
                                                 RandomSource random)
        {
            return new RippleParticle(level, x, y, z, this.sprites.get(random));
        }
    }
}
