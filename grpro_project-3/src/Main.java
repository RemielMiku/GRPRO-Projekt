import itumulator.executable.DisplayInformation;
import itumulator.executable.Program;
import itumulator.world.*;
import java.awt.Color;
import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws IOException {
        // simpleste løsning jeg kunne finde på til at rydde op i terminalen
        System.out.print("\033[H\033[2J"); // Dette er en "ANSI control sequence" der sletter det der står i konsolen. Håber ikke vi skal forklare hvad den gør helt præcist me n basically den sætter cursoren i starten af terminalen og slætter alt fra start til slut. Så lidt ligesom hvis man trykker med musen i slutningen af et tekst dokument og holder slet knappen inde så den sletter fra slut til start men bare hvor den sletter omvendt fra start til slut
        Path tests = Paths.get("tests");
        // get all folders under the tests folder
        ArrayList<Path> weeks = new ArrayList<>();
        for (Path f : Files.newDirectoryStream(tests)){
            if (Files.isDirectory(f)){
                weeks.add(f);
            }
        }
        // prompt asking for folder which prints out all folders under test
        System.out.println("Please select a folder:");
        for (int i = 0; i < weeks.size(); i++){
            System.out.println((i+1) + ": " + weeks.get(i).getFileName());
        }
        // new scanner and store input. idk why s says resource leak but it does not sound concerning at all
        // , det er sikkert noget skal lære om når vi har et sprog der er lower abstraction level som C hvor resource management er vigtigt btw. Ik glæd jer, memory management var IK sjovt at skulle lære.
        Scanner s = new Scanner(System.in);
        int n = s.nextInt()-1;
        Path selectedWeek = weeks.get(n);
        // get all txt files under selected fol;der
        ArrayList<Path> files = new ArrayList<>();
        for (Path f : Files.newDirectoryStream(selectedWeek)){
            if (f.toString().endsWith(".txt")){
                files.add(f);
            }
        }
        // prompt asking for test file which prints out all txt files under selected folder
        System.out.println("Please select which test file to:");
        for (int i = 0; i < files.size(); i++){
            System.out.println((i+1) + ": " + files.get(i).getFileName());
        }
        // store input:
        int f = s.nextInt()-1;
        Path testFile = files.get(f);
        ///// fil vælger slut //////

        
        ///// boot worlden op //////
        FileHandler loading = new FileHandler(testFile);
        Program program = new Program(loading.getSize(), 800, 300);
        World world = program.getWorld();
        
        DisplayInformation Burrow = new DisplayInformation(Color.black, "hole-small");
        program.setDisplayInformation(Burrow.class, Burrow);
        DisplayInformation grass = new DisplayInformation(Color.green, "grass");
        program.setDisplayInformation(Grass.class, grass);
        DisplayInformation bunny = new DisplayInformation(Color.white, "rabbit-large");
        program.setDisplayInformation(Bunny.class, bunny);
        
        loading.populate(world);
        program.show();
        for (int i = 0; i < 1000; i++) {
            program.simulate();
        }

    }


    public static void Main1(String[] args) {
        // manual world size:
        int size = 5;

        // world size from files:
        // Path file = Paths.get("../../tests/week-1/test1.txt");
        //  int size = FileHaandtering.Size(file);
        // Path tema1 = Paths.get("../../tests/week-1/test1.txt");
        // int size = FileHaandtering.Size(file);

        Program program = new Program(size, 800, 1000);
        // World world = program.getWorld();
       //  Random rand = new Random();

        // Implements all picture to classes:
        // Implements burrow.png to Burrow class
        DisplayInformation Burrow = new DisplayInformation(Color.black, "hole-small");
        program.setDisplayInformation(Burrow.class, Burrow);
        // Implements grass.png to Grass class
        DisplayInformation grass = new DisplayInformation(Color.green, "grass");
        program.setDisplayInformation(Grass.class, grass);
        // implements rabbit.png to Bunny class
        DisplayInformation bunny = new DisplayInformation(Color.white, "rabbit-large");
        program.setDisplayInformation(Bunny.class, bunny);

        /* ///// manually add Burrow and bunny /////
        Location burrowLocation = new Location(rand.nextInt(size), rand.nextInt(size));
        world.setTile(burrowLocation, new Burrow());

        int amount = 2;
        Random r = new Random();
        for (int i = 0; i < amount; i++) {
            int x = r.nextInt(size);
            int y = r.nextInt(size);

            Location place = new Location(x,y);

            while (!world.isTileEmpty(place)) {
                x = r.nextInt(size);
                y = r.nextInt(size);

                place = new Location(x,y);
            }
            world.setTile(place, new Bunny());
        }
        */

        program.show();
        for (int i = 0; i < 200; i++) {
            program.simulate();
            
            /* ///// manually add grass and keep and  //////
            int grassCount = 0;

            // Go through all entities existing in the world and count grass
            for (Object e : world.getEntities().keySet()){
                if (e instanceof Grass){
                    grassCount++;
                }
            }

            if (grassCount<=1){
                // random location
                Location grassLocation = new Location(rand.nextInt(size), rand.nextInt(size));
                // check if location already has nonblocking
                while (world.containsNonBlocking(grassLocation)){
                    // new random location
                    grassLocation = new Location(rand.nextInt(size), rand.nextInt(size));
                }
                Grass grasss = new Grass(world, grassLocation, 0.5);
                world.setTile(grasss.location, grasss);
            }
            */

        }
    }
}