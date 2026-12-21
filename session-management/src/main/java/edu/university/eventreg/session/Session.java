package edu.university.eventreg.session;

/**
 * Represents a conference session with a fixed seat capacity.
 * TDD RED phase: methods are intentionally minimal/unimplemented so tests fail first.
 */
public class Session {

    private final String id;
    private final String title;
    private final int capacity;

    public Session(String id, String title, int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than zero");
        }
        this.id = id;
        this.title = title;
        this.capacity = capacity;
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
        return false; // Not yet implemented (TDD RED)
    }

    public void releaseSeat() {
        // Not yet implemented (TDD RED)
    }

    public int getAvailableSeats() {
        return capacity;
    }

    public int getEnrolledCount() {
        return 0;
    }
}
