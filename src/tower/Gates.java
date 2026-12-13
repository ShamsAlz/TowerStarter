package tower;

/**
 * The gates. occupy() takes a free gate (if all are busy, the plane waits a
 * moment and looks again); vacate() frees it.
 */
public class Gates {

    private final String[] gates;

    public Gates(int n) {
        gates = new String[n];
    }

    /**
     * @return the gate number.
     */
    public int occupy(String callsign) throws InterruptedException {
        while (true) {
            int g = tryOccupy(callsign);
            if (g >= 0) {
                return g;
            }
            Thread.sleep(5);                         // all gates busy: look again soon
        }
    }

    /**
     * Takes a free gate and returns its number, or returns -1 if all gates are
     * busy.
     */
    private synchronized int tryOccupy(String callsign) {
        for (int i = 0; i < gates.length; i++) {
            if (gates[i] == null) {
                Airport.pause(2);                    // the ground crew writes it in the log
                gates[i] = callsign;
                return i;
            }
        }
        return -1;
    }

    public synchronized void vacate(int i) {
        gates[i] = null;
    }
}
