package tower;

import java.util.List;

<<<<<<< HEAD
/** An approved flight plan. The first waypoint is always the plane's own callsign. */
public class FlightPlan {
    private String callsign;
    private String origin;
    private List<String> waypoints;
=======
/**
 * An approved flight plan. The first waypoint is always the plane's own
 * callsign.
 */
public class FlightPlan {

    private final String callsign;
    private final String origin;
    private final List<String> waypoints;
>>>>>>> f9603a13f781abe568cb927aac8091099f2f001d

    public FlightPlan(String callsign, String origin, List<String> waypoints) {
        this.callsign = callsign;
        this.origin = origin;
<<<<<<< HEAD
        this.waypoints = waypoints;
    }

    public String callsign() { return callsign; }
    public String origin() { return origin; }
    public List<String> waypoints() { return waypoints; }

    /** Used to check that the plan was not changed after it was approved. */
    public boolean looksCorrect() { return !waypoints.isEmpty() && waypoints.get(0).equals(callsign); }
=======
        this.waypoints = List.copyOf(waypoints);
    }

    public String callsign() {
        return callsign;
    }

    public String origin() {
        return origin;
    }

    public List<String> waypoints() {
        return waypoints;
    }

    /**
     * Used to check that the plan was not changed after it was approved.
     */
    public boolean looksCorrect() {
        return !waypoints.isEmpty() && waypoints.get(0).equals(callsign);
    }
>>>>>>> f9603a13f781abe568cb927aac8091099f2f001d
}
