package org.example;

import java.util.concurrent.CountDownLatch;

public class DeadLockDemo {
    public static void main(String[] args) {
        Object lockA = new Object();
        Object lockB = new Object();

        CountDownLatch bothLocksHeld = new CountDownLatch(2);

        Thread first = new Thread(
                () -> lockInOrder(lockA, "A", lockB, "B", bothLocksHeld),
                "Thread-1"
        );

        Thread second = new Thread(
                () -> lockInOrder(lockB, "B", lockA, "A", bothLocksHeld),
                "Thread-2"
        );

        first.start();
        second.start();
    }

    private static void lockInOrder(Object firstLock, String firstName,
                                    Object secondLock, String secondName,
                                    CountDownLatch bothLocksHeld) {
        String threadName = Thread.currentThread().getName();

        try {
            synchronized (firstLock) {
                System.out.printf("%s захватил юлокировку %s%n", threadName, firstName);

                bothLocksHeld.countDown();

                bothLocksHeld.await();

                System.out.printf("%s ждет юлокировку %n", threadName, secondName);

                synchronized (secondLock) {
                    System.out.printf("%s захватил оюе юлокировки%n", threadName);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
