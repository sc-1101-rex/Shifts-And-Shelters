package data.sc1101rex.shiftsandshelters.block;

import data.sc1101rex.shiftsandshelters.ShiftsAndShelters;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.function.Function;

public class ModBlocks
{
    public static final Block SOIL = registerBlock("soil",
            properties -> new SoilBlock(properties
                    .mapColor(MapColor.DIRT)
                    .strength(0.5F)
                    .speedFactor(0.65F)
                    .sound(BlockSoundSets.MUD)));

    private static Block registerBlock(String name,
                                       Function<BlockBehaviour.Properties, Block> function)
    {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, ShiftsAndShelters.id(name));
        Block toCreate = function.apply(BlockBehaviour.Properties.of().setId(key));

        registerBlockItem(name, toCreate);
        return Registry.register(BuiltInRegistries.BLOCK,
                ShiftsAndShelters.id(name),
                toCreate);
    }

    private static void registerBlockItem(String name,
                                          final Block block)
    {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, ShiftsAndShelters.id(name));

        Registry.register(BuiltInRegistries.ITEM,
                ShiftsAndShelters.id(name),
                new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(key)));
    }

    private static void addToItemGroups()
    {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS)
                .register(entries -> entries.accept(ModBlocks.SOIL));
    }

    public static void registerBlocks()
    {
        addToItemGroups();
    }
}
