package itumulator.world;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import java.awt.*;

public class Carcass extends Objects implements DynamicDisplayInformationProvider {
    String size = "big";
    boolean infected;

    public Carcass(String size, boolean infected){
        this.size = size;
        this.infected = infected;
        age = 0;
        if (size.equals("big")) {
            maxAge = 20;
        } else if (size.equals("small")){
            maxAge = 10;
        } else {
            throw new IllegalArgumentException("Invalid size!");
        }
    }

    @Override 
    public DisplayInformation getInformation(){
        if (size.equals("big")){
            if (infected){
                return new DisplayInformation(Color.orange, "carcass-fungus");
            } else {
                return new DisplayInformation(Color.orange, "carcass");
            }
        } else {
            if (infected){
                return new DisplayInformation(Color.orange, "carcass-small-fungus");
            } else {
                return new DisplayInformation(Color.orange, "carcass-small");
            }
        }
    }

    @Override
    public void act(World world) {
        age++;
        if (age>maxAge){
            world.delete(this);
            return;
        }
    }
}