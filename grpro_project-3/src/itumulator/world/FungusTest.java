package itumulator.world;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class FungusTest {
    World w;
    
    @BeforeEach
    public void setUp() {
        w = new World(10);
    }

    private Fungus fungusAt(boolean big, int x, int y) {
        Fungus f = new Fungus(big);
        w.setTile(new Location(x, y), f);
        return f;
    }

    private Carcass carcassAt(int x, int y) {
        Carcass c = new Carcass(false, false);
        w.setTile(new Location(x, y), c);
        return c;
    }

    private void act(Fungus f, int times) {
        for (int i = 0; i < times; i++) f.act(w);
    }

    // Tests

    @Test
    public void FungusSpread() {
        assertEquals(20, new Fungus(false).spreadStep);
        assertEquals(104, new Fungus(true).spreadStep);
    }
    @Test
    public void InfectNearby() {
        Fungus f = fungusAt(false, 2, 2);
        Carcass c = carcassAt(2, 4);
        act(f, 19);
        assertFalse(c.isInfected());
        act(f, 1);
        assertTrue(c.isInfected());
    }

    @Test
    public void InfectsWithinRadius() {
        Fungus f = fungusAt(false, 2, 2);
        Carcass a = carcassAt(2, 5);         // afstand 3
        Carcass b = carcassAt(4, 2);         // afstand 2
        act(f, 20);
        assertTrue(a.isInfected());
        assertTrue(b.isInfected());
    }

    @Test
    public void DoesntinfectOutsideRadius() {
        Fungus f = fungusAt(false, 2, 2);
        Carcass far = carcassAt(2, 6);       // afstand 4
        act(f, 20);
        assertFalse(far.isInfected());
    }

    @Test
    public void NearbyCarcass() {
        Fungus f = fungusAt(false, 2, 2);
        carcassAt(2, 3);
        act(f, 20);
        assertTrue(w.contains(f));
    }

    @Test
    public void NearbyCarcassNone() {
        Fungus f = fungusAt(false, 2, 2);
        act(f, 20);
        assertFalse(w.contains(f));
    }

    @Test
    public void InfectsAgain() {
        Fungus f = fungusAt(false, 2, 2);
        carcassAt(2, 3);
        act(f, 20);
        Carcass later = carcassAt(3, 2);
        act(f, 19);
        assertFalse(later.isInfected());
        act(f, 1);
        assertTrue(later.isInfected());
    }

    @Test
    public void MoreTimeBeforeInfect() {
        Fungus f = fungusAt(true, 2, 2);
        Carcass c = carcassAt(2, 4);
        act(f, 103);
        assertFalse(c.isInfected());
        act(f, 1);
        assertTrue(c.isInfected());
    }

    @Test
    public void ImageCorrectness() {
        assertEquals("fungi", new Fungus(true).getInformation().getImageKey());
        assertEquals("fungi-small", new Fungus(false).getInformation().getImageKey());
    }



}
