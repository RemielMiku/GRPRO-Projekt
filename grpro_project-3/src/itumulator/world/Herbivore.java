package itumulator.world;

public abstract class Herbivore extends Animal {
    
    public void eatGrass(World world, Animal animal) {
        Location nowLocation = world.getLocation(this);
        Location eatLocation = null;
        int Dist = Integer.MAX_VALUE;
        for (Location loc : world.getSurroundingTiles(nowLocation, 10)) {
            if(world.getNonBlocking(loc) instanceof Grass && world.isTileEmpty(loc)){
                int dis = distanceCalc(nowLocation, loc);
                if (dis < Dist) {
                eatLocation = loc;
                Dist = dis;
                }
            }
        }
        if (eatLocation != null) {
           Object grass = world.getNonBlocking(eatLocation);
            world.move(this,eatLocation);
            world.delete(grass);
            daysWithoutFood = 0;
        }
    }
}
