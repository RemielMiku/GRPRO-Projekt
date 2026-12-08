package itumulator.world;

public abstract class Herbivore extends Animal {
    
    @Override 
        public boolean eatable(Food food) {
        if (food instanceof Grass) {
            return true;
        }
        return false;
    }
}
