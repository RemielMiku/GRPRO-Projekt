package itumulator.world;

public abstract class Herbivore extends Animal {

    protected Herbivore() {
        isSleeping = false;
        age = 0;
    }
    
    @Override 
        public boolean eatable(Food food) {
        if (food instanceof Grass) {
            return true;
        }
        return false;
    }
}
