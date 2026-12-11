package itumulator.world;
import java.util.ArrayList;

import itumulator.executable.DisplayInformation;

public class Grass extends Organism implements Food {
    double spreadRate;

    public Grass(World world, Location location, double spreadRate) {
        this.location = location;
        this.spreadRate = spreadRate;
    }

    @Override
    public int nutrition() { 
        return 30; 
    }

    @Override
    public void dayCounter(World world) {
        super.dayCounter(world);
        if (stepCounter < 5 / spreadRate) {
            return;
        }

        ArrayList<Location> empty = getSurroundingTilesWithoutNonBlocking(1, world);
        if (empty.isEmpty()){
            return;
        } 
        Location tile = empty.get(r.nextInt(empty.size()));
        world.setTile(tile, new Grass(world, tile, r.nextDouble(0.1, 1.0)));
        stepCounter = 0;
    }   

    @Override
    public DisplayInformation getInformation(){
        return new DisplayInformation(java.awt.Color.green, "grass");
    }

}