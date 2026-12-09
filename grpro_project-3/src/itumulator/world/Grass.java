package itumulator.world;
import java.util.ArrayList;

import itumulator.executable.DisplayInformation;

public class Grass extends Organism implements Food {
    double spreadRate;
    private int stepCounter;

    public Grass(World world, Location location, double spreadRate) {
        this.location = location;
        this.spreadRate = spreadRate;
    }

    @Override
    public void act(World world){
        super.act(world);
    }

    @Override 
    public void dayCounter(World world){
        stepCounter++;
        if (location == null) {
            System.out.println("ERROR: Grass has no location!");
            return;
        }
        ArrayList<Location> empty = getSurroundingTilesWithoutNonBlocking(1, world);
        if (!empty.isEmpty()){
            Location tile = empty.get(r.nextInt(empty.size()));
            if (stepCounter>=5/spreadRate) {
                // spread grass on selected tile and set spreadrate of the new tile to random between 0.1 and 1.0 (spread every 20 ticks to spread every other tick)
                world.setTile(tile, new Grass(world, tile, r.nextDouble(0.1, 1.0)));
                stepCounter = 0;
            }
        }
    }

    @Override
    public DisplayInformation getInformation(){
        return new DisplayInformation(java.awt.Color.green, "grass");
    }

}