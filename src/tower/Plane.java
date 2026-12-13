package tower;

import java.util.List;

public class Plane extends Thread {

    private final Airport airport;
    private final FlightPlan plan;
    private final List<Taxiway> route;

    public Plane(Airport airport, FlightPlan plan,
            List<Taxiway> route) {
        super(plan.callsign());
        this.airport = airport;
        this.plan = plan;
        this.route = route;
    }

    public FlightPlan plan() {
        return plan;
    }

    @Override
    public void run() {
        airport.radar().appeared(this);

        synchronized (airport) {
            if (airport.isClosed()) {
                airport.diverted();
                airport.radar().gone(this);
                return;
            }

            airport.enterHolding(this);
        }

        try {
            airport.runways().acquire();
        } catch (InterruptedException e) {
            airport.leaveHolding(this);
            airport.diverted();
            airport.radar().gone(this);
            return;
        }

        airport.leaveHolding(this);
        Thread.interrupted();

        int runway = airport.runwayTaken(plan.callsign());

        Airport.pause(150);

        airport.inspector().inspect(runway);

        airport.taxiways().taxi(route);

        int gate;

        try {
            gate = airport.gates().occupy(plan.callsign());
        } catch (InterruptedException e) {
            throw new IllegalStateException(
                    "a plane on the ground was interrupted", e
            );
        }

        airport.gateTaken(gate, plan.callsign());

        if (!plan.looksCorrect()) {
            airport.badPlan();
        }

        airport.fuel().pump(300);

        Airport.pause(250);

        airport.gateFreed(gate, plan.callsign());
        airport.gates().vacate(gate);

        airport.parked();
        airport.radar().gone(this);
    }
}
