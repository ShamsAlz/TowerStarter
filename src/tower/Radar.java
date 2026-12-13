package tower;

import java.util.HashMap;
import java.util.Map;

/** Radar tracks of the planes in or near the airport. */
public class Radar {
    private static final Map<String, Plane> tracks = new HashMap<>();   // one radar picture for the whole program

    public void appeared(Plane p) { tracks.put(p.plan().callsign(), p); }

    public void gone(Plane p) {
        // the plane is no longer our problem
    }

    public int trackCount() { return tracks.size(); }
}
