package tower;

import java.util.List;

/**
 * Taxiing from the runway to the gates. Planes from the north use ALPHA then BRAVO; planes from the south use BRAVO then ALPHA.
 * A plane enters the first taxiway, and moves on to the second one when it is free.
 */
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
