package tower;

import java.util.HashMap;
import java.util.Map;

public class Radar {

    private static final Map<String, Plane> tracks = new HashMap<>();

    public void appeared(Plane p) {
        synchronized (tracks) {
            tracks.put(p.plan().callsign(), p);
        }
    }

    public void gone(Plane p) {
        synchronized (tracks) {
            tracks.remove(p.plan().callsign());
        }
    }

    public int trackCount() {
        synchronized (tracks) {
            return tracks.size();
        }
    }
}
