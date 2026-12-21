package edu.university.eventreg.session;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages all conference sessions and delegates seat reservation to each Session.
 */
public class SessionManager {

    private final Map<String, Session> sessions = new ConcurrentHashMap<>();

    public void addSession(Session session) {
        sessions.put(session.getId(), session);
    }

    public Optional<Session> getSession(String sessionId) {
        return Optional.ofNullable(sessions.get(sessionId));
    }

    public boolean tryReserveSeat(String sessionId) {
        return false; // Not yet implemented (TDD RED)
    }

    public void releaseSeat(String sessionId) {
        // Not yet implemented (TDD RED)
    }

    public Collection<Session> getAllSessions() {
        return sessions.values();
    }
}
