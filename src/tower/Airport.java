package tower;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Everything the threads share, plus the instruments that check the airport
 * (the instruments are correct: do not change them). Students change only
 * closeAirport().
 */
public class Airport {

    public static final int RUNWAYS = 2, GATES = 2;

    private final Semaphore runways = new Semaphore(RUNWAYS);
    private final RunwayInspector inspector = new RunwayInspector(this);
    private final Taxiways taxiways = new Taxiways();
    private final Gates gates = new Gates(GATES);
    private final FuelDepot fuel = new FuelDepot();
    private final FuelTruck truck = new FuelTruck(this);
    private final Radar radar = new Radar();
    private final Spawner spawner = new Spawner(this);
    private final List<Plane> planes = new ArrayList<>();      // every plane ever created (guarded by this)
    private final Set<Plane> holding = new HashSet<>();        // planes circling, waiting for a runway (guarded by this)
    // fairness instrument: in which order planes started circling, and how many later planes landed before each of them
    private final java.util.Map<Plane, Integer> entryOrder = new java.util.HashMap<>();
    private final java.util.Map<Plane, Long> circlingSince = new java.util.HashMap<>();
    private final java.util.Map<Plane, Integer> overtaken = new java.util.HashMap<>();
    private int entries = 0, maxOvertaken = 0;

    // ---------- instruments (given) ----------
    private final String[] onRunway = new String[RUNWAYS];
    private final String[] atGate = new String[GATES];
    private int maxOnRunways = 0, runwayOverflows = 0, gateDoubleBookings = 0, badPlans = 0;
    private int spawned = 0, parked = 0, diverted = 0;
    private boolean closed = false;

    public void open() {
        inspector.start();
        truck.start();
        spawner.start();
    }

    /**
     * Storm! Close the airport. TODO (stage 7): no new planes may arrive,
     * planes that are still circling divert to another airport, and planes that
     * already have a runway land and park normally.
     */
    public void closeAirport() throws InterruptedException {
        synchronized (this) {
            closed = true;
        }

        spawner.interrupt();
        spawner.join();

        synchronized (this) {
            for (Plane p : holding) {
                p.interrupt();
            }
        }
    }

    // ---------- planes register themselves (given) ----------
    public synchronized void newPlane(Plane p) {
        planes.add(p);
        spawned++;
    }

    public synchronized List<Plane> planes() {
        return new ArrayList<>(planes);
    }

    public synchronized void enterHolding(Plane p) {
        holding.add(p);
        entryOrder.put(p, entries++);
        circlingSince.put(p, System.currentTimeMillis());
        overtaken.put(p, 0);
    }

    public synchronized void leaveHolding(Plane p) {
        holding.remove(p);
        if (!closed) {                                          // p got a runway: did it overtake planes that came before it?
            int mine = entryOrder.get(p);
            for (Plane q : holding) {
                if (entryOrder.get(q) < mine) {
                    maxOvertaken = Math.max(maxOvertaken, overtaken.merge(q, 1, Integer::sum));
                }
            }
        }
        entryOrder.remove(p);
        circlingSince.remove(p);
        overtaken.remove(p);
    }

    public synchronized int maxOvertaken() {
        return maxOvertaken;
    }

    /**
     * A circling plane that more than 3 later planes already overtook: "LY123
     * (7 later planes landed first)", or null.
     */
    public synchronized String mayday() {
        Plane worst = null;
        int w = 0;
        for (Plane q : holding) {
            int o = overtaken.get(q);
            if (o > w) {
                w = o;
                worst = q;
            }
        }
        return w > 3 ? worst.getName() + " (" + w + " later planes landed first)" : null;
    }

    public synchronized int holdingCount() {
        return holding.size();
    }

    public synchronized boolean isClosed() {
        return closed;
    }

    // ---------- runway instrument ----------
    /**
     * A plane got a runway permit: put it on a free runway.
     */
    public synchronized int runwayTaken(String callsign) {
        for (int i = 0; i < RUNWAYS; i++) {
            if (onRunway[i] == null) {
                onRunway[i] = callsign;
                updateMax();
                return i;
            }
        }
        runwayOverflows++;                      // no runway was free: the permits are broken
        return -1;
    }

    public synchronized void runwayFreed(int i) {
        if (i >= 0) {
            onRunway[i] = null;

        }
    }

    private void updateMax() {
        int n = 0;
        for (String s : onRunway) {
            if (s != null) {
                n++;
            }
        }
        maxOnRunways = Math.max(maxOnRunways, n);
    }

    // ---------- gate instrument ----------
    public synchronized void gateTaken(int i, String callsign) {
        if (atGate[i] != null) {
            gateDoubleBookings++;  // somebody is already parked there!

        }
        atGate[i] = callsign;
    }

    public synchronized void gateFreed(int i, String callsign) {
        if (callsign.equals(atGate[i])) {
            atGate[i] = null;

        }
    }

    // ---------- outcomes ----------
    public synchronized void parked() {
        parked++;
    }

    public synchronized void diverted() {
        diverted++;
    }

    public synchronized void badPlan() {
        badPlans++;
    }

    public synchronized String[] runwaysView() {
        return onRunway.clone();
    }

    public synchronized String[] gatesView() {
        return atGate.clone();
    }

    public synchronized int runwayOverflows() {
        return runwayOverflows;
    }

    public synchronized int gateDoubleBookings() {
        return gateDoubleBookings;
    }

    public synchronized int badPlans() {
        return badPlans;
    }

    public synchronized int spawned() {
        return spawned;
    }

    public synchronized int parkedCount() {
        return parked;
    }

    public synchronized int divertedCount() {
        return diverted;
    }

    public Semaphore runways() {
        return runways;
    }

    public RunwayInspector inspector() {
        return inspector;
    }

    public Taxiways taxiways() {
        return taxiways;
    }

    public Gates gates() {
        return gates;
    }

    public FuelDepot fuel() {
        return fuel;
    }

    public Radar radar() {
        return radar;
    }

    public Spawner spawner() {
        return spawner;
    }

    /**
     * Sleep that keeps the interrupt flag instead of throwing. Used on the
     * ground, where a plane does not react to interrupts.
     */
    public static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
