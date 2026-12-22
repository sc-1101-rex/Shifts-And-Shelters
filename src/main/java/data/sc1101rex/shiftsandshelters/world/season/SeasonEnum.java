package data.sc1101rex.shiftsandshelters.world.season;

public enum SeasonEnum
{
    SPRING("Spring"),
    SUMMER("Summer"),
    FALL("Fall"),
    WINTER("Winter");

    private final String name;

    SeasonEnum(String name)
    {
        this.name = name;
    }

    public String getName()
    {
        return this.name;
    }
}
