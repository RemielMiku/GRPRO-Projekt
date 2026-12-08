package itumulator.world;
import itumulator.executable.DisplayInformation;
import java.awt.*;

public class Wolf extends Animal {
   int radiusEnemies = 8, radiusHunt = 7, radiusDen = 3, maxDaysWithoutFood = 10;
   WolfPack pack;

   public Wolf(WolfPack pack){
       this.pack = pack;
       pack.addToPack(this);

       maxHealth = 80;
       currentHealth = maxHealth;
       maxAge = 40;
       adultAge = 5;
       oldAge = 25;
       isChild = false;
       kidsAmount = 1;
       chanceOfBaby = 40;
   }
   // Animal methods
   @Override 
   public Animal createChild(){
       return new Wolf(pack);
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
   public void act(World world){
       if (world.getCurrentTime() % World.getTotalDayDuration() == 0) {
            age++;
            daysWithoutFood++;
            if (reproduceTimer > 0) {
                reproduceTimer--;
            }
            currentHealth = Math.min(maxHealth, currentHealth + 1);
            if (age >= adultAge) {
                isChild = false;
            }
        }

        if (daysWithoutFood >= maxDaysWithoutFood || age >= maxAge) {
            die(world, true);
            return;
        }

        if (!world.isOnTile(this)) {
            if (world.isDay()) {
                getUp(world);
            }
            return;
        }

        if (world.isNight()) {
            sleep(world);
            return;
        }

        daytimeActivities(world);
   }
   // Our methods

   private void daytimeActivities(World world) {
        Location here = world.getLocation(this);

        Wolf enemy = findEnemy(world, here);
        if (enemy != null) {
            Location enemyLocation = world.getLocation(enemy);
            if (distanceCalc(here, enemyLocation) <= 1) {
                attack(world, enemy);
            } else {
                goFromHereToHere(world, here, enemyLocation);
            }
            return;
        }

        if (daysWithoutFood < 2) {
            tryReproduce(world, here);
        }

        if (daysWithoutFood >= 1 && hunt(world, here)) {
            return;
        }
        followPack(world, here);
    }

    private Wolf findEnemy(World world, Location here) {
        Wolf best = null;
        int min = Integer.MAX_VALUE;
        for (Location l : world.getSurroundingTiles(here, radiusEnemies)) {
            Object o = world.getTile(l);
            if (o instanceof Wolf && ((Wolf) o).pack != pack) {
                int d = distanceCalc(here, l);
                if (d < min) {
                    best = (Wolf) o;
                    min = d;
                }
            }
        }
        return best;
    }

    private void attack(World world, Wolf enemy) {
        enemy.currentHealth -= 1 + r.nextInt(3);
        if (enemy.currentHealth <= 0) {
            enemy.die(world, true);
        }
    }

    private boolean hunt(World world, Location here) {
        Bunny prey = null;
        int min = Integer.MAX_VALUE;
        for (Location l : world.getSurroundingTiles(here, radiusHunt)) {
            Object o = world.getTile(l);
            if (o instanceof Bunny) {
                int d = distanceCalc(here, l);
                if (d < min) {
                    prey = (Bunny) o;
                    min = d;
                }
            }
        }
        if (prey == null) {
            return false;
        }

        if (min <= 1) {
            prey.die(world, false);
            daysWithoutFood = Math.max(0, daysWithoutFood - 3);
        } else {
            goFromHereToHere(world, here, world.getLocation(prey));
        }
        return true;
    }


    private void followPack(World world, Location here) {
        Wolf mate = pack.nearestMember(world, this);
        if (mate != null && distanceCalc(here, world.getLocation(mate)) > 2) {
            goFromHereToHere(world, here, world.getLocation(mate));
        } else {
            Move(world);
        }
    }



    private void tryReproduce(World world, Location here) {
        if (pack.thisDen == null || !canReproduce() || r.nextInt(100) >= chanceOfBaby) {
            return;
        }
        if (distanceCalc(here, world.getLocation(pack.thisDen)) > radiusDen) {
            return;
        }

        Animal partner = findOtherSameAnimal(world);
        if (partner == null || ((Wolf) partner).pack != pack) {
            return; 
         }

        if (newChild(world)) {
            this.reproduceTimer = cooldown;
            partner.reproduceTimer = cooldown;
        }
      }


      @Override
      public void sleep(World world) {

        if (!world.isOnTile(this)) {
            return;
        }
        Location here = world.getLocation(this);

        if (pack.thisDen == null|| !world.isOnTile(pack.thisDen)) {
            if (world.containsNonBlocking(here)) {
                Move(world);
                return;
            }
            WolfDen den = new WolfDen();
            world.setTile(here, den);
            pack.setPackDen(den);
        }
        
        home = pack.thisDen;

        if (!world.isOnTile(home)) {
            return;
        } 

        Location denLocation = world.getLocation(home);
        
        if (distanceCalc(here, denLocation) <= 1) {
            world.remove(this);
        } else {
            goFromHereToHere(world, here, denLocation);
        }
    }
    
    @Override
      public void die(World world, boolean isBig) {
         pack.removeFromPack(this);
         super.die(world, isBig);
    }
}
