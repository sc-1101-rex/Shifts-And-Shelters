package data.sc1101rex.shiftsandshelters.datagen;

import data.sc1101rex.shiftsandshelters.block.ModBlocks;
import data.sc1101rex.shiftsandshelters.block.tag.ModBlockTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;

import java.util.concurrent.CompletableFuture;

public class ModBlockTagProvider extends FabricTagsProvider.BlockTagsProvider
{
    public ModBlockTagProvider(FabricPackOutput output,
                               CompletableFuture<HolderLookup.Provider> registryLookupFuture)
    {
        super(output, registryLookupFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries)
    {
        this.builder(ModBlockTags.DRYABLE)
                .add(Blocks.MUD.properties().blockIdOrThrow());

        this.builder(ModBlockTags.SOAKABLE)
                .add(Blocks.DIRT.properties().blockIdOrThrow())
                .add(Blocks.GRASS_BLOCK.properties().blockIdOrThrow())
                .add(ModBlocks.SOIL.properties().blockIdOrThrow());

        this.builder(ModBlockTags.MELTABLE)
                .add(Blocks.SNOW.properties().blockIdOrThrow())
                .add(Blocks.SNOW_BLOCK.properties().blockIdOrThrow())
                .add(Blocks.POWDER_SNOW.properties().blockIdOrThrow());

        this.builder(BlockTags.MINEABLE_WITH_SHOVEL)
                .add(ModBlocks.SOIL.properties().blockIdOrThrow());
    }
}
