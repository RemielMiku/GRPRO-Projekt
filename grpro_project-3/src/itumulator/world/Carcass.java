package itumulator.world;

import itumulator.executable.DisplayInformation;
import itumulator.executable.DynamicDisplayInformationProvider;
import java.awt.*;

public class Carcass extends Objects implements DynamicDisplayInformationProvider {
    String size = "big";

    public Carcass(String size){
        this.size = size;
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
            return new DisplayInformation(Color.orange, "carcass");
        } else {
            return new DisplayInformation(Color.orange, "carcass-small");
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