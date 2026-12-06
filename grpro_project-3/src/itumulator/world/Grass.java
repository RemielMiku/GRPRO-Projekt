package itumulator.world;
import java.util.ArrayList;
import java.util.Random;

public class Grass extends Organism implements NonBlocking{
    double spreadRate;
    Random random = new Random();
    private int stepCounter;

    public Grass(World world, Location location, double spreadRate) {
        this.world = world;
        this.location = location;
        this.spreadRate = spreadRate;
    }

    @Override
    public void act(World world){
        stepCounter++;
        ArrayList<Location> empty = getSurroundingTilesWithoutNonBlocking(1);
        if (!empty.isEmpty()){
            Location tile = empty.get(random.nextInt(empty.size()));
            if (stepCounter>=5/spreadRate) {
                // spread grass on selected tile and set spreadrate of the new tile to random between 0.1 and 1.0 (spread every 20 ticks to spread every other tick)
                world.setTile(tile, new Grass(world, tile, random.nextDouble(0.1, 1.0)));
                stepCounter = 0;
            }
        }
    }

}