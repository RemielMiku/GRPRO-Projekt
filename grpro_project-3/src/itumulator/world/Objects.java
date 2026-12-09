package itumulator.world;
import itumulator.simulator.Actor;
import java.util.*;
import itumulator.executable.DynamicDisplayInformationProvider;

public abstract class Objects implements Actor, DynamicDisplayInformationProvider{
    int age;
    int maxAge;
    boolean isAlive = true;
    Location location;
    Random r = new Random();

    public int getAge() {
        return age;
    }

    public Location getLocation() {
        return location;
    }

    @Override 
    public void act(World world){
        dayCounter(world);
    }

    public void dayCounter(World world){
        if (world.getCurrentTime() % 20 == 0){
            age++;
        }
    }

    public ArrayList<Location> getSurroundingTilesWithoutNonBlocking(int radius, World world){
        ArrayList<Location> SurroundingNonblockingTiles = new ArrayList<>();
        for (Location one : world.getSurroundingTiles(location, radius)){
            if (!world.containsNonBlocking(one)){
            SurroundingNonblockingTiles.add(one);
            }
        }
        return SurroundingNonblockingTiles;
    }
}
