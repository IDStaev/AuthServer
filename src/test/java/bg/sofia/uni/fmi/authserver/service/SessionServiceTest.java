package bg.sofia.uni.fmi.authserver.service;

import bg.sofia.uni.fmi.authserver.model.Session;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class SessionServiceTest {
    private final SessionServiceImpl service = new SessionServiceImpl();

    @Test
    void createAndFindSession() {
        Session session = service.createSession("alice", 60_000);
        Optional<Session> found = service.findSession(session.getSessionId());
        assertTrue(found.isPresent());
        assertEquals("alice", found.get().getUsername());
    }

    @Test
    void expiredSessionIsNotFound() throws InterruptedException {
        Session session = service.createSession("bob", 50); // 50ms TTL
        Thread.sleep(100);
        assertTrue(service.findSession(session.getSessionId()).isEmpty());
    }

    @Test
    void invalidateSession() {
        Session session = service.createSession("carol", 60_000);
        service.invalidateSession(session.getSessionId());
        assertTrue(service.findSession(session.getSessionId()).isEmpty());
    }

    @Test
    void invalidateSessionForUser() {
        Session s1 = service.createSession("dave", 60_000);
        service.invalidateSessionForUser("dave");
        assertTrue(service.findSession(s1.getSessionId()).isEmpty());
    }
}
