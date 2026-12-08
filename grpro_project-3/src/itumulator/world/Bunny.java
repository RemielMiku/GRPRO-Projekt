package itumulator.world;
import itumulator.executable.DisplayInformation;
import java.awt.*;

public class Bunny extends Animal{

    Burrow burrow;

    public Bunny() {
        kidsAmount = 2;
        reproduceTimer = 0;
        cooldown = 2;
        adultAge = 2;
        maxAge = 10;
        oldAge = 15;
        searchRadius = 5;
        chanceOfBaby = 50;
        age = 0;
        daysWithoutFood = 0;

        maxHealth = 40;
        currentHealth = maxHealth;

        home = burrow;
        newHome = new Burrow();

        isBig = false;
    }

    @Override
    public void act(World world){
        super.act(world);
    }

    @Override
    public DisplayInformation getInformation(){
        if (!isChild){
            return new DisplayInformation(Color.white, "rabbit-large");
        } else {
            return new DisplayInformation(Color.white, "rabbit-small");
        }
    }

    @Override
    public Animal createChild(){
        return new Bunny();
    }

}
