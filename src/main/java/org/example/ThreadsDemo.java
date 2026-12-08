package org.example;

import java.time.LocalTime;
import java.util.*;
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

        List<Callable<String>> tasks = List.of(
                () -> "result A",
                () -> "result B",
                () -> "result C"
        );

        List<Future<String>> results = pool.invokeAll(tasks);
        for (Future<String> f : results) {
            System.out.println(f.get());
        }


        String fastest = pool.invokeAny(tasks);
        System.out.println(fastest);

        pool.shutdown();


        // jednorazowe za 2 sekundy
        scheduledExecutorService.schedule(() -> System.out.println("reminder"), 2, TimeUnit.SECONDS);


        ScheduledFuture<?> heartBeat = scheduledExecutorService.scheduleAtFixedRate(
                () -> System.out.println("heartbeat " + LocalTime.now().withNano(0)),
                0, 1, TimeUnit.SECONDS
        );


        scheduledExecutorService.scheduleWithFixedDelay((
                () -> System.out.println("do something")),
                0, 1, TimeUnit.SECONDS
                );



        scheduledExecutorService.shutdown();


        CompletableFuture<String> task4 = CompletableFuture.supplyAsync(() -> "dane uzytkownika");

        System.out.println("do something");
        System.out.println(task4.join());

        CompletableFuture<Void> notification = CompletableFuture.runAsync(() -> System.out.println("notification"));

        // gotowa wartosc
        CompletableFuture<String> ready = CompletableFuture.completedFuture("123");

        ExecutorService pool1 = Executors.newFixedThreadPool(20);

        CompletableFuture<String> request = CompletableFuture.supplyAsync(() -> "response", pool1);


        CompletableFuture<Integer> length = CompletableFuture
                .supplyAsync(() -> "Anna")
                .thenApply(String::trim)
                .thenApply(String::toUpperCase)
                .thenApply(String::length);

        System.out.println(length.join());

        CompletableFuture<CompletableFuture<String>> wrong = findById().thenApply(id -> fetchData(id));

        CompletableFuture<String> good = findById().thenCompose(id -> fetchData(id));

        System.out.println(good.join());


        long start = System.currentTimeMillis();

        CompletableFuture<String> user = CompletableFuture.supplyAsync(() -> {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return "anna";
        });
        CompletableFuture<String> order = CompletableFuture.supplyAsync(() -> {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return "3 zamowienia";
        });
        CompletableFuture<String> weather = CompletableFuture.supplyAsync(() -> {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return "18 stopni";
        });

        String profiles = user
                .thenCombine(order, (u, o) -> u + "-" + o)
                .thenCombine(weather, (uo, w) -> uo + "-" + w)
                .join();

        System.out.println(profiles);
        System.out.printf("czas %d ms%n", System.currentTimeMillis() - start);



        List<String> logins = List.of("anna", "hania", "celina");

        List<CompletableFuture<String>> tasks2 = logins.stream()
                .map(login -> CompletableFuture.supplyAsync(() -> "profiles " + login))
                .toList();


        // czekamy na wszystkie
        CompletableFuture.allOf(tasks2.toArray(new CompletableFuture[0])).join();


        List<String> profiles2 = tasks2.stream()
                .map(CompletableFuture::join)
                .toList();

        System.out.println(profiles2);


        CompletableFuture.supplyAsync(() -> "ready")
                .thenAccept(System.out::println);


        CompletableFuture.supplyAsync(() -> fetchData(123L))
                .thenRun(() -> System.out.println("zapis"));

        CompletableFuture<Object> fastest1 = CompletableFuture.anyOf(
                CompletableFuture.supplyAsync(() -> {
                    try {
                        Thread.sleep(200);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    return "wolny";
                }),
                CompletableFuture.supplyAsync(() -> "sredni"),
                CompletableFuture.supplyAsync(() -> "szybki")
        );

        System.out.println(fastest1.join());




        String result5 = CompletableFuture.supplyAsync(() -> {
            if (Math.random() > 0.5) {
                throw new RuntimeException("niedostepny");
            }
            return "dane";
        }).exceptionally(ex -> {
            System.err.println("blad " + ex.getMessage());
            return "dane z cache'a";
        }).join();

        System.out.println(result5);


        CompletableFuture<String> handled = fetchData(123L)
                .handle((data, ex) -> {
                    if (ex != null) {
                        System.err.println(ex.getMessage());
                        return "dane z cache'a";
                    }
                    return data.toUpperCase();
                });

        System.out.println(handled.get());

        fetchData(123L)
                .whenComplete((data, ex) -> {
                    if (ex != null) {
                        System.err.println(ex.getMessage());
                    } else {
                        System.out.println("ready " + data);
                    }
                });


        Map<String, Integer> plain = new HashMap<>();
        Map<String, Integer> safe = new ConcurrentHashMap<>();

        Runnable task6 = () -> {
            for (int i = 0; i < 10_000; i++) {
                plain.merge("klucz", 1, Integer::sum);
                safe.merge("klucz", 1, Integer::sum);
            }
        };

        Thread a1 = new Thread(task6);
        Thread a2 = new Thread(task6);

        a1.start();
        a2.start();
        a1.join();
        a2.join();


        System.out.println("HashMap: " + plain.get("klucz"));
        System.out.println("ConcurrentHashMap: " + safe.get("klucz"));


        List<String> plainList = new CopyOnWriteArrayList<>();

        for (int i = 0; i < 10_000; i++) {
            plainList.add("licznik: " + i);
        }


        Runnable reading = () -> {
            for (int i = 0; i < 1000; i++) {
                int total = 0;
                for (String count : plainList) {
                    total += count.length();
                }
            }
            System.out.println("reading end");
        };


        Runnable writing = () -> {
            for (int i = 0; i < 10_000; i++) {
                plainList.add("extra- " + i);
            }
            System.out.println("writing end");
        };



        Thread reader = new Thread(reading);
        Thread writer = new Thread(writing);

        reader.start();
        writer.start();
        reader.join();
        writer.join();


        List<String> syncList = Collections.synchronizedList(new ArrayList<>());


        Runnable adding = () -> {
            for (int i = 0; i < 10_000; i++) {
                syncList.add("x");
            }
        };


        Thread a3 = new Thread(adding);
        Thread a4 = new Thread(adding);

        a3.start();
        a4.start();

        System.out.println(syncList.size());


        int total = 0;
        synchronized (syncList) {
            for (String val : syncList) {
                total += val.length();
            }
        }

        System.out.println(total);



        Set<String> plainSet = new CopyOnWriteArraySet<>();

        final String END = "END";


        BlockingQueue<String> fixedSize = new ArrayBlockingQueue<>(5);

        BlockingQueue<String> queue = new LinkedBlockingQueue<>(5);

        BlockingQueue<Integer> byPriority = new PriorityBlockingQueue<>();
        byPriority.put(5);
        byPriority.put(1);
        byPriority.put(3);
        System.out.println(byPriority.take());

        BlockingQueue<String> sync = new SynchronousQueue<>();
        new Thread(() -> {
            try {
                sync.put("putting");
                sync.put("1");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();


        new Thread(() -> {
            try {
                System.out.println(sync.take());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();

//        sync.put("1");
//        System.out.println(sync.take());
//        sync.put("2");
//        System.out.println(sync.take());



        Thread producer = new Thread(() -> {
            try {
                for (int i = 0; i <= 10; i++) {
                    queue.put("task-" + i);
                    System.out.println("produced task-" + i);
                }
                queue.put(END);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

        }, "producer");

        Thread consumer = new Thread(() -> {
            while (true) {
                try {
                    String element = queue.take();
                    if (END.equals(element)) {
                        break;
                    }
                    System.out.println("consumed " + element);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }, "consumer");

        producer.start();
        consumer.start();
        producer.join();;
        consumer.join();



    }


    static CompletableFuture<Long> findById() {
        return CompletableFuture.supplyAsync(() -> 42L);
    }

    static CompletableFuture<String> fetchData(Long id) {
        return CompletableFuture.supplyAsync(() -> "data");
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
