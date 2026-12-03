package org.example;

import java.util.concurrent.Semaphore;

public class AlternatingNumbers {
    public static void main(String[] args) {
        Semaphore turnOfOne = new Semaphore(1);
        Semaphore turnOfTwo = new Semaphore(0);

        Thread first = new Thread(
                () -> printNumber(1, turnOfOne, turnOfTwo),"Thread-1"
        );

        Thread second = new Thread(
                () -> printNumber(2, turnOfTwo, turnOfOne)
        );

        first.start();
        second.start();
    }

    private static void printNumber(int number, Semaphore ownTurn, Semaphore nextTurn) {
        while (true) {
            ownTurn.acquireUninterruptibly();

            System.out.println(number);

            nextTurn.release();
        }
    }
}
