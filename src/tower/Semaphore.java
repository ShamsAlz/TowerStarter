package tower;

import java.util.ArrayDeque;
import java.util.Queue;

public class Semaphore {

    private int permits;
    private final Queue<Thread> waiting = new ArrayDeque<>();

    public Semaphore(int permits) {
        this.permits = permits;
    }

    public synchronized void acquire() throws InterruptedException {

        Thread current = Thread.currentThread();
        waiting.add(current);

        try {
            while (permits == 0 || waiting.peek() != current) {
                wait();
            }

            if (Thread.interrupted()) {
                throw new InterruptedException();
            }

            waiting.remove();
            permits--;

            notifyAll();

        } catch (InterruptedException e) {
            waiting.remove(current);
            notifyAll();
            throw e;
        }
    }

    public synchronized void release() {
        permits++;
        notifyAll();
    }
}
