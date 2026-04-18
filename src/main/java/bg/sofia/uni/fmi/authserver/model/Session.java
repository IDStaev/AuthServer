package bg.sofia.uni.fmi.authserver.model;

public class Session {
    private final String sessionId;
    private final String username;
    private final long createdAtMs;
    private final long ttlMs;

    public Session(String sessionId, String username, long ttlMs) {
        this.sessionId = sessionId;
        this.username = username;
        this.createdAtMs = System.currentTimeMillis();
        this.ttlMs = ttlMs;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() > createdAtMs + ttlMs;
    }

    public String getSessionId() { return sessionId; }
    public String getUsername() { return username; }
    public long getCreatedAtMs() { return createdAtMs; }
    public long getTtlMs() { return ttlMs; }
}
