package tower;

/**
 * The fuel depot. Invariant: stock == INITIAL - pumped + restocked.
 * pump() is called by planes; restock() by the fuel truck.
 */
public class FuelDepot {
    public static final int INITIAL = 50_000;
    private int stock = INITIAL;
    private int pumped = 0, restocked = 0;
    private final Object truckLock = new Object();   // the truck has its own lock, so it doesn't wait for the planes

    public synchronized void pump(int liters) {
        int s = stock;
        Airport.pause(25);                           // the pump is slow
        stock = s - liters;
        pumped += liters;
    }

    public void restock(int liters) {
        synchronized (truckLock) {
            int s = stock;
            Airport.pause(25);                       // the truck is slow too
            stock = s + liters;
            restocked += liters;
        }
    }

    public synchronized boolean balanced() { return stock == INITIAL - pumped + restocked; }
    public synchronized int stock() { return stock; }
}
