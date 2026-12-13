package tower;

import java.util.List;

<<<<<<< HEAD
/**
 * Taxiing from the runway to the gates. Planes from the north use ALPHA then BRAVO; planes from the south use BRAVO then ALPHA.
 * A plane enters the first taxiway, and moves on to the second one when it is free.
 */
public class Taxiways {
    static final int SEGMENT_MILLIS = 60;

    public void taxi(List<Taxiway> route) {
        Taxiway first = route.get(0), second = route.get(1);
        synchronized (first) {
            Airport.pause(10);                                    // radio check with the ground controller
            Airport.pause(SEGMENT_MILLIS);                        // first segment of the route
            synchronized (second) {
                Airport.pause(SEGMENT_MILLIS);                    // second segment of the route
=======
public class Taxiways {

    static final int SEGMENT_MILLIS = 60;

    public void taxi(List<Taxiway> route) {
        synchronized (Taxiway.ALPHA) {
            synchronized (Taxiway.BRAVO) {
                Airport.pause(10);
                Airport.pause(SEGMENT_MILLIS);
                Airport.pause(SEGMENT_MILLIS);
>>>>>>> f9603a13f781abe568cb927aac8091099f2f001d
            }
        }
    }
}
