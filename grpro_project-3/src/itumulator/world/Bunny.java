package itumulator.world;
import java.util.*;

public class Bunny extends Animal{

    Burrow burrow;

    public Bunny() {
        kidsAmount = 2;
        reproduceTimer = 0;
        cooldown = 2;
        maxAge = 10;
        adultAge = 2;
        oldAge = 15;
        searchRadius = 5;
        chanceOfBaby = 50;
        age = 0;
        daysWithoutFood = 0;
        child = new Bunny();

        home = burrow;
        newHome = new Burrow();
    }

    @Override
    public void act(World world){
        if (world.getCurrentTime() % 20 == 0){
            daysWithoutFood++;
            age++;
            if (reproduceTimer > 0) {
                reproduceTimer--;

            } 
        }
        if (daysWithoutFood >= 3 || age >= maxAge) {
            world.delete(this);
            return;
        }
        if (!world.isOnTile(this)) {
            if (world.isDay()) {
                getUp(world);
            }
            return;
        }

        if (world.isNight()) {
            sleep(world);
            return;
        }
        Move(world);

        if (daysWithoutFood >= 1) {
            eat(world, this);
        }
        if(canReproduce(this) && r.nextInt(100) < chanceOfBaby) {
            Animal partner = findOtherSameAnimal(world);
            if (partner != null && newChild(world)) {
                this.reproduceTimer = cooldown;
                partner.reproduceTimer = cooldown;
            }

        }


    }
}
