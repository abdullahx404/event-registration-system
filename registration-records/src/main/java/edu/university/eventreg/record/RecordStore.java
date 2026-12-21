package edu.university.eventreg.record;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Thread-safe storage for registration records and atomic duplicate detection.
 */
public class RecordStore {

    // Stores "participantId:sessionId" keys to block duplicate bookings atomically
    private final Set<String> activeRegistrations = ConcurrentHashMap.newKeySet();
    // Keeps a thread-safe log of every confirmed and rejected registration attempt
    private final List<RegistrationRecord> records = new CopyOnWriteArrayList<>();

    /**
     * Atomically reserves a (participant, session) key if not already registered.
     *
     * @return {@code true} if newly added, {@code false} if it is a duplicate
     */
    public boolean tryMarkRegistered(String participantId, String sessionId) {
        return activeRegistrations.add(buildKey(participantId, sessionId));
    }

    /**
     * Removes a previously marked key (used to roll back if the session turns out full).
     */
    public void unmarkRegistered(String participantId, String sessionId) {
        activeRegistrations.remove(buildKey(participantId, sessionId));
    }

    public boolean isRegistered(String participantId, String sessionId) {
        return activeRegistrations.contains(buildKey(participantId, sessionId));
    }

    public void save(RegistrationRecord record) {
        Objects.requireNonNull(record, "RegistrationRecord must not be null");
        records.add(record);
    }

    public List<RegistrationRecord> getAllRecords() {
        return Collections.unmodifiableList(records);
    }

    public List<RegistrationRecord> getConfirmedRecords() {
        return records.stream().filter(RegistrationRecord::confirmed).toList();
    }

    private String buildKey(String participantId, String sessionId) {
        return Objects.requireNonNull(participantId, "participantId must not be null")
                + ":"
                + Objects.requireNonNull(sessionId, "sessionId must not be null");
    }
}
