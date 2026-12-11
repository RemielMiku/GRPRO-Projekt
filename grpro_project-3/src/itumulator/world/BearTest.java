package itumulator.world;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


public class BearTest {
    World w;
    Location center = new Location(5, 5);

    @BeforeEach
    public void Start() {
        w = new World(10);
    }

    private void day() {
        w.setDay();
        w.step();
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

    private Bear bearAt(Location l) {
        Bear b = new Bear(center);
        w.setTile(l, b);
        return b;
    }

    private Bunny bunnyAt(int x, int y) {
        Bunny b = new Bunny();
        w.setTile(new Location(x, y), b);
        return b;
    }

    private boolean insideTerritory(Location l) {
        int dx = l.getX() - center.getX();
        int dy = l.getY() - center.getY();
        return dx * dx + dy * dy <= 3 * 3;
    }
    // Tests

    @Test
    public void startsAsAChildWithFullHealth() {
        Bear b = new Bear(center);
        assertTrue(b.isChild);
        assertTrue(b.isBig);
        assertEquals(100, b.maxHealth);
        assertEquals(b.maxHealth, b.currentHealth);
        assertEquals(b.maxEnergi, b.currentEnergi);
        assertEquals(center, b.getTerritory());
    }

    @Test
    public void createChildIsABearWithTheSameTerritory() {
        Bear b = new Bear(center);
        Animal child = b.createChild();
        assertTrue(child instanceof Bear);
        assertEquals(center, ((Bear) child).getTerritory());
    }

    @Test
    public void showsTheRightImageForSizeAndSleep() {
        Bear b = new Bear(center);
        b.isChild = false;
        b.isSleeping = false;
        assertEquals("bear", b.getInformation().getImageKey());
        b.isSleeping = true;
        assertEquals("bear-sleeping", b.getInformation().getImageKey());
        b.isChild = true;
        assertEquals("bear-small-sleeping", b.getInformation().getImageKey());
        b.isSleeping = false;
        assertEquals("bear-small", b.getInformation().getImageKey());
    }

    @Test
    public void growsUpAtAdultAgeAndCountsDays() {
        Bear b = bearAt(center);
        b.age = b.adultAge;
        day();
        act(b);
        assertFalse(b.isChild);
        Bear other = bearAt(new Location(7, 7));
        w.setDay();                      // tidspunkt 0 = ny dag
        act(other);
        assertEquals(1, other.age);
    }

    @Test
    public void wellFedBearStaysInsideItsTerritory() {
        Bear b = bearAt(center);
        for (int i = 0; i < 300; i++) {
            b.gainEnergy(100);
            current(b);
            b.moveAround(w);
            assertTrue(insideTerritory(w.getLocation(b)), "skridt " + i + ", energi " + b.getEnergy() + ", sted " + w.getLocation(b));
        }
    }

    @Test
    public void LeaveTerritory() {
        Bear b = bearAt(center);
        b.useEnergy(80);
        bunnyAt(1, 9);

        boolean leftTerritory = false;
        for (int i = 0; i < 300 && !leftTerritory; i++) {
            current(b);
            b.moveAround(w);
            leftTerritory = !insideTerritory(w.getLocation(b));
        }
        assertTrue(leftTerritory);
    }

    @Test
    public void bunnyOutsideTerritory() {
        Bear b = bearAt(center);
        b.currentEnergi = b.maxEnergi;
        Bunny bunny = bunnyAt(1, 9);
        act(b);
        day();
        assertEquals(40, bunny.currentHealth);
    }

    @Test
    public void OtherBearsAndCarcasses() {
        Bear b = bearAt(center);
        Bear other = new Bear(center);
        w.setTile(new Location(7, 8), other);
        Carcass carcass = new Carcass(false, false);
        w.setTile(new Location(8, 7), carcass);
        day();
        act(b);
        assertEquals(100, other.currentHealth);
        assertEquals(60, carcass.currentHealth);
    }
    @Test
    public void Anythingelse() {
        Bear b = new Bear(center);
        assertTrue(b.isPrey(new Bunny()));
        assertFalse(b.isPrey(new Carcass(false, false)));
        assertFalse(b.isPrey(new Bear(center)));
    }

    @Test
    public void KillsAndLeavesCarcass() {
        Bear b = bearAt(center);
        b.currentEnergi = 10;
        Bunny bunny = bunnyAt(5, 6);
        day();
        act(b);
        assertFalse(w.contains(bunny));
        assertEquals(1, count(Carcass.class));
    }

    @Test
    public void NotHungryEnough() {
        Bear b = bearAt(center);
        b.currentEnergi = b.maxEnergi;
        Bunny bunny = bunnyAt(5, 6);
        day();
        act(b);
        assertTrue(w.contains(bunny));
    }

    @Test
    public void Bites() {
        Bear b = bearAt(center);
        b.currentEnergi = 10;
        Carcass carcass = new Carcass(false, false);
        w.setTile(new Location(5, 6), carcass);
        day();
        act(b);
        assertEquals(60 - b.biteSize, carcass.currentHealth);
        assertEquals(10 + carcass.nutrition(), b.getEnergy());
    }

    @Test
    public void bearNaps() {
        Bear b = bearAt(center);
        b.currentEnergi = 20;
        Carcass carcass = new Carcass(false, false);
        carcass.currentHealth = 10;
        w.setTile(new Location(5, 6), carcass);
        day();
        act(b);
        assertEquals(b.napLength, b.napTimer);

        act(b);
        assertTrue(b.isSleeping);
    }
    @Test
    public void Eatsberries() {
        Bear b = new Bear(center);
        Bush bush = new Bush();
        assertTrue(b.eatable(bush));
        bush.pick();
        assertFalse(b.eatable(bush));
        assertFalse(b.eatable(new Grass(w, new Location(0, 0), 1.0)));
    }

    @Test
    public void EatsBerriesAndNaps() {
        Bear b = bearAt(center);
        b.currentEnergi = 10;
        Bush bush = new Bush();
        w.setTile(new Location(5, 6), bush);
        day();
        act(b);
        assertFalse(bush.Berries());
        assertEquals(10 + bush.nutrition(), b.getEnergy());
        assertEquals(b.napLength, b.napTimer);
    }

    @Test
    public void bearIgnoresABushWithoutBerries() {
        Bear b = bearAt(center);
        b.currentEnergi = 10;
        Bush bush = new Bush();
        bush.pick();
        w.setTile(new Location(5, 6), bush);
        day();
        act(b);
        assertEquals(9, b.currentEnergi);
        assertFalse(bush.Berries());
    }

    @Test
    public void NapTimer() {
        Location start = new Location(7, 8);
        Bear b = bearAt(start);
        b.napTimer = 5;
        day();
        act(b);
        assertTrue(b.isSleeping);
        assertEquals(4, b.napTimer);
        assertEquals(start, w.getLocation(b));
    }

    @Test
    public void WakesUpAgain() {
        Bear b = bearAt(center);
        b.napTimer = 1;
        day();
        act(b);
        assertTrue(b.isSleeping);
        act(b);
        assertFalse(b.isSleeping);
    }

    @Test
    public void LeavesCarcass() {
        Bear b = bearAt(center);
        b.age = b.adultAge;
        b.ageCheck();
        b.useEnergy(100);
        b.takeDamage(99);
        day();
        act(b);
        assertFalse(w.contains(b));
        for (Object o : w.getEntities().keySet()) {
            if (o instanceof Carcass) assertTrue(((Carcass) o).isBig);
        }
        assertEquals(1, count(Carcass.class));
    }

    @Test
    public void LeavesCarcassChild() {
        Bear b = bearAt(center);
        b.useEnergy(100);
        b.takeDamage(99);
        day();
        act(b);
        assertEquals(1, count(Carcass.class));
        for (Object o : w.getEntities().keySet()) {
            if (o instanceof Carcass) {
                assertFalse(((Carcass) o).isBig);
            }
        }
    }

    @Test
    public void DiesOfAge() {
        Bear b = bearAt(center);
        b.age = b.maxAge;
        day();
        act(b);
        assertFalse(w.contains(b));
    }


}
