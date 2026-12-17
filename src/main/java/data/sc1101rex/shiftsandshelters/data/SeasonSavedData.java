package data.sc1101rex.shiftsandshelters.data;

import com.mojang.serialization.Codec;
import data.sc1101rex.shiftsandshelters.ShiftsAndShelters;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public class SeasonSavedData extends SavedData
{
    private double currentYearProgress;

    public static final Codec<SeasonSavedData> CODEC =
            Codec.DOUBLE.fieldOf("current_year_progress")
                    .codec().xmap(SeasonSavedData::new, SeasonSavedData::getCurrentYearProgress);

    public static final SavedDataType<SeasonSavedData> TYPE = new SavedDataType<>(
            ShiftsAndShelters.id("season_year_progress"),
            () -> new SeasonSavedData(0.0D),
            CODEC,
            DataFixTypes.LEVEL);

    public SeasonSavedData(double currentYearProgress)
    {
        this.currentYearProgress = currentYearProgress;
    }

    public double getCurrentYearProgress()
    {
        return this.currentYearProgress;
    }

    public void setCurrentYearProgress(double progress)
    {
        this.currentYearProgress = progress;
    }
}
