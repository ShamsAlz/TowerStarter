package tower;

/**
 * A counting semaphore: the runway permits. There are 2 permits, one for each runway.
 * acquire(): take a permit; if there is none, wait until there is one.
 * release(): give a permit back, and let the waiting planes know.
 */
public class Semaphore {
    private int permits;

    public Semaphore(int permits) { this.permits = permits; }

    public synchronized void acquire() throws InterruptedException {
        // TODO (stage 3)
    }

    public synchronized void release() {
        // TODO (stage 3)
    }
}
