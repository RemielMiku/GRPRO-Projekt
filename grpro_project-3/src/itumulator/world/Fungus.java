package itumulator.world;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import java.awt.*;
import java.util.ArrayList;

public class Fungus extends Organism implements DynamicDisplayInformationProvider, NonBlocking{
    boolean isBig;
    private int stepCounter;
    int spreadStep;

    public Fungus(boolean isBig){
        this.isBig = isBig;
        if (isBig) {
            spreadStep = 104;
        } else {
            spreadStep = 20;
        }
    }
    
    @Override
    public DisplayInformation getInformation(){
        if (isBig){
            return new DisplayInformation(Color.red, "fungi");
        } else {
            return new DisplayInformation(Color.red, "fungi-small");
        }
    }

    private ArrayList<Carcass> nearbyCarcasses(World world, Location loc){
        ArrayList<Carcass> Carcasses = new ArrayList<>();
        for (Location l : world.getSurroundingTiles(loc, 3)){ /// can spread to carcasses within a radius of 3
            if (world.getTile(l) instanceof Carcass c){ 
                Carcasses.add(c);
            }
        }
        return Carcasses;
    }

    @Override
    public void act(World world){
        stepCounter++;
        age++;
        Location loc = world.getLocation(this);
        ArrayList<Carcass> Carcasses = nearbyCarcasses(world, loc);
        if (stepCounter>=spreadStep) {
            if (Carcasses.isEmpty()){
            world.delete(this);
            return;
            }
            for (Carcass c : Carcasses){
                c.infect();
            }
            stepCounter = 0;
        }

    }


}