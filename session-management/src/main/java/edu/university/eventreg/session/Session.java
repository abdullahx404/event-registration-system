package edu.university.eventreg.session;

import java.util.concurrent.Semaphore;

public class Session {

    private final String id;
    private final String title;
    private final int capacity;
    private final Semaphore availableSeats;

    public Session(String id, String title, int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than zero");
        }
        this.id = id;
        this.title = title;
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

    public boolean tryReserveSeat() {
        return availableSeats.tryAcquire();
    }

    public void releaseSeat() {
        availableSeats.release();
    }

    public int getAvailableSeats() {
        return availableSeats.availablePermits();
    }

    public int getEnrolledCount() {
        return capacity - availableSeats.availablePermits();
    }
}
