package tower;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * After every landing, the inspector checks the runway for debris, and only then frees it (releases the permit).
 * (Given: do not change.) Note who releases the permit: the inspector, not the plane.
 */
public class RunwayInspector extends Thread {
    static final int INSPECT_MILLIS = 90;
    private final Airport airport;
    private final Deque<Integer> toInspect = new ArrayDeque<>();

    public RunwayInspector(Airport airport) { super("inspector"); this.airport = airport; setDaemon(true); }

    /** Called by a plane that left runway r. */
    public synchronized void inspect(int r) { toInspect.addLast(r); notifyAll(); }

    private synchronized int next() throws InterruptedException {
        while (toInspect.isEmpty()) wait();
        return toInspect.removeFirst();
    }

    @Override public void run() {
        try {
            while (true) {
                int r = next();
                Thread.sleep(INSPECT_MILLIS);
                airport.runwayFreed(r);
                airport.runways().release();
            }
        } catch (InterruptedException e) { /* end */ }
    }
}
