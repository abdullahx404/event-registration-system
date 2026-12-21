package edu.university.eventreg.session;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class SessionManager {

    private final Map<String, Session> sessions = new ConcurrentHashMap<>();

    public void addSession(Session session) {
        sessions.put(session.getId(), session);
    }

    public Optional<Session> getSession(String sessionId) {
        return Optional.ofNullable(sessions.get(sessionId));
    }

    public boolean tryReserveSeat(String sessionId) {
        Session session = sessions.get(sessionId);
        return session != null && session.tryReserveSeat();
    }

    public void releaseSeat(String sessionId) {
        Session session = sessions.get(sessionId);
        if (session != null) {
            session.releaseSeat();
        }
    }

    public Collection<Session> getAllSessions() {
        return sessions.values();
    }
}
