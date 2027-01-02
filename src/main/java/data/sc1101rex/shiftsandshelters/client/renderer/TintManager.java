package data.sc1101rex.shiftsandshelters.client.renderer;

import data.sc1101rex.shiftsandshelters.math.season.SeasonMath;
import data.sc1101rex.shiftsandshelters.world.season.Season;
import data.sc1101rex.shiftsandshelters.world.season.SeasonManager;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ColorResolver;

public final class TintManager
{
    private static long lastRefreshedDay = Long.MIN_VALUE;
    private static Season lastRefreshedSeason = null;

    private TintManager()
    {
        throw new UnsupportedOperationException("You may not instantiate SeasonTintManager as an object!");
    }

    public static int applySeasonalTint(int baseColour,
                                        BlockPos pos,
                                        ColorResolver colourResolver)
    {
        int treeTint = ModTints.TREE_TINT.apply(new Tint.Context(baseColour,
                pos,
                colourResolver,
                SeasonManager.currentProgress()));
        return ModTints.GRASS_TINT.apply(new Tint.Context(treeTint,
                pos,
                colourResolver,
                SeasonManager.currentProgress()));
    }

    public static void load(Minecraft minecraft)
    {
        // If we are not currently on a world
        if (minecraft.level == null)
        {
            lastRefreshedDay = Long.MIN_VALUE;
            lastRefreshedSeason = null;
            return;
        }

        long currentDay = Math.floorDiv(minecraft.level.getOverworldClockTime(), SeasonMath.TICKS_IN_ONE_DAY);
        Season currentSeason = SeasonManager.currentSeason();

        if (lastRefreshedDay != currentDay || lastRefreshedSeason != currentSeason)
        {
            lastRefreshedDay = currentDay;
            lastRefreshedSeason = currentSeason;


            if (minecraft.player != null)
            {
                minecraft.level.clearTintCaches();

                int radius = minecraft.options.getEffectiveRenderDistance() * 16;
                BlockPos pos = minecraft.player.blockPosition();

                minecraft.levelExtractor.setSectionRangeDirty(
                        SectionPos.blockToSectionCoord(pos.getX() - radius),
                        minecraft.level.getMinSectionY(),
                        SectionPos.blockToSectionCoord(pos.getZ() - radius),
                        SectionPos.blockToSectionCoord(pos.getX() + radius),
                        minecraft.level.getMaxSectionY(),
                        SectionPos.blockToSectionCoord(pos.getZ() + radius));
            }
        }
    }
}
