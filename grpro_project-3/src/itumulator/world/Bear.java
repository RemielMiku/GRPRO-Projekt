package itumulator.world;
import java.awt.*;
import java.util.*;
import java.util.List;

import itumulator.executable.DisplayInformation;

public class Bear extends Animal {

    boolean hasHome;
    //private Set<Location> territory = new HashSet<>();
    boolean isSleeping;
    boolean isHunting;
    private Location territory;
    
public Bear() {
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
    }

    public Bear(Location territory) {
        this.territory = territory;
    }

    public Location getTerritory() {
        return territory;
    }

    private boolean isInsideTerritory(Location location, int radius) {
        int dx = location.getX() - territory.getX();
        int dy = location.getY() - territory.getY();

        return dx * dx + dy * dy <= radius * radius;
    }
    
    public void moveInsideTerritory(World world) {
        Set<Location> destinations = world.getEmptySurroundingTiles();
        List<Location> list = new ArrayList<>(destinations);
        if (list.isEmpty()) {
                 return;
                }  
        Location one = list.get(r.nextInt(list.size()));
       if (isInsideTerritory(one, 5)) {
            world.move(this, one);
        }
    }

    /*public void animalInsideTerritory(World world) {
    for (Location loc : territory) {
        Object obj = world.getTile(loc);

        if (obj instanceof Animal animal && animal != this) {
            isHunting = true;
        }
    }
    } */

    @Override
    public Animal createChild(){
        return new Bear();
    }

    /*public void setTeritorie(Teritorie teritorie, World world) {
        Location currentLocation = world.getLocation(this);

        if (currentLocation == null) {
            return;
        }

        territory.clear();
        territory.add(currentLocation);
        territory.addAll(world.getSurroundingTiles(currentLocation, 1));
        hasHome = true;
        
    }*/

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
    }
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
