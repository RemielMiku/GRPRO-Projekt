package itumulator.world;
import java.util.*;


public abstract class Animal extends Objects{
    int maxHealth;
    int currentHealth;

    Home home;

    int adultAge;
    int oldAge;
    boolean isChild;
    boolean isSleeping;

    int kidsAmount;
    int reproduceTimer;
    int cooldown;
    int chanceOfBaby;
    int searchRadius;
    
    boolean isBig;

    int currentEnergi;
    int maxEnergi;


    protected void start(int maxHealth) {
        this.maxHealth = maxHealth;
        currentHealth = maxHealth;
        maxEnergi = 100;
        currentEnergi = maxEnergi;
        isChild = true;
        isSleeping = false;
        age = 0;
    }

    public abstract Animal createChild();

    //Fungere som en skabelon over de metoder de felste af dyrene kalder hvert tick.
    @Override
    public void act(World world){
        if (checkDeath(world)){
            return;
        }
        if (world.isDay()){
            dayTimeActivity(world);
        }
        if (world.isNight()){
            nightTimeActivity(world);
        }
        updateCondition();
        ageCheck();
        super.act(world);
    }

    public void gainEnergy(int amount) {
        currentEnergi = Math.min(currentEnergi + amount, maxEnergi);
    }  

    public void useEnergy(int amount) {
        currentEnergi = Math.max(currentEnergi- amount, 0);
    }

    public void takeDamage(int amount) {
        currentHealth = Math.max(currentHealth - amount, 0);
    }

    public void heal(int amount) {
        currentHealth = Math.min(currentHealth + amount, maxHealth);
    }

    public int getHealth() { 
        return currentHealth; 
    }

    protected boolean canGoTo(Location loc) {
        return true;
    } 

    public int getEnergy() { 
        return currentEnergi; 
    }

    public Home createHome(){
        return null;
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

    public boolean canUseHome(Home h){
        return true;
    }

    public boolean sameAnimal(Animal animal){
        return animal.getClass() == this.getClass();
    }

    boolean canReproduce() {
        return age >= adultAge && reproduceTimer <= 0;
    }

    private void updateCondition() {
        if (currentEnergi == 0) {
            takeDamage(1);      
        } else if (isSleeping && currentEnergi > 50) {
            heal(2);            
        }
    }

    public void ageCheck(){
        if (age < adultAge){
            isChild = true;
            maxEnergi = 100;
        } else if (age >= oldAge){
            isChild = false; 
            maxEnergi = 50;
        } else {
            isChild = false;
            maxEnergi = 80;
        }

        currentEnergi = Math.min(currentEnergi, maxEnergi);
    }

    @Override 
    public void dayCounter(World world){
        if (world.getCurrentTime() % 20 == 0){
            age++;
            if (reproduceTimer > 0){
                reproduceTimer--;
            }
        }
    }

    public void dayTimeActivity(World world){
        if (isSleeping){
            getUp(world);
            return; 
        }
        boolean usedMove = false;
        if (currentEnergi <= 40){
            usedMove = eat(world);
        }
        if (!usedMove){
            moveAround(world);
        }
        reproduce(world, findOtherSameAnimal(world));
    }

    public void nightTimeActivity(World world){
        if (isSleeping){
            return;
        }
        sleep(world);
    }

    public void moveAround(World world){
        Set<Location> neighbours = world.getEmptySurroundingTiles();
            List<Location> list = new ArrayList<>(neighbours);
                if (list.isEmpty()) {
                 return;
                }       
            Location one = list.get(r.nextInt(list.size()));
            world.move(this, one);
            currentEnergi -= 1;
    }

    public int distanceCalc(Location a, Location b){
        return Math.max(Math.abs(a.getX() - b.getX()),
                        Math.abs(a.getY() - b.getY()));
    }

    public void reproduce(World world, Animal partner){
        if (partner == null || !sameAnimal(partner)) {
            return;
        }
        if (canReproduce() && partner.canReproduce() && currentEnergi > 30 && r.nextInt(100) < chanceOfBaby){
            if (newChild(world)){
                this.reproduceTimer = cooldown;
                partner.reproduceTimer = cooldown;
                this.currentEnergi -= 10;
                partner.currentEnergi -= 10;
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
            baby.home = this.home;

            world.setTile(place, baby);
            born = true;
        }

        return born;
    }

    public Animal findOtherSameAnimal(World world){
        Location thisLocation = world.getLocation(this);
        for(Location loc : world.getSurroundingTiles(thisLocation)) {
            Object otherAnimal = world.getTile(loc);
            if (otherAnimal instanceof Animal partner && partner != this && sameAnimal(partner) && partner.canReproduce()) {
                return partner;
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

    public void consume(World world, Food food){
        gainEnergy(food.nutrition());
        world.delete(food);
    }

    public boolean eat(World world) {
        Location nowLocation = world.getLocation(this);
        Location eatLocation = null;
        Food targetFood = null;
        int minDistance = Integer.MAX_VALUE;

    for (Location loc : world.getSurroundingTiles(nowLocation, searchRadius)) {
        if (!canGoTo(loc)) continue;

        Object tile = world.getTile(loc);
        if (!(tile instanceof Food f && eatable(f)) && world.containsNonBlocking(loc)) {
            tile = world.getNonBlocking(loc);
        }

        if (tile instanceof Food food && eatable(food)
                && distanceCalc(nowLocation, loc) < minDistance) {
            eatLocation = loc;
            targetFood = food;
            minDistance = distanceCalc(nowLocation, loc);
        }
    }

    if (targetFood == null) {
        return false;
    }

    if (minDistance > 1) {
        return goFromHereToHere(world, nowLocation, eatLocation);
    }

    consume(world, targetFood);
    if (world.isTileEmpty(eatLocation)) {
        world.move(this, eatLocation);
    }
    return true;
    }

    public void sleep(World world){
        Location nowLocation = world.getLocation(this);
        if (home == null){
             home = findHome(world, nowLocation);
            if (home == null && !dig(world, nowLocation)){
                moveAround(world);
                return;
            }
        }
        Location homeLocation = world.getLocation(home);
        if (distanceCalc(nowLocation, homeLocation) <= 1){
            world.remove(this);
            isSleeping = true;
            currentEnergi += 20;
        } else {
            goFromHereToHere(world, nowLocation, homeLocation);
        }
    }

    public boolean getUp(World world){
        if (home == null || !world.isOnTile(home)){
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
            isSleeping = false;
            return true;
        }
        return false;
    }

    public Home findHome(World world, Location location){
        Home h = null;
        int distance = Integer.MAX_VALUE;
        for (Location loc : world.getSurroundingTiles(location, searchRadius)){
            Object tile = world.getNonBlocking(loc);
            if (tile instanceof Home h2 && canUseHome(h2) && distanceCalc(location, loc) < distance){
                h = h2;
                distance = distanceCalc(location, loc);
            }
        }
        return h;
    }

    public boolean dig(World world, Location location){
        if (world.containsNonBlocking(location)){
            return false;
        } 
        Home h = createHome();
        if (h == null){
            return false; 
        }
        world.setTile(location, h);
        this.home = h;
        return true;
    }

    public boolean goFromHereToHere(World world, Location from, Location to){
        List<Location> avalable = new ArrayList<>(world.getEmptySurroundingTiles(from));
        Collections.shuffle(avalable, r);
        Location test = null;
        int distance1 = distanceCalc(from, to);
        for (Location l : avalable){
            if (canGoTo(from) && !canGoTo(l)) continue;
            int distance2 = distanceCalc(l, to);
            if (distance2 < distance1){
                test = l;
                distance1 = distance2;
            }
        }
        if (test != null){
            world.move(this, test);
            useEnergy(1);
            return true;
        }
        return false;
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
        } else if (home != null) {
            deathLocation = findFreeTileNear(world, home, 3);
        } else {
            deathLocation = null;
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

    public boolean checkDeath(World world){
        if (currentHealth <= 0 || currentEnergi <= 0 || age >= maxAge){
            createCarcass(world, isBig);
            return true;
        }
        return false;
    }
}