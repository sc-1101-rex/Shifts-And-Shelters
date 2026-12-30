package data.sc1101rex.shiftsandshelters.world.season;

import data.sc1101rex.shiftsandshelters.data.SeasonSavedData;
import net.minecraft.server.MinecraftServer;

public class SeasonManager
{
    private static double currentYearProgress = 0D;
    private static SeasonSavedData activeSavedData;

    public static final double SEASON_PHASE_LENGTH = 0.125D;
    public static final double SEASON_LENGTH = 2 * SEASON_PHASE_LENGTH;

    public static void move(double toMove)
    {
        currentYearProgress += toMove;
        wrap();

        if (activeSavedData != null)
        {
            activeSavedData.setCurrentYearProgress(currentYearProgress);
            activeSavedData.setDirty();
        }
    }

    public static void load(MinecraftServer server)
    {
        activeSavedData = server.getDataStorage().computeIfAbsent(SeasonSavedData.TYPE);
        currentYearProgress = activeSavedData.getCurrentYearProgress();
    }

    private static void wrap()
    {
        while (currentYearProgress >= 1)
        {
            currentYearProgress -= 1;
        }

        while (currentYearProgress < 0)
        {
            currentYearProgress += 1;
        }
    }

    public static double currentProgress()
    {
        return currentYearProgress;
    }

    public static Season currentSeason()
    {
        double currentYearProgress = SeasonManager.currentProgress();

        int seasonIndex = (int) Math.floor(currentYearProgress / SEASON_LENGTH);
        return Season.values()[seasonIndex];
    }

    public static Season.Phase currentPhase()
    {
        double currentYearProgress = SeasonManager.currentProgress();

        int phaseIndex = (int) Math.floor(currentYearProgress / SEASON_PHASE_LENGTH) % 2;
        return Season.Phase.values()[phaseIndex];
    }
}
