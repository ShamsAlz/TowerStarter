package tower;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;

/** Looks for deadlocked threads once a second. (Given: do not change.) */
public class Watchdog extends Thread {
    private boolean deadlock = false;

    public Watchdog() { super("watchdog"); setDaemon(true); }

    @Override public void run() {
        ThreadMXBean mx = ManagementFactory.getThreadMXBean();
        while (true) {
            Airport.pause(1000);
            long[] ids = mx.findMonitorDeadlockedThreads();
            if (ids != null && !sawDeadlock()) {
                synchronized (this) { deadlock = true; }
                System.out.println("\n*** DEADLOCK on the taxiways! ***");
                for (ThreadInfo t : mx.getThreadInfo(ids)) {
                    System.out.println("   " + t.getThreadName() + " waits for " + lockName(t.getLockName()) + ", held by " + t.getLockOwnerName());
                }
            }
        }
    }

    public synchronized boolean sawDeadlock() { return deadlock; }

    private static String lockName(String lockName) {
        for (Taxiway t : Taxiway.values()) {
            if (lockName != null && lockName.endsWith("@" + Integer.toHexString(System.identityHashCode(t)))) return "taxiway " + t.name();
        }
        return lockName;
    }
}
