package itumulator.world;

import itumulator.executable.DisplayInformation;
import java.awt.*;

public class Carcass extends Animal implements Food {
    boolean isBig;
    boolean infected;

    @Override
    public int nutrition() { 
        return 25; 
    }

    public Carcass(boolean isBig, boolean infected){
        this.isBig = isBig;
        this.infected = infected;
        if (isBig) {
            maxHealth = 100;
        } else {
            maxHealth = 60;
        }
        currentHealth = maxHealth;
    }

    @Override
    public void act(World world){
        dayCounter(world);
    }

    public boolean isInfected(){
        return infected;
    }

    public void infect(){
        infected = true;
    }

    public void bite(int biteSize){
        currentHealth -= biteSize;
    }

    @Override 
    public DisplayInformation getInformation(){
        if (isBig){
            if (infected){
                return new DisplayInformation(Color.orange, "carcass-fungus");
            } else {
                return new DisplayInformation(Color.orange, "carcass");
            }
        } else {
            if (infected){
                return new DisplayInformation(Color.orange, "carcass-small-fungus");
            } else {
                return new DisplayInformation(Color.orange, "carcass-small");
            }
        }
    }

    @Override
    public Animal createChild(){
        return new Carcass(false,false);
    }

    @Override
    public void dayCounter(World world) {
        currentHealth--;
        if (infected){
            currentHealth--;
        }

        if (currentHealth <= 0){
            if (infected){
                Location loc = world.getLocation(this);
                Object existing = world.getNonBlocking(loc);
                if (existing instanceof Grass){
                    world.delete(existing);
                } else if (existing != null) {
                    world.delete(this);
                    return;
                }
                world.setTile(loc, new Fungus(isBig));
            }
            world.delete(this);
            return;
        }
    }
}