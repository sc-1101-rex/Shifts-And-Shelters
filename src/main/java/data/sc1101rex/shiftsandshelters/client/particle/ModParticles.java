package data.sc1101rex.shiftsandshelters.client.particle;

import data.sc1101rex.shiftsandshelters.ShiftsAndShelters;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

public class ModParticles
{
    public static final SimpleParticleType RIPPLE = FabricParticleTypes.simple();

    public static void registerParticleType()
    {
        Registry.register(BuiltInRegistries.PARTICLE_TYPE,
                ShiftsAndShelters.id("ripple"),
                RIPPLE);
    }

    public static void registerParticleProvider()
    {
        ParticleProviderRegistry.getInstance().register(RIPPLE, RippleParticle.Provider::new);
    }
}
