package itumulator.world;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

public class WolfTest {
    World w;

    // Sætter verden op
    @BeforeEach
    public void start() {
        w = new World(10);
    }
    // Sætter det til dag og tager et skridt
    void day() {
        w.setDay();
        w.step();
    }
    private void act(Animal animal) {
        if (w.isOnTile(animal)) {
            w.setCurrentLocation(w.getLocation(animal));
        } else {
            w.setCurrentLocation(null);
        }
        animal.act(w);
    }

     private int Counter(Class<?> c) {
        int n = 0;
        for (Object o : w.getEntities().keySet()) {
            if (c.isInstance(o)) {
                n++;
            }
        }
        return n;
    }
    // Placerings test
    @Test
    public void PlacedAndBelongsToPack() {
        WolfPack pack = new WolfPack();
        Wolf wolf = new Wolf(pack);
        w.setTile(new Location(5, 5), wolf);
        assertTrue(w.isOnTile(wolf));
        assertEquals(1, pack.getPackSize());
    }
    // Dør!!
    @Test
    public void DiesHunger() {
        WolfPack p = new WolfPack();
        Wolf wolf = new Wolf(p);
        w.setTile(new Location(2, 2), wolf);
        wolf.daysWithoutFood = wolf.maxDaysWithoutFood;
        day();
        act(wolf);
        assertFalse(w.contains(wolf));
        assertEquals(0, p.getPackSize());
    }
    @Test
    public void DiesAge() {
        Wolf wolf = new Wolf(new WolfPack());
        w.setTile(new Location(2, 2), wolf);
        wolf.age = wolf.maxAge;
        day();
        act(wolf);
        assertFalse(w.contains(wolf));
    }

    // Spiser
    @Test
    public void EatsRabbit() {
        Wolf wolf = new Wolf(new WolfPack());
        Bunny b = new Bunny();
        w.setTile(new Location(1, 1), wolf);
        w.setTile(new Location(1, 2), b);
        wolf.daysWithoutFood = 4;
        day();
        act(wolf);
        assertFalse(w.contains(b), "kaninen skal være dræbt");
        assertEquals(1, wolf.daysWithoutFood);
    }

    @Test
    public void IgnoresOutsideradius() {
        World big = new World(20);
        Wolf wolf = new Wolf(new WolfPack());
        Bunny b = new Bunny();
        big.setTile(new Location(0, 0), wolf);
        big.setTile(new Location(15, 15), b);
        wolf.daysWithoutFood = 3;
        big.setDay();
        big.step();
        big.setCurrentLocation(big.getLocation(wolf));
        wolf.act(big);
        assertTrue(big.contains(b));
    }

    // Moves with each other
    @Test
    public void packMoveTogether() {
        WolfPack p = new WolfPack();
        Wolf a = new Wolf(p), b = new Wolf(p);
        w.setTile(new Location(0, 0), a);
        w.setTile(new Location(4, 4), b);
        day();
        int before = a.distanceCalc(w.getLocation(a), w.getLocation(b));
        act(a);
        assertTrue(a.distanceCalc(w.getLocation(a), w.getLocation(b)) < before);
    }
    // Increase age and hunger through days
    @Test
    public void ageAndHungerIncrease() {
        Wolf a = new Wolf(new WolfPack());
        w.setTile(new Location(2, 2), a);
        w.setDay();               // tidspunkt 0 = ny dag
        act(a);
        assertEquals(1, a.age);
        assertEquals(1, a.daysWithoutFood);
    }


    @Test
    public void healthNeverOverMax() {
        Wolf a = new Wolf(new WolfPack());
        w.setTile(new Location(2, 2), a);
        w.setDay();
        act(a);
        assertEquals(a.maxHealth, a.currentHealth);
    }
    // Adult and child wolves tests
    @Test
    public void GrowsUpToAdult() {
        Wolf a = new Wolf(new WolfPack());
        w.setTile(new Location(2, 2), a);
        a.isChild = true;
        a.age = a.adultAge - 1;
        w.setDay();
        act(a);
        assertFalse(a.isChild);
    }
    @Test
    public void ImageForChildAndAdult() {
        Wolf a = new Wolf(new WolfPack());
        a.isChild = true;
        assertEquals("wolf-small", a.getInformation().getImageKey());
        a.isChild = false;
        assertEquals("wolf", a.getInformation().getImageKey());
    }






}
