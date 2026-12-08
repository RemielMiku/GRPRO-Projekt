package itumulator.world;

public abstract class Canivore extends Animal {
    
    boolean isHunting;
    Object food;

    public Canivore() {
        
    }

    @Override
    public Animal createChild() {
        return new Canivore();
    }
}

    
    
}
