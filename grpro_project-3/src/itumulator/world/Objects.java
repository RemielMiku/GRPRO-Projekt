package itumulator.world;

public abstract class Objects {
    int age;
    int maxAge;
    boolean isAlive = true;

    public abstract int getAge();
    public abstract Location getLocation();

}
