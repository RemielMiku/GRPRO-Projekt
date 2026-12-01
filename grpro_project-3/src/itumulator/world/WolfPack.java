package itumulator.world;
import java.util.*;

public class WolfPack {
    List<Wolf> packMembers = new ArrayList<>();
    WolfDen thisDen;
    // Add og remove fra flokken
    void addToPack(Wolf wolf) {
        packMembers.add(wolf);
    }

    void removeFromPack(Wolf wolf) {
        packMembers.remove(wolf);
    }

    // get Metoder
    int getPackSize() {
        return packMembers.size();
    }

    List<Wolf> getPackMembers() {
        return packMembers;
    }

    void setPackDen(WolfDen den) {
        thisDen = den;
    }

    // Find nærmeste medlem i din flok
    public Wolf nearestMember(World world, Wolf hehe) {
        Location here = world.getLocation(hehe);
        Wolf best = null;
        int Min = Integer.MAX_VALUE;
        for (Wolf i : packMembers) {
            if (i != hehe & world.isOnTile(i)) {
                Location y = world.getLocation(i);
                int Distance = Math.max(Math.abs(here.getX() - y.getX()), Math.abs(here.getY() - y.getY()));
                if (Distance < Min) {
                    best = i;
                    Min = Distance;
                }
            }

        }
        return best;
    }



}
