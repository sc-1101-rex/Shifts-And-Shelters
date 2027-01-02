package data.sc1101rex.shiftsandshelters.client.renderer;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

public class ModTints
{
    // Tree Tints
    public static final Tint EARLY_SPRING_TREE_TINT =
            new Tint.Builder()
                    .colour(0xFF9BE84E)
                    .resolver(BiomeColors.FOLIAGE_COLOR_RESOLVER)
                    .endAt(0.125D)
                    .strength(0.65D)
                    .build();
    public static final Tint LATE_SPRING_TREE_TINT =
            new Tint.Builder()
                    .colour(0xFF45C44E)
                    .resolver(BiomeColors.FOLIAGE_COLOR_RESOLVER)
                    .endAt(0.250D)
                    .strength(0.60D)
                    .build();
    public static final Tint SUMMER_TREE_TINT =
            new Tint.Builder()
                    .colour(0xFF2CA33E)
                    .resolver(BiomeColors.FOLIAGE_COLOR_RESOLVER)
                    .endAt(0.500D)
                    .strength(0.55D)
                    .build();
    public static final Tint EARLY_FALL_TREE_TINT =
            new Tint.Builder()
                    .colour(0xFFE8C428)
                    .resolver(BiomeColors.FOLIAGE_COLOR_RESOLVER)
                    .endAt(0.625D)
                    .strength(0.70D)
                    .build();
    public static final Tint LATE_FALL_TREE_TINT =
            new Tint.Builder()
                    .colour(0xFFE07A19)
                    .resolver(BiomeColors.FOLIAGE_COLOR_RESOLVER)
                    .endAt(0.750D)
                    .strength(0.75D)
                    .build();
    public static final Tint WINTER_TREE_TINT =
            new Tint.Builder()
                    .colour(0xFFD6ECFF)
                    .resolver(BiomeColors.FOLIAGE_COLOR_RESOLVER)
                    .endAt(1.000D)
                    .strength(0.55D)
                    .build();

    // Grass Tints
    public static final Tint EARLY_SPRING_GRASS_TINT =
            new Tint.Builder()
                    .colour(0xFFA8F058)
                    .resolver(BiomeColors.GRASS_COLOR_RESOLVER)
                    .endAt(0.125D)
                    .strength(0.80D)
                    .build();
    public static final Tint LATE_SPRING_GRASS_TINT =
            new Tint.Builder()
                    .colour(0xFF52D15A)
                    .resolver(BiomeColors.GRASS_COLOR_RESOLVER)
                    .endAt(0.250D)
                    .strength(0.80D)
                    .build();
    public static final Tint SUMMER_GRASS_TINT =
            new Tint.Builder()
                    .colour(0xFF36AD46)
                    .resolver(BiomeColors.GRASS_COLOR_RESOLVER)
                    .endAt(0.500D)
                    .strength(0.80D)
                    .build();
    public static final Tint EARLY_FALL_GRASS_TINT =
            new Tint.Builder()
                    .colour(0xFFD4B83C)
                    .resolver(BiomeColors.GRASS_COLOR_RESOLVER)
                    .endAt(0.625D)
                    .strength(0.80D)
                    .build();
    public static final Tint LATE_FALL_GRASS_TINT =
            new Tint.Builder()
                    .colour(0xFFB59442)
                    .resolver(BiomeColors.GRASS_COLOR_RESOLVER)
                    .endAt(0.750D)
                    .strength(0.80D)
                    .build();
    public static final Tint WINTER_GRASS_TINT =
            new Tint.Builder()
                    .colour(0xFFD6ECFF)
                    .resolver(BiomeColors.GRASS_COLOR_RESOLVER)
                    .endAt(1.000D)
                    .strength(0.65D)
                    .build();

    public static final TintSequence TREE_TINT =
            new TintSequence.Builder()
                    .add(EARLY_SPRING_TREE_TINT)
                    .add(LATE_SPRING_TREE_TINT)
                    .add(SUMMER_TREE_TINT)
                    .add(EARLY_FALL_TREE_TINT)
                    .add(LATE_FALL_TREE_TINT)
                    .add(WINTER_TREE_TINT)
                    .build();
    public static final TintSequence GRASS_TINT =
            new TintSequence.Builder()
                    .add(EARLY_SPRING_GRASS_TINT)
                    .add(LATE_SPRING_GRASS_TINT)
                    .add(SUMMER_GRASS_TINT)
                    .add(EARLY_FALL_GRASS_TINT)
                    .add(LATE_FALL_GRASS_TINT)
                    .add(WINTER_GRASS_TINT)
                    .build();

    public static void registerTints()
    {
        BlockColorRegistry.register(List.of(BlockTintSources.foliage()), Blocks.BIRCH_LEAVES);

        ClientTickEvents.END_CLIENT_TICK.register(TintManager::load);
    }
}
