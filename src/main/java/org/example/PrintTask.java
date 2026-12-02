package org.example;

public class PrintTask implements Runnable {
    @Override
    public void run() {
        System.out.println("run " + Thread.currentThread().getName());
    }
}
