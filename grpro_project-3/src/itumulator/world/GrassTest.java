package itumulator.world;

import org.junit.jupiter.api.BeforeEach;

public class GrassTest {
    World w;

    @BeforeEach
    public void setUp() {
        w = new World(10);
    }

    private void day() {
        w.setDay();
        w.step();
    }

    private int count(Class<?> c) {
        int n = 0;
        for (Object o : w.getEntities().keySet()) {
            if (c.isInstance(o)) n++;
        }
        return n;
    }
}
