package itumulator.world;
import itumulator.simulator.Actor;
import java.util.*;

public abstract class Objects implements Actor{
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

    public void act(World world){}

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
