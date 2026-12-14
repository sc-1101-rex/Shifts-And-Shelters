package data.sc1101rex.shiftsandshelters.math;

public class WorldSeasonClock
{
    private static double currentYearProgress = 0D;

    public static double getCurrentYearProgress()
    {
        return currentYearProgress;
    }

    public static void moveYearProgress(double toMove)
    {
        currentYearProgress += toMove;
        wrapYearProgress();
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
