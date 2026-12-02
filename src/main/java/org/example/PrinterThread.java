package org.example;

public class PrinterThread extends Thread {

    @Override
    public void run() {
        System.out.println("run " + Thread.currentThread().getName());
    }
}
