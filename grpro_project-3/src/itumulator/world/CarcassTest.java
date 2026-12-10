package itumulator.world;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


public class CarcassTest {
    World w;
    Location l = new Location(2, 2);

    @BeforeEach
    public void Start() {
        w = new World(5);
    }

    private Carcass carcass(boolean big, boolean infected) {
        Carcass c = new Carcass(big, infected);
        w.setTile(l, c);
        return c;
    }
    // Tests

    @Test
    public void BigHasMoreThanSmall() {
        assertEquals(100, new Carcass(true, false).maxHealth);
        assertEquals(60, new Carcass(false, false).maxHealth);
    }

    @Test
    public void canBeInfected() {
        Carcass c = new Carcass(false, false);
        assertFalse(c.isInfected());
        c.infect();
        assertTrue(c.isInfected());
    }

    @Test
    public void isFood() {
        assertTrue(new Carcass(false, false) instanceof Food);
    }

    @Test
    public void biteReducesHealth() {
        Carcass c = new Carcass(false, false);
        c.bite(10);
        assertEquals(50, c.currentHealth);
        c.bite(25);
        assertEquals(25, c.currentHealth);
    }


    @Test
    public void disintegrates() {
        Carcass c = carcass(false, false);
        c.act(w);
        assertEquals(59, c.currentHealth);
    }

    @Test
    public void RotsFaster() {
        Carcass c = carcass(false, true);
        c.act(w);
        assertEquals(58, c.currentHealth);
    }

    @Test
    public void InfectedBecomesFungus() {
        Grass grass = new Grass(w, l, 0.0001);
        w.setTile(l, grass);
        Carcass c = carcass(false, true);
        c.currentHealth = 1;
        c.act(w);
        assertFalse(w.contains(c));
        assertFalse(w.contains(grass));
        assertTrue(w.getNonBlocking(l) instanceof Fungus);
    }

     @Test
    public void sameSize() {
        Grass grass = new Grass(w, l, 0.0001);
        w.setTile(l, grass);
        Carcass big = carcass(true, true);
        big.currentHealth = 1;
        big.act(w);
        assertTrue(((Fungus) w.getNonBlocking(l)).isBig);
    }

    @Test
    public void ImageCorrectness() {
        assertEquals("carcass", new Carcass(true, false).getInformation().getImageKey());
        assertEquals("carcass-fungus", new Carcass(true, true).getInformation().getImageKey());
        assertEquals("carcass-small", new Carcass(false, false).getInformation().getImageKey());
        assertEquals("carcass-small-fungus", new Carcass(false, true).getInformation().getImageKey());
    }

}
