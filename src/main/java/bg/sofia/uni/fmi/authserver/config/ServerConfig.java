package bg.sofia.uni.fmi.authserver.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ServerConfig {
    private final int port;
    private final long sessionTtlMs;
    private final int lockoutMaxAttempts;
    private final long lockoutDurationMs;
    private final String userStorePath;
    private final String auditLogDir;
    private final String technicalLogPath;

    public ServerConfig(InputStream in) throws IOException {
        Properties props = new Properties();
        props.load(in);
        this.port = Integer.parseInt(props.getProperty("server.port", "7777"));
        this.sessionTtlMs = Long.parseLong(props.getProperty("session.ttl.seconds", "300")) * 1000;
        this.lockoutMaxAttempts = Integer.parseInt(props.getProperty("lockout.max.attempts", "5"));
        this.lockoutDurationMs = Long.parseLong(props.getProperty("lockout.duration.seconds", "300")) * 1000;
        this.userStorePath = props.getProperty("user.store.path", "data/users.store");
        this.auditLogDir = props.getProperty("audit.log.dir", "data/audit");
        this.technicalLogPath = props.getProperty("technical.log.path", "data/technical.log");
    }

    public int getPort() { return port; }
    public long getSessionTtlMs() { return sessionTtlMs; }
    public int getLockoutMaxAttempts() { return lockoutMaxAttempts; }
    public long getLockoutDurationMs() { return lockoutDurationMs; }
    public String getUserStorePath() { return userStorePath; }
    public String getAuditLogDir() { return auditLogDir; }
    public String getTechnicalLogPath() { return technicalLogPath; }
}
