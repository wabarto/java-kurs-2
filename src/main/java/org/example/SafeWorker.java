package org.example;

public class SafeWorker implements Runnable {
    private volatile boolean running = true;
    @Override
    public void run() {
        while (running) {
            System.out.println("do something");
        }
        System.out.println("stopped");
    }

    void stop() {
        running = false;
    }
}
