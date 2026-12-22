package data.sc1101rex.shiftsandshelters.world.season;

import data.sc1101rex.shiftsandshelters.data.SeasonSavedData;
import net.minecraft.server.MinecraftServer;

public class WorldSeasonManager
{
    private static double currentYearProgress = 0D;
    private static SeasonSavedData activeSavedData;

    public static double getCurrentYearProgress()
    {
        return currentYearProgress;
    }

    public static void moveYearProgress(double toMove)
    {
        currentYearProgress += toMove;
        wrapYearProgress();

        if (activeSavedData != null)
        {
            activeSavedData.setCurrentYearProgress(currentYearProgress);
            activeSavedData.setDirty();
        }
    }

    public static void loadFromServer(MinecraftServer server)
    {
        activeSavedData = server.getDataStorage().computeIfAbsent(SeasonSavedData.TYPE);
        currentYearProgress = activeSavedData.getCurrentYearProgress();
    }

    private static void wrapYearProgress()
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
}
