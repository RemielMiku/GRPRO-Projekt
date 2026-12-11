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
        System.out.print("\n\n");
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
        ///// fil-vælger done //////

        
        ///// boot worlden op //////
        FileHandler loading = new FileHandler(testFile);
        Program program = new Program(loading.getSize(), 800, 300);
        World world = program.getWorld();
        
        DisplayInformation Burrow = new DisplayInformation(Color.black, "hole-small");
        program.setDisplayInformation(Burrow.class, Burrow);
        DisplayInformation grass = new DisplayInformation(Color.green, "grass");
        program.setDisplayInformation(Grass.class, grass);
        DisplayInformation WolfDen = new DisplayInformation(Color.black, "hole");
        program.setDisplayInformation(WolfDen.class, WolfDen);
        
        loading.populate(world);
        program.show();
        for (int i = 0; i < 1000; i++) {
            program.simulate();
        }

    }


    public static void Main1(String[] args) {
        // manual world size:
        int size = 5;

        Program program = new Program(size, 800, 1000);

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
        DisplayInformation bear = new DisplayInformation(Color.white, "bear");
        program.setDisplayInformation(Bear.class, bear);
        DisplayInformation bush = new DisplayInformation(Color.white, "bush-berries");
        program.setDisplayInformation(Bush.class, bush);

        program.show();
        for (int i = 0; i < 200; i++) {
            program.simulate();
        }
    }
}