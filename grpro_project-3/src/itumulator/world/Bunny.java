package itumulator.world;
import itumulator.executable.DisplayInformation;
import java.awt.*;

public class Bunny extends Animal{

    Burrow burrow;

    public Bunny() {
        kidsAmount = 2;
        reproduceTimer = 0;
        cooldown = 4;
        adultAge = 2;
        oldAge = 15;
        searchRadius = 5;
        chanceOfBaby = 25;
        age = 0;

        daysWithoutFood = 0;
        maxDaysWithoutFood = 3;

        maxHealth = 40;
        currentHealth = maxHealth;

        isBig = false;
        isSleeping = false;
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
    public boolean eatable(Food food) {
        if (food instanceof Grass) {
            return true;
        } 
        return false;
    }

    @Override
    public Animal createChild(){
        Bunny baby = new Bunny();
        baby.age = 0;
        return baby;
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
