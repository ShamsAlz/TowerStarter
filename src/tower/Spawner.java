package tower;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Spawner extends Thread {

    private static final String[] AIRLINES = {
        "LY", "IZ", "6H", "BA", "LH", "AF", "UA", "TK"
    };

    private static final String[] ORIGINS = {
        "ATH", "CDG", "FCO", "JFK", "LHR", "IST", "BCN", "VIE"
    };

    private final Airport airport;
    private final Random rnd = new Random(2026);

    public Spawner(Airport airport) {
        super("spawner");
        this.airport = airport;
    }

    @Override
    public void run() {
        List<String> waypoints = new ArrayList<>();
        int n = 100;

        while (!airport.isClosed()) {
            try {
                Thread.sleep(50 + rnd.nextInt(70));
            } catch (InterruptedException e) {
                return;
            }

            synchronized (airport) {
                if (airport.isClosed()) {
                    return;
                }

                String callsign
                        = AIRLINES[rnd.nextInt(AIRLINES.length)] + (n++);

                String origin
                        = ORIGINS[rnd.nextInt(ORIGINS.length)];

                waypoints.clear();
                waypoints.add(callsign);
                waypoints.add(origin);
                waypoints.add("TLV");

                boolean fromNorth = rnd.nextBoolean();

                Plane p = new Plane(
                        airport,
                        new FlightPlan(callsign, origin, waypoints),
                        fromNorth
                                ? List.of(Taxiway.ALPHA, Taxiway.BRAVO)
                                : List.of(Taxiway.BRAVO, Taxiway.ALPHA)
                );

                airport.newPlane(p);
                p.start();
            }
        }
    }
}
