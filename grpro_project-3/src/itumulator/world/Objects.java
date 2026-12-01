package itumulator.world;
import itumulator.simulator.Actor;

public abstract class Objects implements Actor{
    int age;
    int maxAge;
    boolean isAlive = true;
    Location location;

    public int getAge() {
        return age;
    }
    public void act(World world){}
}
