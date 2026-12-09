package itumulator.world;

public abstract class Canivore extends Animal {
    
    boolean isHunting;

    @Override
    public abstract Canivore createChild();

    @Override 
    public boolean eatable(Food food) {
        if (food instanceof Carcass) {
            return true;
        }
        return false;
    }

    protected boolean isPrey(Animal a) {
        return !sameAnimal(a);
    }

    protected boolean hunt(World world, int radius) {
        Location here = world.getLocation(this);
        Animal prey = null;
        Location preyLoc = null;
        int min = Integer.MAX_VALUE;

        for (Location l : world.getSurroundingTiles(here, radius)) {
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
        } else {
            goFromHereToHere(world, here, preyLoc);
        }
        return true;
    }

    protected boolean findFood(World world, int huntRadius) {
        return eat(world) || hunt(world, huntRadius);
    }


}

