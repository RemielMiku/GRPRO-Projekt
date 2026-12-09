package itumulator.world;
import itumulator.executable.DisplayInformation;
import java.awt.*;

public class Wolf extends Canivore {
   int radiusEnemies = 8, radiusHunt = 7, radiusDen = 3;
   WolfPack pack;

   public Wolf(WolfPack pack){
       this.pack = pack;
        pack.addToPack(this);

        maxHealth = 80;
        currentHealth = maxHealth;

        adultAge = 5;
        oldAge = 25;
        age = 0;

        kidsAmount = 1;
        reproduceTimer = 0;
        cooldown = 2;
        chanceOfBaby = 40;
        searchRadius = 5;

        daysWithoutFood = 0;
        maxDaysWithoutFood = 5;

        isBig = true;
        isSleeping = false;
   }
   // Animal methods
   @Override 
   public Canivore createChild(){
       return new Wolf(pack);
   }

   @Override
    public boolean eatable(Food food) {
        return food instanceof Carcass;
    }

   @Override 
   public DisplayInformation getInformation(){
       if (isChild){
           return new DisplayInformation(Color.white, "wolf-small");
       } else {
           return new DisplayInformation(Color.gray, "wolf");
       }
    }

    @Override
    public void createCarcass(World world, boolean isBig) {
        pack.removeFromPack(this);         
        super.createCarcass(world, isBig);  
    }

    @Override
    public void dayTimeActivity(World world) {
        if (isSleeping) {
            getUp(world);
            return;
        }
        WolfActivities(world);
    }

    @Override
      public void sleep(World world) {
    Location here = world.getLocation(this);

        if (pack.thisDen == null) {
            if (world.containsNonBlocking(here)) {
                moveAround(world);
                return;
            }
            WolfDen den = new WolfDen();
            world.setTile(here, den);
            pack.setPackDen(den);
        }

        home = pack.thisDen;

        if (home == null || !world.isOnTile(home)) {
            home = null;
            pack.thisDen = null; 
            return;
        }

        Location denLocation = world.getLocation(home);

        if (distanceCalc(here, denLocation) <= 1) {
            world.remove(this);
            isSleeping = true;
        } else {
            goFromHereToHere(world, here, denLocation);
        }
    }
 
    private void WolfActivities(World world) {
        Location here = world.getLocation(this);

        Wolf enemy = findEnemy(world, here);
        if (enemy != null) {
            Location enemyLocation = world.getLocation(enemy);
            if (distanceCalc(here, enemyLocation) <= 1) {
                attack(enemy);
            } else {
                goFromHereToHere(world, here, enemyLocation);
            }
            return;
        }

        if (daysWithoutFood < 2) {
            tryReproduce(world, here);
        }

        if (daysWithoutFood >= 1){
            if (eat(world) || hunt(world, here)) {
                return;
            }
        }
        followPack(world, here);
    }

    private Wolf findEnemy(World world, Location here) {
        Wolf best = null;
        int min = Integer.MAX_VALUE;
        for (Location l : world.getSurroundingTiles(here, radiusEnemies)) {
            if (world.getTile(l) instanceof Wolf w && w.pack != pack) {
                int d = distanceCalc(here, l);
                if (d < min) {
                    best = w;
                    min = d;
                }
            }
        }
        return best;
    }

    private void attack(Wolf enemy) {
        enemy.currentHealth -= 1 + r.nextInt(3);
    }

    private boolean hunt(World world, Location here) {
        Bunny prey = null;
        int min = Integer.MAX_VALUE;
        for (Location l : world.getSurroundingTiles(here, radiusHunt)) {
        if (world.getTile(l) instanceof Bunny b) {
            int d = distanceCalc(here, l);
            if (d < min) {
                prey = b;
                min = d;
            }
        }
    }
    if (prey == null) {
        return false;
    }

    if (min <= 1) {
        prey.createCarcass(world, prey.isBig); 
    } else {
        goFromHereToHere(world, here, world.getLocation(prey));
    }
    return true;
    }

    private void followPack(World world, Location here) {
        Home den = pack.thisDen;

        if (den != null && world.isOnTile(den) && world.getCurrentTime() % 20 >= 15) {
            goFromHereToHere(world, here, world.getLocation(den));
            return;
        }

        Wolf mate = pack.nearestMember(world, this);
        if (mate != null && world.isOnTile(mate)
                && distanceCalc(here, world.getLocation(mate)) > 2) {
            goFromHereToHere(world, here, world.getLocation(mate));
        } else {
            moveAround(world);
        }
    }
    
    private void tryReproduce(World world, Location here) {
        Home den = pack.thisDen;
        if (den == null || !world.isOnTile(den) || !canReproduce() || r.nextInt(100) >= chanceOfBaby) {
            return;
        }
        if (distanceCalc(here, world.getLocation(pack.thisDen)) > radiusDen) {
            return;
        }

        Animal partner = findOtherSameAnimal(world);
        if (!(partner instanceof Wolf w) || w.pack != pack) {
            return; 
        }

        if (newChild(world)) {
            this.reproduceTimer = cooldown;
            partner.reproduceTimer = cooldown;
        }
    }
    
}
