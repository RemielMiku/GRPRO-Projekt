package itumulator.world;

import java.awt.Color;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;

public class Bush implements Actor , NonBlocking, DynamicDisplayInformationProvider{
    int regrowtime = 3;
    int counter = 0;
    Boolean hasBerries = true;
    
    boolean hasBerries() {
        return hasBerries;
    }

    public int pick() {
        if (!hasBerries) {
            return 0;
        }
        hasBerries = false;
        counter = regrowtime;
        return 1;

    }
    @Override 
    public void act(World world) {
        if (!hasBerries && world.getCurrentTime() % World.getTotalDayDuration() == 0) {
            counter--;
            if (counter <= 0) {
                hasBerries = true;
            }
        }
    }

    @Override
    public DisplayInformation getInformation() {
        if (hasBerries) {
            return new DisplayInformation(Color.blue, "bush-berries");
        }
        return new DisplayInformation(Color.green, "bush");
    }


}
