package org.example;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.locks.ReentrantLock;

public class LiveLockDemo {

    public static void main(String[] args) {
        ReentrantLock lockA = new ReentrantLock();
        ReentrantLock lockB = new ReentrantLock();

        CyclicBarrier barrier = new CyclicBarrier(2);

        Thread first = new Thread(() -> tryToWork(lockA, lockB, barrier), "Thread-1");
        Thread second = new Thread(() -> tryToWork(lockB, lockA, barrier), "Thread-2");

        first.start();
        second.start();
    }

    private static void tryToWork(ReentrantLock ownLock, ReentrantLock otherLock,
                                  CyclicBarrier barrier) {
        String threadName = Thread.currentThread().getName();

        try {
            while (true) {
                ownLock.lock();

                try {
                    barrier.await();

                    if (otherLock.tryLock()) {
                        try {
                            System.out.printf("%s завершил раюоту%n", threadName);
                            return;
                        } finally {
                            otherLock.unlock();
                        }
                    }

                    System.out.printf("%s не смог захватить вторую блокировку. Попроюуйте снова%n", threadName);

                    barrier.await();
                } finally {
                    ownLock.unlock();
                }

                Thread.sleep(250);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (BrokenBarrierException e) {
            throw new IllegalStateException("Синхронизация потоков на барьере прервана", e);
        }
    }
}
