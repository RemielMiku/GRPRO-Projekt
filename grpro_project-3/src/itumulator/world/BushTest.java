package itumulator.world;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class BushTest {
    World w;
    Bush bush;
    Location l = new Location(2, 2);


    @BeforeEach
    public void Start() {
        w = new World(5);
        bush = new Bush();
        w.setTile(l, bush);
    }

    // Tests

    @Test
    public void startsWithBerries() {
        assertTrue(bush.Berries());
    }


    @Test
    public void pickingAnEmptyBushGivesNothing() {
        bush.pick();
        assertEquals(0, bush.pick());
    }


    @Test
    public void RegrowsBerries() {
        bush.pick();
        w.setDay();                              // tidspunkt 0 = ny dag
        for (int i = 0; i < bush.regrowtime - 1; i++) {
            bush.act(w);
            assertFalse(bush.Berries());
        }
        bush.act(w);
        assertTrue(bush.Berries());
    }

     @Test
    public void Repicked() {
        bush.pick();
        w.setDay();
        for (int i = 0; i < bush.regrowtime; i++) bush.act(w);
        assertEquals(1, bush.pick());
    }

    @Test
    public void ImageCorrect() {
        assertEquals("bush-berries", bush.getInformation().getImageKey());
        bush.pick();
        assertEquals("bush", bush.getInformation().getImageKey());
    }


    

}
