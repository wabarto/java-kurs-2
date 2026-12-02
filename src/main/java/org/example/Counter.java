package org.example;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public class Counter {

//    private final Object lock = new Object();

//    private int count = 0;

    private final AtomicInteger count = new AtomicInteger(0);
    private final AtomicReference<String> text = new AtomicReference<>("text");



    // metody synchronized
//    synchronized void increment() {
//        count++;
//    }
//
//    synchronized int get() {
//        return count;
//    }


    // blok synchronized
//    void increment() {
////        System.out.println("increment");
//        synchronized (lock) {
//            count++;
//        }
////        System.out.println("log");
//    }
//
//    int get() {
//        return count;
//    }


    void increment() {
        count.incrementAndGet();
    }

    int get() {
        return count.get();
    }
}
