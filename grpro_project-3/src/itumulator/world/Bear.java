package itumulator.world;
import itumulator.executable.DisplayInformation;
import java.awt.*;
import java.util.*;
import java.util.List;

public class Bear extends Carnivore {
    private Location territory;
    int territorySize;
    int napTimer;
    int napLength = 20;
    int huntRadius;
    int eatCooldown;
    int eatDelay = 3 * World.getTotalDayDuration();
    
public Bear(Location territory) {
        this.territory = territory;
        territorySize = 3;

        adultAge = 10;
        oldAge = 20;
        maxAge = 30;

        kidsAmount = 2;
        reproduceTimer = 0;
        cooldown = 2;
        chanceOfBaby = 50;
        searchRadius = 15;

        maxHealth = 100;
        maxEnergi = 100;

        currentHealth = maxHealth;
        currentEnergi = maxEnergi;
        
        isChild = true;
        isSleeping = false;
        age = 0;

        biteSize = 25;

        isBig = true;
    }

    @Override
    public Animal createChild() {
        return new Bear(territory);
    }

    public Location getTerritory() {
        return territory;
    }

    public boolean isVeryHungry() {
    return currentEnergi <= 20;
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
        return super.eatable(food);
    }

    private boolean canEat() {
        return currentEnergi <= 50;
    }

    public void finishMeal() {
        napTimer = napLength;
    }

    @Override
    public void consume(World world, Object food) {
        if (food instanceof Bush bush) {
            bush.pick();
        } else {
            world.delete(food);
        }
        finishMeal();
    }

    @Override
    public void moveAround(World world) {
        if (isVeryHungry()) {
            super.findFood(world, searchRadius);   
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
        currentEnergi -= 1;
    }

    private void defendTerritory(World world) {
        for (Location loc : world.getSurroundingTiles(territory, territorySize)) {
            if (!isInsideTerritory(loc)) {
                continue;
            }
            Object obj = world.getTile(loc);
            if (obj instanceof Animal prey && !(prey instanceof Carcass) && !sameAnimal(prey)) {
                if (currentEnergi >= 40) {
                    prey.currentHealth -= 20;
                } else {
                    prey.currentHealth = 0;
                }
            }
        }
    }

    @Override
    protected void onBite(Carcass target) {
        if (target.currentHealth <= 0) {
            finishMeal();
        }
    }

    private void bearRoutine(World world) {

        if (napTimer > 0) {
            isSleeping = true;
            napTimer--;
            currentEnergi = Math.min(currentEnergi + 70, maxEnergi);
            return;
        }
        isSleeping = false;

        if (canEat() && eat(world)) {
            return;
        }
        if (canEat() && hunt(world, huntRadius)) {
            return;
        }

        defendTerritory(world);
        moveAround(world);
        reproduce(world, findOtherSameAnimal(world));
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
