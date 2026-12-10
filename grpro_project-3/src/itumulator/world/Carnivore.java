package itumulator.world;

import java.util.ArrayList;
import java.util.List;

public abstract class Carnivore extends Animal {
    protected int biteSize = 10;

    @Override 
    public boolean eatable(Food food) {
        return false;
    }

    protected boolean isPrey(Animal a) {
        return !(a instanceof Carcass) && !sameAnimal(a);
    }  

    protected boolean hunt(World world, int radius) {
        Location here = world.getLocation(this);
        Animal prey = null;
        Location preyLoc = null;
        int min = Integer.MAX_VALUE;

        for (Location l : world.getSurroundingTiles(here, radius)) {
            if (!canGoTo(l)) continue;
            if (world.getTile(l) instanceof Animal a && a != this && isPrey(a)) {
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
            return true;
        } 
        return goFromHereToHere(world, here, preyLoc);
    }

    protected boolean findFood(World world, int huntRadius) {
        return eat(world) || hunt(world, huntRadius);
    }

    protected void onBite(Carcass target) { }

    @Override
    public boolean eat(World world) {
        Location here = world.getLocation(this);

        List<Carcass> surroundingCarcasses = new ArrayList<>();
        for (Location l : world.getSurroundingTiles(here)) {
            if (world.getTile(l) instanceof Carcass c) {
                surroundingCarcasses.add(c);
            }
        }

        if (surroundingCarcasses.isEmpty()) {
            Location nearestLoc = null;
            int nearestDist = Integer.MAX_VALUE;

            for (Location l : world.getSurroundingTiles(here, searchRadius)) {
                if (world.getTile(l) instanceof Carcass) {
                    int d = distanceCalc(here, l);
                    if (d < nearestDist) {
                        nearestDist = d;
                        nearestLoc = l;
                    }
                }
            }

            if (nearestLoc == null) {
                return super.eat(world);
            }

            return goFromHereToHere(world, here, nearestLoc);
        }

        Carcass target = surroundingCarcasses.get(r.nextInt(surroundingCarcasses.size()));
        target.bite(biteSize);
        gainEnergy(target.nutrition());
        onBite(target);
        return true;
    }

}

