import itumulator.world.Location;

public class Enteries {
    public String type;
    public int amount;
    public Location coordinate;
    public boolean infected;

    public Enteries(String type, int amount, Location coordinate, boolean infected) {
        this.type = type;
        this.amount = amount;
        this.coordinate = coordinate;
        this.infected = infected;
    }
    
}
