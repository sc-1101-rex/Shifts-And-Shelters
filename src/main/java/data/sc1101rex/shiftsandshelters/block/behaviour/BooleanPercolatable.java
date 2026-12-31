package data.sc1101rex.shiftsandshelters.block.behaviour;

public interface BooleanPercolatable extends Percolatable<Boolean>
{
    @Override
    default boolean isLegal(Boolean sourceValue, Boolean targetValue)
    {
        return sourceValue.equals(targetValue);
    }
}
