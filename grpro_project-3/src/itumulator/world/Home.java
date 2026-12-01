package itumulator.world;

import java.util.*;

public abstract class Home implements NonBlocking{
    Set<Animal> inhabitants;
    Location location;

    public void enter(World world, Animal animal) {}
    public void exit(World world, Animal animal, Location location){}
    
}
