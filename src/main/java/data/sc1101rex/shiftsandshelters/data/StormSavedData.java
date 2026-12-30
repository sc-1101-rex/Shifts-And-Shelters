package data.sc1101rex.shiftsandshelters.data;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import data.sc1101rex.shiftsandshelters.ShiftsAndShelters;
import data.sc1101rex.shiftsandshelters.world.storm.Storm;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.ArrayList;
import java.util.List;

public class StormSavedData extends SavedData
{
    private List<Storm> activeStorms;

    public static final SavedDataType<StormSavedData> TYPE = new SavedDataType<>(
            ShiftsAndShelters.id("active_storm_cells"),
            StormSavedData::new,
            RecordCodecBuilder.create(stormSavedDataInstance -> stormSavedDataInstance.group(
                    Storm.CODEC
                            .listOf()
                            .fieldOf("storm_cells")
                            .forGetter(StormSavedData::getActiveStormCells)
            ).apply(stormSavedDataInstance, StormSavedData::new)),
            DataFixTypes.LEVEL);

    public StormSavedData()
    {
        this.activeStorms = new ArrayList<>();
    }

    public StormSavedData(List<Storm> activeStorms)
    {
        this.activeStorms = new ArrayList<>(activeStorms);
    }

    public List<Storm> getActiveStormCells()
    {
        return this.activeStorms;
    }

    public void setActiveStormCells(List<Storm> activeStorms)
    {
        this.activeStorms.clear();
        this.activeStorms.addAll(activeStorms);
    }
}
