package tower;

/** Opens the airport, sends a storm after OPEN_SECONDS, and checks the result. (Given: do not change.) */
public class Main {
    static final int OPEN_SECONDS = 15;

    public static void main(String[] args) throws InterruptedException {
        int seconds = args.length > 0 ? Integer.parseInt(args[0]) : OPEN_SECONDS;
        Airport airport = new Airport();
        Watchdog watchdog = new Watchdog();
        watchdog.start();
        new Dashboard(airport).start();

        System.out.println("The airport is open for " + seconds + " seconds.");
        airport.open();
        Thread.sleep(seconds * 1000L);
        System.out.println("\n>>> STORM! The tower closes the airport. <<<");
        airport.closeAirport();

        long deadline = System.currentTimeMillis() + 6000;
        airport.spawner().join(Math.max(1, deadline - System.currentTimeMillis()));
        for (Plane p : airport.planes()) p.join(Math.max(1, deadline - System.currentTimeMillis()));
        boolean stuck = airport.spawner().isAlive() || airport.planes().stream().anyMatch(Thread::isAlive);

        System.out.println("\n========== END OF THE DAY ==========");
        System.out.printf("planes: %d arrived, %d parked, %d diverted; radar tracks left: %d%n",
                airport.spawned(), airport.parkedCount(), airport.divertedCount(), airport.radar().trackCount());
        int score = 0;
        score += check(!watchdog.sawDeadlock(), "no deadlock on the taxiways");
        score += check(airport.runwayOverflows() == 0, "never more than " + Airport.RUNWAYS + " planes on the runways");
        score += check(airport.gateDoubleBookings() == 0, "no gate was given to two planes");
        score += check(airport.fuel().balanced(), "the fuel adds up (stock == initial - pumped + restocked)");
        score += check(airport.badPlans() == 0, "no flight plan changed after it was approved");
        score += check(!stuck, "after the storm, every thread finished (nobody is stuck)");
        score += check(!stuck && airport.parkedCount() + airport.divertedCount() == airport.spawned(), "every plane parked or diverted");
        score += check(!stuck && airport.radar().trackCount() == 0, "the radar forgot planes that left (no memory leak)");
        score += check(airport.maxOvertaken() <= 3, "fair landing order: no plane was overtaken by more than 3 later planes (max was " + airport.maxOvertaken() + ")");
        System.out.println("health checks passed: " + score + " / 9");
        System.exit(stuck ? 1 : 0);
    }

    private static int check(boolean ok, String what) {
        System.out.println((ok ? "  [OK]   " : "  [FAIL] ") + what);
        return ok ? 1 : 0;
    }
}
