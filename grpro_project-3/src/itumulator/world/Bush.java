package itumulator.world;

import java.awt.Color;
import itumulator.executable.DisplayInformation;

public class Bush extends Organism implements Food {
    int regrowtime = 3;
    int counter = 0;
    Boolean berries = true;

    @Override
    public int nutrition() { 
        return 40; 
    }

    boolean Berries() {
        return berries;
    }

    public int pick() {
        if (!berries) {
            return 0;
        }
        berries = false;
        counter = regrowtime;
        return 1;
    }

    @Override 
    public void dayCounter(World world){
        if (!berries && world.getCurrentTime() % World.getTotalDayDuration() == 0) {
            counter--;
            if (counter <= 0) {
                berries = true;
            }
        }
    }

    @Override
    public DisplayInformation getInformation() {
        if (berries) {
            return new DisplayInformation(Color.blue, "bush-berries");
        }
        return new DisplayInformation(Color.green, "bush");
    }


}
