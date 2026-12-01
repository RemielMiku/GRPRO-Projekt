package itumulator.world;
import itumulator.simulator.Actor;

public class Objects implements Actor{
    int age;
    int maxAge;
    boolean isAlive = true;
    Location location;

    public int getAge() {
        return age;
    }
    public void act(World world){}
}
