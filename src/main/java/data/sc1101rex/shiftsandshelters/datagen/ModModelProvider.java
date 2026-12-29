package data.sc1101rex.shiftsandshelters.datagen;

import data.sc1101rex.shiftsandshelters.block.ModBlocks;
import data.sc1101rex.shiftsandshelters.block.SoilBlock;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;

public class ModModelProvider extends FabricModelProvider
{
    public ModModelProvider(FabricPackOutput output)
    {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators blockModelGenerators)
    {
        Identifier drySoilModel = ModelTemplates.CUBE_ALL.createWithSuffix(
                ModBlocks.SOIL,
                "_dry",
                TextureMapping.cube(Blocks.COARSE_DIRT),
                blockModelGenerators.modelOutput
        );
        Identifier wetSoilModel = ModelTemplates.CUBE_ALL.createWithSuffix(
                ModBlocks.SOIL,
                "_wet",
                TextureMapping.cube(Blocks.MUD),
                blockModelGenerators.modelOutput
        );

        blockModelGenerators.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(ModBlocks.SOIL)
                        .with(PropertyDispatch.initial(SoilBlock.WET)
                                .select(false, BlockModelGenerators.plainVariant(drySoilModel))
                                .select(true, BlockModelGenerators.plainVariant(wetSoilModel)))
        );

        blockModelGenerators.registerSimpleItemModel(ModBlocks.SOIL, drySoilModel);
    }

    @Override
    public void generateItemModels(ItemModelGenerators itemModelGenerators)
    {

    }
}
