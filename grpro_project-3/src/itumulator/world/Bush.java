package itumulator.world;

import java.awt.Color;
import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import itumulator.simulator.Actor;

public class Bush implements Actor , NonBlocking, DynamicDisplayInformationProvider{
    int regrowtime = 3;
    int counter = 0;
    Boolean Berries = true;
    
    boolean hasBerries() {
        return Berries;
    }

    public int pick() {
        if (!Berries) {
            return 0;
        }
        Berries = false;
        counter = regrowtime;
        return 1;

    }
    @Override 
    public void act(World world) {
        if (!Berries && world.getCurrentTime() % World.getTotalDayDuration() == 0) {
            counter--;
            if (counter <= 0) {
                Berries = true;
            }
        }
    }

    @Override
    public DisplayInformation getInformation() {
        if (Berries) {
            return new DisplayInformation(Color.blue, "bush-berries");
        }
        return new DisplayInformation(Color.green, "bush");
    }


}
