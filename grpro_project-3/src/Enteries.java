import itumulator.world.Location;

public class Enteries {
    public String type;
    public int amount;
    public Location Koordinater;
    public boolean infected;

    public Enteries(String type, int amount, Location Koordinater, boolean infected) {
        this.type = type;
        this.amount = amount;
        this.Koordinater = Koordinater;
        this.infected = infected;
    }
    
}
