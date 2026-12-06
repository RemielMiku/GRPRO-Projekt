package itumulator.world;

import java.util.ArrayList;

public abstract class Organism extends Objects{
    protected Location location;
    protected World world;

    public int getAge() {
        return super.getAge();
    }
    public Location getLocation() {
        return location;
    }
    public void act(World world) {}

    protected ArrayList<Location> getSurroundingTilesWithoutNonBlocking(int radius){
        ArrayList<Location> SurroundingNonblockingTiles = new ArrayList<>();
        for (Location l : world.getSurroundingTiles(location, radius)){
            if (!world.containsNonBlocking(l)){
            SurroundingNonblockingTiles.add(l);
            }
        }
        return SurroundingNonblockingTiles;
    }
    
}