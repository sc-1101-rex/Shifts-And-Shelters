package data.sc1101rex.shiftsandshelters.data;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import data.sc1101rex.shiftsandshelters.ShiftsAndShelters;
import data.sc1101rex.shiftsandshelters.world.storm.StormCell;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.ArrayList;
import java.util.List;

public class StormSavedData extends SavedData
{
    private List<StormCell> activeStormCells;

    public static final SavedDataType<StormSavedData> TYPE = new SavedDataType<>(
            ShiftsAndShelters.id("active_storm_cells"),
            StormSavedData::new,
            RecordCodecBuilder.create(stormSavedDataInstance -> stormSavedDataInstance.group(
                    StormCell.CODEC
                            .listOf()
                            .fieldOf("storm_cells")
                            .forGetter(StormSavedData::getActiveStormCells)
            ).apply(stormSavedDataInstance, StormSavedData::new)),
            DataFixTypes.LEVEL);

    public StormSavedData()
    {
        this.activeStormCells = new ArrayList<>();
    }

    public StormSavedData(List<StormCell> activeStormCells)
    {
        this.activeStormCells = new ArrayList<>(activeStormCells);
    }

    public List<StormCell> getActiveStormCells()
    {
        return this.activeStormCells;
    }

    public void setActiveStormCells(List<StormCell> activeStormCells)
    {
        this.activeStormCells.clear();
        this.activeStormCells.addAll(activeStormCells);
    }
}
