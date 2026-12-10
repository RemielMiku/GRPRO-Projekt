package itumulator.world;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class GrassTest {
    World w;

    @BeforeEach
    public void Start() {
        w = new World(5);
    }

    private Grass plant(int x, int y, double rate) {
        Location l = new Location(x, y);
        Grass g = new Grass(w, l, rate);
        w.setTile(l, g);
        return g;
    }

    private List<Grass> countGrass() {
        List<Grass> list = new ArrayList<>();
        for (Object o : w.getEntities().keySet()) {
            if (o instanceof Grass) list.add((Grass) o);
        }
        return list;
    }

    /** Dagtid, men ikke tidspunkt 0 (så alderen ikke tæller op). */
    private void day() {
        w.setDay();
        w.step();
    }


    // Tests

    @Test
    public void TimingSpread() {
        Grass g = plant(2, 2, 1.0);          // spreder efter 5 / 1.0 = 5 skridt
        day();
        for (int i = 0; i < 4; i++) g.act(w);
        assertEquals(1, countGrass().size());
    }

    @Test
    public void SpreadNearbyTiles() {
        Grass g = plant(2, 2, 1.0);
        day();
        for (int i = 0; i < 5; i++) g.act(w);
        for (Grass other : countGrass()) {
            if (other != g) {
                Location l = w.getLocation(other);
                assertTrue(Math.abs(l.getX() - 2) <= 1 && Math.abs(l.getY() - 2) <= 1);
            }
        
        }
    }

    @Test
    public void neverSpreadsWithRateZero() {
        Grass g = plant(2, 2, 0.0);
        day();
        for (int i = 0; i < 500; i++) g.act(w);
        assertEquals(1, countGrass().size());
    }


    @Test
    public void animalsCanStandOnGrassWithoutChangingIt() {
        Grass g = plant(2, 2, 1.0);
        Bunny b = new Bunny();
        w.setTile(new Location(2, 2), b);
        assertSame(g, w.getNonBlocking(new Location(2, 2)));
        assertTrue(w.contains(g));
    }

    @Test
    public void FoodAndImage() {
        Grass g = plant(2, 2, 1.0);
        assertTrue(g instanceof Food);
        assertEquals("grass", g.getInformation().getImageKey());
    }




}
