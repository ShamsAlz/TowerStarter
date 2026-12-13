package tower;

/** Draws the airport once a second. (Given: do not change.) */
public class Dashboard extends Thread {
    private final Airport airport;
    private final long start = System.currentTimeMillis();
    

    public Dashboard(Airport airport) { super("dashboard"); this.airport = airport; setDaemon(true); }

    private static String cell(String s) { return "[" + String.format("%-6s", s == null ? "" : s) + "]"; }

    @Override public void run() {
        while (true) {
            Airport.pause(1000);
            StringBuilder b = new StringBuilder();
            b.append(String.format("%n[%2ds] circling:%2d   ", (System.currentTimeMillis() - start) / 1000, airport.holdingCount()));
            b.append("runways ");
            for (String r : airport.runwaysView()) b.append(cell(r));
            b.append("   gates ");
            for (String g : airport.gatesView()) b.append(cell(g));
            b.append(String.format("%n       parked:%3d  diverted:%3d  fuel:%6d  radar tracks:%4d  %s%s%s%s",
                    airport.parkedCount(), airport.divertedCount(), airport.fuel().stock(), airport.radar().trackCount(),
                    airport.fuel().balanced() ? "fuel OK" : "FUEL DOES NOT ADD UP!",
                    airport.runwayOverflows() > 0 ? "  RUNWAY OVERFLOW x" + airport.runwayOverflows() : "",
                    airport.gateDoubleBookings() > 0 ? "  GATE DOUBLE-BOOKED x" + airport.gateDoubleBookings() : "",
                    airport.badPlans() > 0 ? "  CHANGED PLANS x" + airport.badPlans() : ""));
            String m = airport.mayday();
            if (m != null) b.append(String.format("%n       MAYDAY! %s, still circling and low on fuel", m));
            System.out.println(b);
        }
    }
}
