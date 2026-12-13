package tower;

import java.util.List;

/** A plane: circles until it gets a runway, lands, taxis to a gate, refuels, and is towed to the hangar. */
public class Plane extends Thread {
    private final Airport airport;
    private final FlightPlan plan;
    private final List<Taxiway> route;

    public Plane(Airport airport, FlightPlan plan, List<Taxiway> route) {
        super(plan.callsign());
        this.airport = airport;
        this.plan = plan;
        this.route = route;
    }

    public FlightPlan plan() { return plan; }

    @Override public void run() {
        airport.radar().appeared(this);
        airport.enterHolding(this);
        while (true) {
            try {
                airport.runways().acquire();            // circle until a runway permit is free
                break;
            } catch (InterruptedException e) {
                // keep circling
            }
        }
        airport.leaveHolding(this);

        int runway = airport.runwayTaken(plan.callsign());
        Airport.pause(150);                             // landing
        airport.inspector().inspect(runway);            // the inspector will free the runway

        airport.taxiways().taxi(route);

        int gate;
        try {
            gate = airport.gates().occupy(plan.callsign());
        } catch (InterruptedException e) {
            throw new IllegalStateException("a plane on the ground was interrupted", e);
        }
        airport.gateTaken(gate, plan.callsign());
        if (!plan.looksCorrect()) airport.badPlan();
        airport.fuel().pump(300);
        Airport.pause(250);                             // passengers leave
        airport.gateFreed(gate, plan.callsign());
        airport.gates().vacate(gate);

        airport.parked();
        airport.radar().gone(this);                     // towed to the hangar
    }
}
