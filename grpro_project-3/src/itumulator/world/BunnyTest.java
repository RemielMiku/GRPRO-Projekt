package itumulator.world;

import org.junit.jupiter.api.BeforeEach;

public class BunnyTest {
    World w;

    @BeforeEach
    public void setUp() {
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

}
