package bg.sofia.uni.fmi.authserver.audit;

public interface AuditLogger {
    void logFailedLogin(String username, String ip);
    void logConfigChangeStart(String operationId, String actorUsername, String actorIp, String targetUsername, String action);
    void logConfigChangeEnd(String operationId, String actorUsername, String actorIp, boolean success);
}
