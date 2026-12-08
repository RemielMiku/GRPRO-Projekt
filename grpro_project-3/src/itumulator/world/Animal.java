package itumulator.world;
import java.util.*;


public abstract class Animal extends Objects{
    int maxHealth;
    int currentHealth;

    Home home;
    Home newHome;

    int adultAge;
    int oldAge;
    boolean isChild;
    boolean isSleeping;

    int reproduceChance;
    int kidsAmount;
    int reproduceTimer;
    int cooldown;
    int chanceOfBaby;
    int searchRadius;
    
    int daysWithoutFood;
    int maxDaysWithoutFood;
    boolean isBig;

    public abstract Animal createChild();

    @Override
    public void act(World world){
        if (world.isDay()){
            dayTimeActivity(world);
        } else {
            nightTimeActivity(world);
        }
        healthCheck(world);
        ageCheck();
        Daycounter(world);
    }

    public Object returnClass(){
        return this.getClass();
    }

     public Home getHome(){
        return home;
    }

    public boolean hasHome(){
        return home != null;
    }

    public void setHome(Home home){
        this.home = home;
    }

    public boolean sameAnimal(Animal animal){
        return animal.getClass() == this.getClass();
    }

    boolean canReproduce() {
        return age >= adultAge && age < oldAge && reproduceTimer <= 0 && sameAnimal(this);
    }

    public void ageCheck(){
        if (age >= adultAge){
            isChild = false;
        } else {
            isChild = true;
        }
    }

    public void Daycounter(World world){
        if (world.getCurrentTime() % 20 == 0){
            daysWithoutFood++;
            age++;
        }
    }

    public void dayTimeActivity(World world){
        while(world.isDay()){
            getUp(world);
            if (getUp(world)){
                break;
            }
        }
        Move(world);
        reproduce(world, findOtherSameAnimal(world));
        if (daysWithoutFood == (maxDaysWithoutFood - 2)){
            eat(world, this);
        }
    }

    public void nightTimeActivity(World world){
        sleep(world);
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

    public void reproduce(World world, Animal partner){
        if (canReproduce() && partner.canReproduce() && reproduceTimer > 0 && r.nextInt(100) < chanceOfBaby){
            if (newChild(world)){
                this.reproduceTimer = cooldown;
                partner.reproduceTimer = cooldown;
            }
        }
    }

    public boolean newChild (World world){
            Set<Location> childLoc = world.getEmptySurroundingTiles(world.getLocation(this));
            List<Location> list = new ArrayList<>(childLoc);
            boolean born = false;

        for (int i = 0; i < kidsAmount && !list.isEmpty() ; i++) {
            int index = r.nextInt(list.size());
            Location place = list.remove(index);
            
            Animal baby = createChild();
            baby.isChild = true;

            world.setTile(place, baby);
            born = true;
        }

        return born;
    }

    public Animal findOtherSameAnimal(World world){
        Location thisLocation = world.getLocation(this);
        for(Location loc : world.getSurroundingTiles(thisLocation)) {
            Object otherAnimal = world.getTile(loc);
            if (otherAnimal instanceof Animal) {
                Animal partner = (Animal) otherAnimal;
                if (partner.canReproduce()) {
                    return partner;
                }
            }
        }
        return null;
    }

    public boolean eatable(Food food) {
        if (food instanceof Food) {
            return true;
        }
        return false;
    }

    public void eat(World world, Animal animal) {
        Location nowLocation = world.getLocation(this);
        Location eatLocation = null;
        int Dist = Integer.MAX_VALUE;
        for (Location loc : world.getSurroundingTiles(nowLocation, 10)) {
            if(world.getNonBlocking(loc) instanceof Food && eatable((Food) world.getNonBlocking(loc)) && world.isTileEmpty(loc)){
                int dis = distanceCalc(nowLocation, loc);
                if (dis < Dist) {
                eatLocation = loc;
                Dist = dis;
                }
            }
        }
        if (eatLocation != null && !(world.getNonBlocking(eatLocation) instanceof Bush)) {
           Object food = world.getNonBlocking(eatLocation);
            world.move(this,eatLocation);
            world.delete(food);
            daysWithoutFood = 0;
        }
    }

    public void sleep(World world){
        Location nowLocation = world.getLocation(this);
        if (home == null){
             home = findHome(world, nowLocation);
            if (home == null && !dig(world, nowLocation)){
                Move(world);
                return;
            }
        }
        Location homeLocation = world.getLocation(home);
        if (distanceCalc(nowLocation, homeLocation) <= 1){
            world.remove(this);
        } else {
            goFromHereToHere(world, nowLocation, homeLocation);
        }
    }

    public boolean getUp(World world){
        if (home == null){
            return false;
        }

        Location homeLocation = world.getLocation(home);

        List<Location> available = new ArrayList<>(world.getEmptySurroundingTiles(homeLocation));
        if (world.isTileEmpty(homeLocation)) {
            available.add(homeLocation);
        }
        if (available.isEmpty()){
            return false;
        }
        if (r.nextInt(100) < 50){
            world.setTile(available.get(r.nextInt(available.size())), this);
            return true;
        }
        return false;
    }

    public Home findHome(World world, Location location){
        Home h = null;
        int distance = Integer.MAX_VALUE;
        for (Location loc : world.getSurroundingTiles(location, searchRadius)){
            Object tile = world.getNonBlocking(loc);
            if (tile instanceof Home && distanceCalc(location, loc) < distance){
                h = (Home) tile;
                distance = distanceCalc(location, loc);
            }
        }
        return h;
    }

    public boolean dig(World world, Location location){
        if (world.containsNonBlocking(location)){
            return false;
        } else {
            Home h = newHome;
            world.setTile(location, h);
            this.home = h;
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

    private Location findFreeTileNear(World world, Home origin, int maxRadius) {
        Location center = world.getLocation(origin);

        if (world.isTileEmpty(center)){
            return center;
        }

        for (int radius = 1; radius <= maxRadius; radius++) {
            List<Location> free = new ArrayList<>();
            for (Location l : world.getSurroundingTiles(center, radius)) {
                if (world.isTileEmpty(l)) free.add(l);
            }
            if (!free.isEmpty()) return free.get(r.nextInt(free.size()));
        }
        return null;
    }

    public void createCarcass(World world, boolean isBig){
        Location deathLocation;

        if (world.isOnTile(this)){
            deathLocation = world.getLocation(this);
            world.remove(this);
        } else {
            deathLocation = findFreeTileNear(world, home, 3);
        }

        if (deathLocation != null){
             if (!isChild){
                world.setTile(deathLocation, new Carcass(isBig, false));
            } else {
                world.setTile(deathLocation, new Carcass(false, false));
            }
        } else {
            System.out.println("No room for carcass");   // temporary
        }
        world.delete(this);    
    }

    public void healthCheck(World world){
        if (currentHealth <= 0 || daysWithoutFood >= maxDaysWithoutFood || age >= oldAge){
            createCarcass(world, isBig);
        }
    }

}