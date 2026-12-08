package itumulator.world;

public abstract class Canivore extends Animal {

    public Canivore() {
        
    }

    @Override
    public Animal createChild() {
        return new Canivore();
    }

    
    
}
