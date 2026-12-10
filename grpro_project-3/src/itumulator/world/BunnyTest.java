package itumulator.world;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class BunnyTest {
    World w;

    @BeforeEach
    public void Start() {
        w = new World(10);
    }

    private void day() {
        w.setDay();
        w.step();
    }
    private void setDay() {
        w.setDay();
    }

    private void setNight() {
        w.setNight();
    }

    private void current(Animal a) {
        if (w.isOnTile(a)) {
            w.setCurrentLocation(w.getLocation(a));
        } else {
            w.setCurrentLocation(null);
        }
    }

    private void act(Animal a) {
        current(a);
        a.act(w);
    }

    private int count(Class<?> c) {
        int n = 0;
        for (Object o : w.getEntities().keySet()) {
            if (c.isInstance(o)) n++;
        }
        return n;
    }

    private Bunny bunnyAt(int x, int y) {
        Bunny b = new Bunny();
        w.setTile(new Location(x, y), b);
        return b;
    }

    private Grass grassAt(int x, int y) {
        Location l = new Location(x, y);
        Grass g = new Grass(w, l, 0.0001);
        w.setTile(l, g);
        return g;
    }

    // Tests

    @Test
    public void Startup() {
        Bunny b = new Bunny();
        assertEquals(40, b.maxHealth);
        assertEquals(b.maxHealth, b.currentHealth);
        assertEquals(0, b.age);
        assertEquals(0, b.daysWithoutFood);
        assertFalse(b.isSleeping);
        assertFalse(b.isBig);
    }

    @Test
    public void IsChildUntilAdult() {
        Bunny b = new Bunny();
        b.ageCheck();
        assertTrue(b.isChild);
        b.age = b.adultAge;
        b.ageCheck();
        assertFalse(b.isChild);
    }


    @Test
    public void ImageCorrect() {
        Bunny b = new Bunny();
        b.isChild = true;
        assertEquals("rabbit-small", b.getInformation().getImageKey());
        b.isChild = false;
        assertEquals("rabbit-large", b.getInformation().getImageKey());
    }

    @Test
    public void NewBunnyReproduction() {
        Bunny b = new Bunny();
        b.age = 5;
        Animal child = b.createChild();
        assertTrue(child instanceof Bunny);
        assertNotSame(b, child);
        assertEquals(0, child.age);
    }

    @Test
    public void ageAndHungerGoUpOncePerDay() {
        Bunny b = bunnyAt(5, 5);
        setDay();
        b.dayCounter(w);
        assertEquals(1, b.age);
        assertEquals(1, b.daysWithoutFood);
        day();
        b.dayCounter(w);
        assertEquals(1, b.age);
        assertEquals(1, b.daysWithoutFood);
    }

    @Test
    public void DørOgEfterladerCarcass() {
        Bunny b = bunnyAt(5, 5);
        b.daysWithoutFood = b.maxDaysWithoutFood;
        day();
        act(b);
        assertFalse(w.contains(b));
        assertEquals(1, count(Carcass.class));
    }

    @Test
    public void AgeDeath() {
        Bunny b = bunnyAt(5, 5);
        b.age = b.oldAge;
        day();
        act(b);
        assertFalse(w.contains(b));
    }

    @Test
    public void HealthZeroDeath() {
        Bunny b = bunnyAt(5, 5);
        b.currentHealth = 0;
        day();
        act(b);
        assertFalse(w.contains(b));
    }

    @Test
    public void EatsGrassNextToIt() {
        Bunny b = bunnyAt(2, 2);
        Grass g = grassAt(2, 3);
        b.daysWithoutFood = 1;
        day();
        act(b);
        assertFalse(w.contains(g));
        assertEquals(0, b.daysWithoutFood);
        assertEquals(new Location(2, 3), w.getLocation(b));
    }

    @Test
    public void WalksTowardsGrass() {
        Bunny b = bunnyAt(2, 2);
        Location grassLocation = new Location(2, 6);
        Grass g = grassAt(2, 6);
        b.daysWithoutFood = 1;
        day();
        int before = b.distanceCalc(w.getLocation(b), grassLocation);
        act(b);
        assertTrue(b.distanceCalc(w.getLocation(b), grassLocation) < before);
        assertTrue(w.contains(g));
    }


    @Test
    public void NotHungryNotEatsGrass() {
        Bunny b = bunnyAt(2, 2);
        Grass g = grassAt(2, 3);
        day();
        act(b);
        assertTrue(w.contains(g));
        assertEquals(0, b.daysWithoutFood);
    }

     @Test
    public void bunnyOnlyEatsGrass() {
        Bunny b = new Bunny();
        assertTrue(b.eatable(new Grass(w, new Location(0, 0), 1.0)));
        assertFalse(b.eatable(new Bush()));
        assertFalse(b.eatable(new Carcass(false, false)));
    }


     @Test
    public void DigsIfNoBurrow() {
        Location l = new Location(2, 2);
        Bunny b = bunnyAt(2, 2);
        setNight();
        current(b);
        b.sleep(w);
        assertTrue(b.hasHome());
        assertTrue(w.getNonBlocking(l) instanceof Burrow);
        assertFalse(w.isOnTile(b));
        assertTrue(w.contains(b));
        assertTrue(b.isSleeping);
    }

    @Test
    public void UsesExistingBurrow() {
        Burrow existing = new Burrow();
        w.setTile(new Location(2, 4), existing);
        Bunny b = bunnyAt(2, 2);
        setNight();
        current(b);
        b.sleep(w);
        assertSame(existing, b.getHome());
        assertEquals(1, count(Burrow.class));
    }


    @Test
    public void bunnyWakesUpInTheMorning() {
        Bunny b = bunnyAt(2, 2);
        setNight();
        act(b);
        assertFalse(w.isOnTile(b));

        setDay();
        for (int i = 0; i < 200 && !w.isOnTile(b); i++) {
            act(b);                      // getUp lykkes kun i 50 % af forsøgene
        }
        assertTrue(w.isOnTile(b));
        assertFalse(b.isSleeping);
    }


     @Test
    public void ReproducesWithNearbyAdult() {
        Bunny a = bunnyAt(5, 5);
        Bunny b = bunnyAt(5, 6);
        b.age = b.adultAge;
        assertSame(b, a.findOtherSameAnimal(w));
    }

    @Test
    public void DoesntReproduceWithNearbyChild() {
        Bunny a = bunnyAt(5, 5);
        Bunny young = bunnyAt(5, 6);
        assertNull(a.findOtherSameAnimal(w));

        w.delete(young);
        Bear bear = new Bear(new Location(5, 7));
        bear.age = bear.adultAge;
        w.setTile(new Location(5, 6), bear);
        assertNull(a.findOtherSameAnimal(w));
    }

     @Test
    public void DoesntReproduceWithAnotherSpecies() {
        Bunny a = bunnyAt(5, 5);
        a.age = a.adultAge;
        a.chanceOfBaby = 100;
        Bear bear = new Bear(new Location(5, 6));
        bear.age = bear.adultAge;
        w.setTile(new Location(5, 6), bear);
        a.reproduce(w, bear);
        assertEquals(1, count(Bunny.class));
    }


}
