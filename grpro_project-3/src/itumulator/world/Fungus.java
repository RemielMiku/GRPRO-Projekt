package itumulator.world;

import itumulator.executable.DisplayInformation;
import java.awt.*;
import java.util.ArrayList;

public class Fungus extends Organism {
    boolean isBig;
    int spreadStep;
    int spreadRadius = 3; /// can spread to carcasses within a radius of 3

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

    private ArrayList<Carcass> nearbyCarcasses(World world, Location loc){
        ArrayList<Carcass> Carcasses = new ArrayList<>();
        for (Location l : world.getSurroundingTiles(loc, spreadRadius)){ 
            if (world.getTile(l) instanceof Carcass c){ 
                Carcasses.add(c);
            }
        }
        return Carcasses;
    }

    public void infest(World world){
        if (!world.contains(this) || !world.isOnTile(this)) {
            return;
        }

        ArrayList<Carcass> carcasses = nearbyCarcasses(world, world.getLocation(this));
        if (stepCounter >= spreadStep) {
            if (carcasses.isEmpty()) {
                world.delete(this);
                return;
            }
            for (Carcass c : carcasses) {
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