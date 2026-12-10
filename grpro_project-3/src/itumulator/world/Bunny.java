package itumulator.world;
import itumulator.executable.DisplayInformation;
import java.awt.*;

public class Bunny extends Herbivore{

    public Bunny() {
        start(40);
        kidsAmount = 2;
        reproduceTimer = 0;
        cooldown = 4;
        adultAge = 2;
        oldAge = 10;
        maxAge = 15;
        searchRadius = 5;
        chanceOfBaby = 25;
        isBig = false;
    }

    @Override
    public Home createHome(){
        return new Burrow();
    }

    @Override
    public boolean canUseHome(Home h){
        return h instanceof Burrow;
    }

    @Override
    public Animal createChild(){
        return new Bunny();
    }

    @Override
    public DisplayInformation getInformation(){
        if (!isChild){
            return new DisplayInformation(Color.white, "rabbit-large");
        } else {
            return new DisplayInformation(Color.white, "rabbit-small");
        }
    }
}
