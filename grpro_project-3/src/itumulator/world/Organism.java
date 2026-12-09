package itumulator.world;


public abstract class Organism extends Objects implements NonBlocking{

    protected int stepCounter;
    
    @Override
    public void act(World world) {
        dayCounter(world);
    }

    @Override
    public void dayCounter(World world) {
        super.dayCounter(world);   
        stepCounter++;            
    }
    
    protected boolean stepsReached(int limit) {
        if (stepCounter >= limit) {
            stepCounter = 0;
            return true;
        }
        return false;
    }

}