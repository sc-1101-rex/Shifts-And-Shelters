package data.sc1101rex.shiftsandshelters.block.behaviour;

public interface BooleanPercolatable extends Percolatable<Boolean>
{
    @Override
    default boolean checkLegalPercolation(Boolean sourceValue, Boolean targetValue)
    {
        return sourceValue.equals(targetValue);
    }
}
