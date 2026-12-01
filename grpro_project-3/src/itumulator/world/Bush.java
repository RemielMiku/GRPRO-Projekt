package itumulator.world;

import java.awt.Color;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;

public class Bush implements Actor , NonBlocking, DynamicDisplayInformationProvider{
    int regrowtime = 3;
    int counter = 0;
    Boolean berries = true;
    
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
    public void act(World world) {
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
