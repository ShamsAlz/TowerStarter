package tower;

import java.util.List;

public class Taxiways {

    static final int SEGMENT_MILLIS = 60;

    public void taxi(List<Taxiway> route) {
        synchronized (Taxiway.ALPHA) {
            synchronized (Taxiway.BRAVO) {
                Airport.pause(10);
                Airport.pause(SEGMENT_MILLIS);
                Airport.pause(SEGMENT_MILLIS);
            }
        }
    }
}
