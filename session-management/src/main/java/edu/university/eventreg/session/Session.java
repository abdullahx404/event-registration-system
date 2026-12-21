package edu.university.eventreg.session;

import java.util.Objects;
import java.util.concurrent.Semaphore;

/**
 * Represents a single conference session with a fixed seat capacity.
 * Uses a fair {@link Semaphore} so concurrent threads can never exceed capacity.
 */
public class Session {

    private final String id;
    private final String title;
    private final int capacity;
    // Each permit represents one open seat; fairness (true) serves threads in FIFO order
    private final Semaphore availableSeats;

    public Session(String id, String title, int capacity) {
        this.id = Objects.requireNonNull(id, "Session id must not be null");
        this.title = Objects.requireNonNull(title, "Session title must not be null");
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than zero");
        }
        this.capacity = capacity;
        this.availableSeats = new Semaphore(capacity, true);
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getCapacity() {
        return capacity;
    }

    /**
     * Atomically reserves one seat if available.
     *
     * @return {@code true} if a seat was reserved, {@code false} if the session is full
     */
    public boolean tryReserveSeat() {
        return availableSeats.tryAcquire();
    }

    /**
     * Returns one reserved seat back to the session pool, never exceeding capacity.
     */
    public synchronized void releaseSeat() {
        if (availableSeats.availablePermits() < capacity) {
            availableSeats.release();
        }
    }

    public int getAvailableSeats() {
        return availableSeats.availablePermits();
    }

    public int getEnrolledCount() {
        return capacity - availableSeats.availablePermits();
    }
}
