package itumulator.world;
import java.util.*;
import itumulator.simulator.Actor;

public abstract class Animal implements Actor{
    int maxHealth;
    int CurrentHealth;

    Home home;

    int age;
    int maxAge;
    int adultAge;
    int oldAge;

    int reproduceChance;
    int kidsAmount;
    int reproduceTimer;
    int cooldown;
    int chanceOfBaby;
    int searchRadius;
    
    int daysWithoutFood;

    Random r = new Random();

    @Override
    public void act(World world){

    }

    public Object returnClass(){
        return this.getClass();
    }

    public int getAge() {
        return age;
    }

     public Home getHome(){
        return home;
    }

    public boolean hasHome(){
        return home != null;
    }

    public void setHole(Home home){
        this.home = home;
    }

    public boolean sameAnimal(Animal animal){
        return animal.getClass() == this.getClass();
    }

    public void Move(World world){
        Set<Location> neighbours = world.getEmptySurroundingTiles();
            List<Location> list = new ArrayList<>(neighbours);
                if (list.isEmpty()) {
                 return;
                }       
            Location one = list.get(r.nextInt(list.size()));
            world.move(this, one);
    }

     public int distanceCalc(Location a, Location b){
        int dx = a.getX() - b.getX();
        int dy = a.getY() - b.getY();
        return (int) Math.sqrt(dx * dx + dy * dy);
    }

    boolean canReproduce(Animal animal) {
        return age >= adultAge && age < oldAge && reproduceTimer <= 0 && sameAnimal(this) && animal != this;
    }   

    private Animal findOtherSameAnimal(World world) {
        Location thisLocation = world.getLocation(this);
        for(Location loc : world.getSurroundingTiles(thisLocation)) {
            Object animal = world.getTile(loc);
            if(canReproduce(this)) {
                return (Animal) animal;
            }
        }
        return null;
    }

    public boolean newChild (World world){
            Set<Location> childLoc = world.getEmptySurroundingTiles(world.getLocation(this));
            List<Location> list = new ArrayList<>(childLoc);
            boolean born = false;

        for (int i = 0; i < kidsAmount && !list.isEmpty() ; i++) {
            int index = r.nextInt(list.size());
            Location place = list.remove(index);
            world.setTile(place, new );
            born = true;
        }
        return born;
    }

    public void eat(World world) {
        Location nowLocation = world.getLocation(this);
        Location eatLocation = null;
        int Dist = Integer.MAX_VALUE;
        for (Location loc : world.getSurroundingTiles(nowLocation, 10)) {
            if(world.getNonBlocking(loc) instanceof Grass && world.isTileEmpty(loc)){
                int dis = distanceCalc(nowLocation, loc);
                if (dis < Dist) {
                eatLocation = loc;
                Dist = dis;
                }
            }
        }
        if (eatLocation != null) {
           Object grass = world.getNonBlocking(eatLocation);
            world.move(this,eatLocation);
            world.delete(grass);
            daysWithoutFood = 0;

        }
    }


    public void sleep(World world){
        Location nowLocation = world.getLocation(this);
        if (hole == null){
             hole = findHole(world, nowLocation);
            if (hole == null && !dig(world, nowLocation)){
                move(world);
                return;
            }
        }
        Location holeLocation = world.getLocation(hole);
        if (distanceCalc(nowLocation, holeLocation) <= 1){
            world.remove(this);
        } else {
            goFromHereToHere(world, nowLocation, holeLocation);
        }
    }

    public boolean getUpBro(World world){
        if (hole == null){
            return false;
        }

        Location holeLocation = world.getLocation(hole);

        List<Location> available = new ArrayList<>(world.getEmptySurroundingTiles(holeLocation));
        if (world.isTileEmpty(holeLocation)) {
            available.add(holeLocation);
        }
        if (available.isEmpty()){
            return false;
        }
        world.setTile(available.get(r.nextInt(available.size())), this);
        return true;
    }

    public Hole findHole(World world, Location location){
        Hole h = null;
        int distance = Integer.MAX_VALUE;
        for (Location loc : world.getSurroundingTiles(location, searchRadius)){
            Object tile = world.getNonBlocking(loc);
            if (tile instanceof Hole && distanceCalc(location, loc) < distance){
                h = (Hole) tile;
                distance = distanceCalc(location, loc);
            }
        }
        return h;
    }

    public boolean dig(World world, Location location){
        if (world.containsNonBlocking(location)){
            return false;
        } else {
            Hole h = new Hole();
            world.setTile(location, h);
            this.hole = h;
            return true;
        }
    }

    public void goFromHereToHere(World world, Location from, Location to){
        List<Location> avalable = new ArrayList<>(world.getEmptySurroundingTiles(from));
        Collections.shuffle(avalable, r);
        Location test = null;
        int distance1 = distanceCalc(from, to);
        for (Location l : avalable){
            int distance2 = distanceCalc(l, to);
            if (distance2 < distance1){
                test = l;
                distance1 = distance2;
            }
        }
        if (test != null){
            world.move(this, test);
        }
    }

}
