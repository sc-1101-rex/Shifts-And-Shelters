package data.sc1101rex.shiftsandshelters;

import data.sc1101rex.shiftsandshelters.client.particle.ModParticles;
import data.sc1101rex.shiftsandshelters.client.renderer.ModTints;
import data.sc1101rex.shiftsandshelters.client.renderer.fog.environment.ModAtmosFogs;
import net.fabricmc.api.ClientModInitializer;

public class ShiftsAndSheltersClient implements ClientModInitializer
{
    @Override
    public void onInitializeClient()
    {
        ModParticles.registerParticleProvider();
        ModTints.registerTints();
        ModAtmosFogs.buildAtmosphericFogs();
    }
}
