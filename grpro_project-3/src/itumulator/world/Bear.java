package itumulator.world;
import java.awt.*;
import java.util.*;
import java.util.List;
import itumulator.executable.DisplayInformation;

public class Bear extends Canivore {
    private Location territory;
    int territorySize;
    int napTimer;
    int napLength = 20;
    int huntRadius;
    
public Bear(Location territory) {

        this.territory = territory;
        territorySize = 3;

        adultAge = 10;
        isChild = true;
        oldAge = 20;

        kidsAmount = 2;
        reproduceTimer = 0;
        cooldown = 2;
        chanceOfBaby = 50;
        searchRadius = 5;
        huntRadius = 15;

        maxHealth = 100;
        currentHealth = maxHealth;

        daysWithoutFood = 0;
        maxDaysWithoutFood = 7;

        napTimer = 0;

        isBig = true;
        isSleeping = false;
    }

    

    @Override
        public Canivore createChild() {
        Bear baby = new Bear(territory);
        baby.age = 0;
        return baby;
    }

    public Location getTerritory() {
        return territory;
    }

    private boolean isVeryHungry() {
    return daysWithoutFood >= maxDaysWithoutFood - 2;
}

    private boolean isInsideTerritory(Location location) {
        int dx = location.getX() - territory.getX();
        int dy = location.getY() - territory.getY();

        return dx * dx + dy * dy <= territorySize * territorySize;
    }

    @Override
    public boolean eatable(Food food) {
        if (food instanceof Bush bush){
            return bush.Berries();
        }
        return food instanceof Carcass; 
    }

    @Override
    public void consume(World world, Object food) {
        if (food instanceof Bush bush) {
            bush.pick(); 
        } else {
            world.delete(food);
        }
        napTimer = napLength;
    }

    @Override
    public void moveAround(World world) {
        if (isVeryHungry()) {
            super.moveAround(world);   
            return;
        }

        Location now = world.getLocation(this);

        if (!isInsideTerritory(now)) {          
            goFromHereToHere(world, now, territory);
            return;
        }

        List<Location> valid = new ArrayList<>();
        for (Location loc : world.getEmptySurroundingTiles()) {
            if (isInsideTerritory(loc)) {
                valid.add(loc);
            }
        }
        if (valid.isEmpty()) {
            return;
        }
        world.move(this, valid.get(r.nextInt(valid.size())));
    }

    public void hunt(World world) {
        for (Location loc : world.getSurroundingTiles(territory, territorySize)) {
            if (!isInsideTerritory(loc)) {
                continue;
            }
            Object obj = world.getTile(loc);
            if (obj instanceof Animal prey && !sameAnimal(prey)) {
                if (daysWithoutFood < 1) {
                    prey.currentHealth -= 20;
                } else {
                    prey.currentHealth = 0;
                }
            }
        }
    }

    private boolean huntOutside(World world) {
    Location here = world.getLocation(this);
    Animal prey = null;
    Location preyLoc = null;
    int min = Integer.MAX_VALUE;

    for (Location l : world.getSurroundingTiles(here, huntRadius)) {
        if (world.getTile(l) instanceof Animal a && !sameAnimal(a)) {
            int d = distanceCalc(here, l);
            if (d < min) {
                prey = a;
                preyLoc = l;
                min = d;
            }
        }
    }
    if (prey == null) {
        return false;
    }

    if (min <= 1) {
        prey.createCarcass(world, prey.isBig); 
    } else {
        goFromHereToHere(world, here, preyLoc);
    }
    return true;
}

    private void bearRoutine(World world) {
        if (napTimer > 0) {
            isSleeping = true;
            napTimer--;  
            return;                                                   
        }
        isSleeping = false;

        if (isVeryHungry()) {
            if (eat(world) || huntOutside(world)) {
                return;
            }
        }

        hunt(world);
        super.dayTimeActivity(world);  
    }

    @Override
        public void dayTimeActivity(World world) {
        bearRoutine(world);
    }

    @Override
        public void nightTimeActivity(World world) {
        bearRoutine(world);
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
