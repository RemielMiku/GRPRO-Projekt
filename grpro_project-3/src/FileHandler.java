import itumulator.world.*;
import itumulator.world.Bear;
import itumulator.world.Bunny;
import itumulator.world.Carcass;
import itumulator.world.Wolf;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
public class FileHandler {
    private Random r = new Random();
    private int size;
    private List<Enteries> entries = new ArrayList<>();

    
    // Læser filen
    public FileHandler(Path file) throws IOException {
        List<String> lines = new ArrayList<>();
        for (String line : Files.readAllLines(file)) {
            if (!line.trim().isEmpty()){
                lines.add(line.trim());
            }
        }
        size = Integer.parseInt(lines.get(0));
        
        for (int i = 1; i < lines.size(); i++) {
            entries.add(parseLine(lines.get(i)));
        }
    }

    // Giver en ordentlig linje struktur
    private Enteries parseLine(String line) {
        String[] parts = line.split("\\s+");
        String type = parts[0];
        int index = 1;

        boolean infected = false;
        if (!Character.isDigit(parts[index].charAt(0))){
            infected = parts[index].equalsIgnoreCase("fungi");
            index++;
        }

        int amount = parseAmount(parts[index]);
        index++;

        Location coordinate = null;
        if (parts.length > index) {
            String rest = "";
            for (int i = index; i < parts.length; i++) {
                rest = rest + parts[i];
            }
            coordinate = parseCoordinate(rest);
        }
        return new Enteries(type, amount, coordinate, infected);
    }

    // Giver tallet, hvis et interval bliver det et random tal imellem
    private int parseAmount(String Tal) {
        if (!Tal.contains("-")) {
            return Integer.parseInt(Tal);
        }
        String[] range = Tal.split("-");
        int min = Integer.parseInt(range[0]);
        int max = Integer.parseInt(range[1]);
        return min + r.nextInt(max - min + 1);
    }

    // Opgiver de rigtige koordinater i kontrast til hvilket det bliver spawnet på. 
    private Location parseCoordinate(String text) {
        String[] xy = text.replace("(", "").replace(")", "").split(",");
        int x = Integer.parseInt(xy[0].trim());
        int y = Integer.parseInt(xy[1].trim());
        return new Location(x, y);
    }
    
    // Alle de der metoder som hjælper senere
    public int getSize() {
        return size;
    }

    public List<Enteries> getEntries() {
        return new ArrayList<>(entries);
    }

    // Hvor mange af hvad
    public int amountOf(String type) {
        int total = 0;
        for (Enteries e : entries) {
            if (e.type.equals(type)) {
                total = total + e.amount;
            }
        }
        return total;
    }

    // Giver om der er noget af det.
    public boolean contains(String type) {
        return amountOf(type) > 0;
    }

    // Placering i verden.
    private Location randomFreeLocation(World world, boolean nonBlocking, String type) {
        List<Location> free = new ArrayList<>();
        for (int x = 0; x < world.getSize(); x++) {
            for (int y = 0; y < world.getSize(); y++) {
                Location loc = new Location(x, y);
                boolean isFree;
                if (nonBlocking) {
                    isFree = !world.containsNonBlocking(loc);
                } else {
                    isFree = world.isTileEmpty(loc);
                }
                if (isFree) {
                    free.add(loc);
                }
            }
        }
        return free.get(r.nextInt(free.size()));
    }

    public void populate(World world) {
        for (Enteries e : entries) {
            if (e.type.equals("wolf")) {
               placePack(world, e.amount);
                } else if (e.type.equals("bear")){
                    for (int i = 0; i < e.amount; i++) {
                    placeBear(world, e.coordinate);
                }
               } else {
                    for (int i = 0; i < e.amount; i++) {
                    placeSingle(world, e.type, e.infected);
                }
            }
        }
    }
    
    // Placere hvis det ikke er i folk / Grupper --> :))
    private void placeSingle(World world, String type, boolean infected) {
        // kaniner blokerer som den eneste og ikke placeres i pakker , alt andet her er nonblocking
        boolean blocking = type.equals("rabbit") || type.equals("carcass") || type.equals("wolf") || type.equals("bear");
        Location loc = randomFreeLocation(world, !blocking, type);

        if (type.equals("grass")) {
            world.setTile(loc, new Grass(world, loc, r.nextDouble(0.1, 1.0)));
        } else if (type.equals("rabbit")) {
            world.setTile(loc, new Bunny());
        } else if (type.equals("burrow")) {
            world.setTile(loc, new Burrow());
        } else if (type.equals("berry")) {
            world.setTile(loc, new Bush());
        } else if (type.equals("carcass")) {
            world.setTile(loc, new Carcass(r.nextBoolean(), infected));
        } else if (type.equals("fungi")) {
           world.setTile(loc, new Fungus(r.nextBoolean()));
        }
    }

    // Placere i flok
    
    private void placePack(World world, int amount) {
        if (amount <= 0) {
            return;
        }
        WolfPack pack = new WolfPack();
        Location last = randomFreeLocation(world, false, "wolf");
        world.setTile(last, new Wolf(pack));
        for (int i = 1; i < amount; i++) {
            last = CloseFreeLocation(world, last, 2, "wolf");
            world.setTile(last, new Wolf(pack));
        }
    }

    // Placere bjørne med deres fucked teritorium
    private void placeBear(World world, Location coordinate) {
        Location center = coordinate;
        if (center == null) {
            center = randomFreeLocation(world, false, "bear");
        }

        if (!world.isTileEmpty(center)) {
            center = CloseFreeLocation(world, center, 5, "bear");
        }
        world.setTile(center, new Bear(center));
    }

    // Finds a nearby free location within a given radius, or returns a random free location if none are found.
    private Location CloseFreeLocation(World world, Location around, int radius, String type) {
        List<Location> Closeby = new ArrayList<>();
        for (Location l : world.getSurroundingTiles(around, radius)) {
            if (world.isTileEmpty(l)) {
                Closeby.add(l);
            }
        }
        if (Closeby.isEmpty()) {
            return randomFreeLocation(world, false, type);
        }
        return Closeby.get(r.nextInt(Closeby.size()));
    }
}


