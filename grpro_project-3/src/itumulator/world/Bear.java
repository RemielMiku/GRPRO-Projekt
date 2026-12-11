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
    
public Bear(Location territory) {
    start(100);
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
        return getEnergy() < 30;
    }

    @Override
    protected boolean canGoTo(Location loc) {
        return isVeryHungry() || isInsideTerritory(loc);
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
    public void consume(World world, Food food) {
        gainEnergy(food.nutrition());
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
            if (!findFood(world, searchRadius)) {
                super.moveAround(world);
            } 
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
        if (!valid.isEmpty()) {
            world.move(this, valid.get(r.nextInt(valid.size())));
            useEnergy(1);
        }
    }

    private void defendTerritory(World world) {
         Location here = world.getLocation(this);
            for (Location loc : world.getSurroundingTiles(here)) {
                if (isInsideTerritory(loc) && world.getTile(loc) instanceof Animal a && !(a instanceof Carcass) && !sameAnimal(a)) {
                a.takeDamage(20);
                useEnergy(1);
                return;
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
            gainEnergy(10);
                if (getEnergy() > 50){
                    heal(10);
                }
            return;
        }
        isSleeping = false;

        if (canEat() && eat(world)) {
            return;
        }
        if (canEat() && hunt(world, searchRadius)) {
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
