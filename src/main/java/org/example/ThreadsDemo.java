package org.example;

import java.util.concurrent.*;

public class ThreadsDemo {
    public static void main(String[] args) throws InterruptedException, ExecutionException {
        Counter counter = new Counter();
        Runnable task = () -> {
            for (int i = 0; i < 10_000; i++) {
                counter.increment();
            }
        };

        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);

        t1.start();
        t2.start();
        t1.join();
        t2.join();

        System.out.println(counter.get());

        new PrinterThread().start();
        new Thread(new PrintTask()).start();

        Thread t = new Thread(() -> System.out.println("run " + Thread.currentThread().getName()));
        t.start();

        Runnable task1 =  () -> {
            for (int i = 0; i <= 3; i++) {
                System.out.println(Thread.currentThread().getName() + " - krok " + i);
            }
        };

        System.out.println("----start----");
        Thread a = new Thread(task1, "A");
        Thread b = new Thread(task1, "B");
        a.start();
        b.start();
        a.join();
        b.join();

        System.out.println("----run----");
        new Thread(task1, "C").run();
        new Thread(task1, "D").run();


        Thread worker = new Thread(() -> {
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });



//        Thread monitorThread = new Thread(() -> {
//            while (true) {
//                System.out.println("monitoring....");
//                try {
//                    Thread.sleep(200);
//                } catch (InterruptedException e) {
//                    Thread.currentThread().interrupt();
//                }
//            }
//        });
//
//        monitorThread.setDaemon(true);
//        monitorThread.start();

        SafeWorker safeWorker = new SafeWorker();

        new Thread(safeWorker).start();
        new Thread(safeWorker).start();
        safeWorker.stop();

//        new Thread(new SafeWorker()).start();

        Account accountA = new Account("A", 1000);
        Account accountB = new Account("B", 1000);

        new Thread(() -> {
            try {
                transferWithRetry(accountA, accountB, 100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "przelew-1").start();
        new Thread(() -> {
            try {
                transferWithRetry(accountB, accountA, 100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "przelew-2").start();


        ExecutorService fixed = Executors.newFixedThreadPool(4);
        ExecutorService cached = Executors.newCachedThreadPool();
        ExecutorService single = Executors.newSingleThreadExecutor();
        ScheduledExecutorService scheduledExecutorService = Executors.newScheduledThreadPool(2);

        for (int i = 0; i < 10; i++) {
            int number = i;
            fixed.submit(() -> {
                System.out.printf("task %d w %s%n", number, Thread.currentThread().getName());
            });
        }

        fixed.shutdown(); // uprzejma, nie przyjmujemy nowych zadan, ale dokanczamy wszystkie juz zgloszone
        // fixed.shutdownNow(); // stanowcza - przerywa dzialajace zadania i zwraca liste tych ktore sie nie zakonczyly


        ExecutorService pool = Executors.newFixedThreadPool(2);

        Future<Integer> result = pool.submit(() -> {
            System.out.println("calculate");
            return 42;
        });

        System.out.println("do something");
        System.out.println("ready?" + result.isDone());

        Integer value = null;
        try {
            value = result.get(2, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            result.cancel(true);
        }

        System.out.println("result: " + value);
        pool.shutdown();
    }


    static void transfer(Account from, Account to, double amount) {
        Account first = from.getId().compareTo(to.getId()) < 0 ? from : to;
        Account second = (first == from) ? to : from;
        synchronized (first) {
            System.out.printf("%s: mam %s czekam na %s%n", Thread.currentThread().getName(), from.getId(), to.getId());

            synchronized (second) {
                from.withdraw(amount);
                to.deposit(amount);
                System.out.printf("%s: przelano %.0f z %s na %s%n", Thread.currentThread().getName(), amount, from.getId(), to.getId());
            }
        }
    }

    static boolean tryTransfer(Account from, Account to, double amount) throws InterruptedException {
        if (!from.getLock().tryLock(200, TimeUnit.MILLISECONDS)) { // jesli pierwsze konto jest zajete to odpuszczamy
            return false;
        }

        try {
            if (!to.getLock().tryLock()) { // drugie zajete - zwalniamy pierwsze i wychodzimy
                return false;
            }

            try {
                from.withdraw(amount);
                to.deposit(amount);
                System.out.printf("%s: przelano %.0f z %s na %s%n", Thread.currentThread().getName(), amount, from.getId(), to.getId());
                return true;
            } finally {
                to.getLock().unlock();
            }
        } finally {
            from.getLock().unlock();
        }
    }

    static void transferWithRetry(Account from, Account to, double amount) throws InterruptedException {
        while (!tryTransfer(from, to, amount)) {
            System.out.printf("%s proba nieudana, czekam%n", Thread.currentThread().getName());
        }
    }

}
