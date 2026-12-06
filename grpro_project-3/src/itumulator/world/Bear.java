package itumulator.world;
import java.awt.*;
import java.util.*;
import itumulator.executable.DisplayInformation;

public class Bear extends Animal {

    private Set<Location> territory = new HashSet<>();
    boolean isSleeping;
    
public Bear() {
        this.maxHealth = 100;
        this.CurrentHealth = maxHealth;
        isSleeping = false;
        age = 0;
        adultAge = 10;
        isChild = false;
    }

    @Override
    public Animal createChild(){
        return new Bear();
    }

    public void setTeritorie(Teritorie teritorie, World world) {
        Location currentLocation = world.getLocation(this);
        if (currentLocation == null) {
            return;
        }
        territory.clear();
        territory.add(currentLocation);
        territory.addAll(world.getSurroundingTiles(currentLocation, 3));
    }

    public boolean isInsideTerritory(Location location) {
        return territory.contains(location);
    }

    public void sleep(){
        if (daysWithoutFood > 1) {
            CurrentHealth += 10;
            if (CurrentHealth > maxHealth) {
                CurrentHealth = maxHealth;
            }
            isSleeping = true;
        }
    }

    @Override
    public void act(World world) {
        if (age>=adultAge){
                isChild = false;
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
