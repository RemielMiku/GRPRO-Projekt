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
    }

    @Override
    public DisplayInformation getInformation(){
        if (!isChild){
            return new DisplayInformation(Color.white, "rabbit-large");
        } else {
            return new DisplayInformation(Color.white, "rabbit-small");
        }
    }

    void die(){
        if (currentHealth <= 0){
            System.out.println("BUNNY IS DIED! U NUU!!");
        }
    }

    @Override
    public Animal createChild(){
        return new Bunny();
    }

    @Override
    public void act(World world){
        if (age>=adultAge){
            isChild = false;
        }
        if (world.getCurrentTime() % 20 == 0){
            daysWithoutFood++;
            age++;
            if (reproduceTimer > 0) {
                reproduceTimer--;

            } 
        }
        if (daysWithoutFood >= 3 || age >= maxAge) {
            System.out.println("BUNNY IS DIED! U NUU!!");
            die(world, false);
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

        if (daysWithoutFood >= 1) {
            eat(world, this);
        }
        if(canReproduce() && r.nextInt(100) < chanceOfBaby) {
            Animal partner = findOtherSameAnimal(world);
            if (partner != null && newChild(world)) {
                this.reproduceTimer = cooldown;
                partner.reproduceTimer = cooldown;
            }

        }
        
        Move(world);
    }
}
