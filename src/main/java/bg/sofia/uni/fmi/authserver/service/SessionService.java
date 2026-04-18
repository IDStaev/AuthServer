package bg.sofia.uni.fmi.authserver.service;

import bg.sofia.uni.fmi.authserver.model.Session;

import java.util.Optional;

public interface SessionService {
    Session createSession(String username, long ttlMs);
    Optional<Session> findSession(String sessionId);
    void invalidateSession(String sessionId);
    void invalidateSessionForUser(String username);
    void cleanExpiredSessions();
}
