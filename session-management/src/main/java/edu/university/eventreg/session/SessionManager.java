package edu.university.eventreg.session;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe registry of conference sessions.
 * Keeps session lookup and capacity control encapsulated inside this module.
 */
public class SessionManager {

    // ConcurrentHashMap allows safe concurrent reads and updates across worker threads
    private final Map<String, Session> sessions = new ConcurrentHashMap<>();

    public void addSession(Session session) {
        Objects.requireNonNull(session, "Session must not be null");
        sessions.put(session.getId(), session);
    }

    public Optional<Session> getSession(String sessionId) {
        return sessionId == null ? Optional.empty() : Optional.ofNullable(sessions.get(sessionId));
    }

    /**
     * Attempts to reserve one seat in the specified session.
     *
     * @return {@code true} if reserved, {@code false} if missing or full
     */
    public boolean tryReserveSeat(String sessionId) {
        return getSession(sessionId).map(Session::tryReserveSeat).orElse(false);
    }

    /**
     * Releases a previously reserved seat if the session exists.
     */
    public void releaseSeat(String sessionId) {
        getSession(sessionId).ifPresent(Session::releaseSeat);
    }

    public Collection<Session> getAllSessions() {
        return Collections.unmodifiableCollection(sessions.values());
    }
}
