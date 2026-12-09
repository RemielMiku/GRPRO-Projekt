package itumulator.world;

import itumulator.executable.DisplayInformation;
import java.awt.*;
import java.util.ArrayList;

public class Fungus extends Organism {
    boolean isBig;
    private int stepCounter;
    int spreadStep;
    int spredRadius = 3; /// can spread to carcasses within a radius of 3

    public Fungus(boolean isBig){
        this.isBig = isBig;
        if (isBig) {
            spreadStep = 104;
        } else {
            spreadStep = 20;
        }
    }

    @Override
    public void act(World world){
        super.act(world);
        infest(world);
    }

    @Override 
    public void dayCounter(World world){
        super.dayCounter(world);
        stepCounter++;
    }

    private ArrayList<Carcass> nearbyCarcasses(World world, Location loc){
        ArrayList<Carcass> Carcasses = new ArrayList<>();
        for (Location l : world.getSurroundingTiles(loc, spredRadius)){ 
            if (world.getTile(l) instanceof Carcass c){ 
                Carcasses.add(c);
            }
        }
        return Carcasses;
    }

    public void infest(World world){
        ArrayList<Carcass> Carcasses = nearbyCarcasses(world, getLocation());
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

    @Override
    public DisplayInformation getInformation(){
        if (isBig){
            return new DisplayInformation(Color.red, "fungi");
        } else {
            return new DisplayInformation(Color.red, "fungi-small");
        }
    }

}