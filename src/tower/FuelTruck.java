package tower;

/** The fuel truck brings fuel to the depot every 100 ms. (Given: do not change.) */
public class FuelTruck extends Thread {
    private final Airport airport;
    public FuelTruck(Airport airport) { super("fuel-truck"); this.airport = airport; setDaemon(true); }
    @Override public void run() {
        while (true) {
            Airport.pause(100);
            airport.fuel().restock(400);
        }
    }
}
