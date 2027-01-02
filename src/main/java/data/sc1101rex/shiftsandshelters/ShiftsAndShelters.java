package data.sc1101rex.shiftsandshelters;

import data.sc1101rex.shiftsandshelters.block.ModBlocks;
import data.sc1101rex.shiftsandshelters.block.tag.ModBlockTags;
import data.sc1101rex.shiftsandshelters.client.particle.ModParticles;
import data.sc1101rex.shiftsandshelters.util.ModRegistries;
import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ShiftsAndShelters implements ModInitializer
{
	public static final String MOD_ID = "shiftsandshelters";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize()
	{
		ModBlocks.registerBlocks();
		ModBlockTags.registerBlockTags();

		ModParticles.registerParticleType();

		ModRegistries.registerModUtils();
	}

	public static Identifier id(String path)
	{
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
