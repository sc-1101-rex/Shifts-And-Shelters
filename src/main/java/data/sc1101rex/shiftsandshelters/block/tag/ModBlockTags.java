package data.sc1101rex.shiftsandshelters.block.tag;

import data.sc1101rex.shiftsandshelters.ShiftsAndShelters;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class ModBlockTags
{
    public static final TagKey<Block> DRYABLE =
            TagKey.create(Registries.BLOCK, ShiftsAndShelters.id("dryable"));
    public static final TagKey<Block> SOAKABLE =
            TagKey.create(Registries.BLOCK, ShiftsAndShelters.id("soakable"));
    public static final TagKey<Block> MELTABLE =
            TagKey.create(Registries.BLOCK, ShiftsAndShelters.id("meltable"));

    public static void registerBlockTags() {}
}
