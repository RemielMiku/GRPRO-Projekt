package itumulator.world;

public abstract class Organism extends Objects{
    Location location;

    public int getAge() {
        return super.getAge();
    }
    public Location getLocation() {
        return location;
    }
    public void act(World world) {}
}
