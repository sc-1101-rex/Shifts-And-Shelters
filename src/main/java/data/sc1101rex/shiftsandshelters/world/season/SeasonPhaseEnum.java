package data.sc1101rex.shiftsandshelters.world.season;

public enum SeasonPhaseEnum
{
    EARLY("Early"),
    LATE("Late");

    private final String name;

    SeasonPhaseEnum(String name)
    {
        this.name = name;
    }

    public String getName()
    {
        return this.name;
    }
}
