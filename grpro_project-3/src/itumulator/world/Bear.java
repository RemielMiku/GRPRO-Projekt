package itumulator.world;
import java.awt.*;
import java.util.*;
import java.util.List;

import javax.annotation.processing.SupportedOptions;

import itumulator.executable.DisplayInformation;

public class Bear extends Animal {

    boolean isSleeping;
    boolean isHunting;
    private Location territory;
    int territorySize;
    
public Bear(Location territory) {

        this.territory = territory;
        adultAge = 10;
        isChild = false;

        kidsAmount = 2;
        reproduceTimer = 0;
        cooldown = 2;

        maxAge = 25;
        oldAge = 20;

        searchRadius = 5;
        chanceOfBaby = 50;
        daysWithoutFood = 0;

        territorySize = 3;
    }

    @Override
    public Animal createChild(){
        return new Bear(territory);
    }

    @Override 
    public boolean eatable(Food food) {
        if (food instanceof Carcass) {
            return true;
            
        } else if (food instanceof Bush bush) {
            bush.pick();
            return true;
        }
        return false;
    }

    public Location getTerritory() {
        return territory;
    }

    private boolean isInsideTerritory(Location location) {
        int dx = location.getX() - territory.getX();
        int dy = location.getY() - territory.getY();

        return dx * dx + dy * dy <= territorySize * territorySize;
    }
    
    public void moveInsideTerritory(World world) {
        Set<Location> destinations = world.getEmptySurroundingTiles();
        List<Location> validLocations = new ArrayList<>();

        for (Location loc : destinations) {
                if (isInsideTerritory(loc)) {
                    validLocations.add(loc);
                }   
        }

        if (validLocations.isEmpty()) {
                 return;
        }  

        Location destination = validLocations.get(r.nextInt(validLocations.size()));
        world.move(this, destination);
    }

    public void animalInsideTerritory(World world) {
        isHunting = false;
        
        for (Location loc : world.getSurroundingTiles(territory, territorySize)) {
            Object obj = world.getTile(loc);
            
            if (obj instanceof Animal animal && animal != this) {
                isHunting = true;
            return;
        }
    }
}

    public void hunt(World world) {
        for (Location loc : world.getSurroundingTiles(territory, 3)) {

            Object obj = world.getTile(loc);
            if (obj instanceof Animal enemy && enemy != this) {
                if (daysWithoutFood < 1) {
                enemy.currentHealth -= 20;
            } else {
                enemy.currentHealth = 0;
            }
        }
        isHunting = false;
    }
    }
    
    void eat(){

    }

    public void sleep(){
        if (daysWithoutFood < 1) {
            currentHealth += 10;
            if (currentHealth > maxHealth) {
                currentHealth = maxHealth;
            }
            isSleeping = true;
        }
    }

    @Override
    public void act(World world) {
        if (age>=adultAge){
            isChild = false;    
        }
        if (!isSleeping) {
            moveInsideTerritory(world);
        }
         if (world.getCurrentTime() % 20 == 0){
            daysWithoutFood++;
            age++;
            if (reproduceTimer > 0) {
                reproduceTimer--;

            } 
        }
        if(isHunting == true) {
            hunt(world);
        }
    }
    
    @Override
    public DisplayInformation getInformation(){
        if (!isChild && isSleeping){
            return new DisplayInformation(Color.white, "bear-sleeping");
        } else if (!isChild && !isSleeping){
            return new DisplayInformation(Color.white, "bear");
        } else {if (isChild && isSleeping){
                return new DisplayInformation(Color.white, "bear-small-sleeping");
        } else {
            return new DisplayInformation(Color.white, "bear-small");
            }
        }
    }
}
