package itumulator.world;

public abstract class Canivore extends Animal {
    
    boolean isHunting;

    public Canivore() {
        
    }

    @Override
    public Animal createChild() {
        return new Canivore();
    }

    @Override 
    public boolean eatable(Food food) {
        if (food instanceof Carcass) {
            return true;
        }
        return false;
    }
}

