package bg.sofia.uni.fmi.authserver.service;

import bg.sofia.uni.fmi.authserver.model.Session;
import bg.sofia.uni.fmi.authserver.security.SessionIdGenerator;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class SessionServiceImpl implements SessionService {
    private final ConcurrentHashMap<String, Session> sessions = new ConcurrentHashMap<>();
    private final SessionIdGenerator idGenerator = new SessionIdGenerator();
    private final ScheduledExecutorService cleaner = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "session-cleaner");
        t.setDaemon(true);
        return t;
    });

    public SessionServiceImpl() {
        cleaner.scheduleAtFixedRate(this::cleanExpiredSessions, 60, 60, TimeUnit.SECONDS);
    }

    @Override
    public Session createSession(String username, long ttlMs) {
        String id = idGenerator.generate();
        Session session = new Session(id, username, ttlMs);
        sessions.put(id, session);
        return session;
    }

    @Override
    public Optional<Session> findSession(String sessionId) {
        Session session = sessions.get(sessionId);
        if (session == null) {
            return Optional.empty();
        }
        if (session.isExpired()) {
            sessions.remove(sessionId);
            return Optional.empty();
        }
        return Optional.of(session);
    }

    @Override
    public void invalidateSession(String sessionId) {
        sessions.remove(sessionId);
    }

    @Override
    public void invalidateSessionForUser(String username) {
        sessions.values().removeIf(s -> s.getUsername().equals(username));
    }

    @Override
    public void cleanExpiredSessions() {
        sessions.values().removeIf(Session::isExpired);
    }
}
