package edu.university.eventreg.session;

import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for Session and SessionManager developed with TDD (Red-Green-Refactor).
 */
class SessionManagerTest {

    @Test
    void validReservationReducesAvailableSeats() {
        SessionManager manager = new SessionManager();
        Session session = new Session("AI-101", "AI Workshop", 2);
        manager.addSession(session);

        assertTrue(manager.tryReserveSeat("AI-101"));
        assertEquals(1, session.getAvailableSeats());
        assertEquals(1, session.getEnrolledCount());
    }

    @Test
    void reservationFailsWhenCapacityIsFull() {
        SessionManager manager = new SessionManager();
        Session session = new Session("AI-101", "AI Workshop", 1);
        manager.addSession(session);

        assertTrue(manager.tryReserveSeat("AI-101"));
        assertFalse(manager.tryReserveSeat("AI-101"));
        assertEquals(0, session.getAvailableSeats());
    }

    @Test
    void unknownSessionCannotBeReserved() {
        SessionManager manager = new SessionManager();
        assertFalse(manager.tryReserveSeat("UNKNOWN"));
    }

    @Test
    void invalidCapacityThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new Session("S1", "Bad Session", 0));
    }

    @Test
    void concurrentReservationsNeverExceedCapacity() throws InterruptedException {
        int capacity = 5;
        int attempts = 30;
        SessionManager manager = new SessionManager();
        Session session = new Session("CLOUD-202", "Cloud Lab", capacity);
        manager.addSession(session);

        // Latch makes all threads try to reserve a seat at the exact same moment
        CountDownLatch startGate = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(10);
        AtomicInteger reserved = new AtomicInteger();

        for (int i = 0; i < attempts; i++) {
            pool.submit(() -> {
                try {
                    startGate.await();
                    if (manager.tryReserveSeat("CLOUD-202")) {
                        reserved.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        startGate.countDown();
        pool.shutdown();
        assertTrue(pool.awaitTermination(5, TimeUnit.SECONDS));

        assertEquals(capacity, reserved.get());
        assertEquals(capacity, session.getEnrolledCount());
        assertEquals(0, session.getAvailableSeats());
    }
}
